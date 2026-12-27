# 03 · Datos y privacidad

## Propiedad de los datos

Cada servicio tiene su base, su usuario de PostgreSQL y sus migraciones de Flyway. Un usuario no puede conectarse a
la base de otro servicio. Los identificadores ajenos se guardan sin clave foránea.

| Servicio | Base | Datos de los que es dueño |
|---|---|---|
| `Users` | `bd_users` | Cuentas, correos, contraseñas (BCrypt) y roles |
| `AdminElectoralService` | `bd_adminelectoral` | Elecciones, centros, mesas y ocupación, reservas, partidos, candidaturas, historial de revisión y archivos (el contenido, en MinIO) |
| `PadronService` | `bd_padron` | Empadronamientos, ejecuciones de la SAGA y sus pasos |
| `VotingService` | `bd_voting` | Participaciones, papeletas, conteo y publicación de resultados |
| `NotificationService` | `bd_notifications` | Notificaciones, su estado y sus intentos |

Además, cada productor de eventos tiene su `outbox_event`, y cada consumidor su `processed_event`. El esquema completo
de cada base está en [docs/sql](../sql).

## Datos que pertenecen a otro servicio

| Quien lo necesita | Dato | Dueño | Cómo lo obtiene |
|---|---|---|---|
| Padron | Elección y fecha límite | AdminElectoral | Copia, por `EleccionProgramada` |
| Voting | Elección y su estado | AdminElectoral | Copia, por `EleccionProgramada`, `EleccionAbierta` y `EleccionCerrada` |
| Voting | Papeleta y municipios | AdminElectoral | Copia, por `EleccionProgramada` |
| Voting | Votante: CUI, mesa y municipio | Padron | Copia, por `EmpadronamientoConfirmado` |
| Notification | Correo de la cuenta | Users | HTTP al preparar el envío; no se copia |

- **Se copia** lo que se necesita para votar, para que la jornada no dependa de otros servicios.
- **Las copias no se editan:** solo cambian al consumir un evento de su dueño.
- **Una copia puede llegar con retraso.** Mientras tanto se rechaza la operación, por ejemplo votar justo después de
  abrir la elección, y se puede repetir. Los riesgos están en el [ADR 0014](../adr/0014-datos-de-otros-servicios.md).

## Privacidad del voto

Se registra **quién** votó y **qué** se votó, sin guardar nada que una ambas cosas.

```mermaid
flowchart LR
    subgraph tx["Una sola transacción de VotingService"]
        p["<b>participation</b><br/>elección, CUI,<br/>mesa y fecha"]:::quien
        b["<b>ballot</b><br/>UUID aleatorio,<br/>elección y municipio"]:::que
        s["<b>ballot_selection</b><br/>cargo y candidatura<br/>o voto en blanco"]:::que
        b --- s
    end
    voto["Voto"] --> p
    voto --> b

    classDef quien fill:#08427b,color:#fff,stroke:#052e56
    classDef que fill:#8a4b08,color:#fff,stroke:#5c3205
```

| Dónde | Garantía |
|---|---|
| Base de datos | La papeleta no lleva ciudadano, mesa ni fecha, y ninguna tabla referencia a la otra |
| Transacción | Participación y papeleta se confirman juntas o no se confirma ninguna |
| Un voto por persona | `uq_participation` (elección, CUI). Repetir el voto responde 409 `ya-voto` |
| Inmutabilidad | Triggers impiden modificar o eliminar participaciones, papeletas y selecciones |
| Eventos | Votar no publica eventos ni escribe en el outbox |
| Otros servicios | Ningún evento lleva selecciones. `ResultadosDefinitivosPublicados` solo lleva la elección y la fecha |
| Logs | Se registran método, ruta, estado y duración; nunca el cuerpo, el CUI ni las selecciones |
| Respuesta | Solo confirma la elección y la fecha |
| Resultados | Se calculan al cerrar y solo se publican agregados |

`VotacionIT` comprueba la inmutabilidad, que no quede una participación sin papeleta y que los logs no muestren el
CUI ni las selecciones.

### Votos y cierre

La elección se cierra en `AdminElectoralService` y el evento tarda un momento en llegar. Aun así no entra ningún voto
tardío: la elección solo puede cerrarse a partir de la hora de cierre, y `VotingService` compara cada voto con esa
misma hora. Un voto en curso bloquea la copia de la elección en modo compartido y el escrutinio en modo exclusivo, así
que el escrutinio lo espera y lo cuenta. Detalle en el [ADR 0018](../adr/0018-escrutinio-despues-del-cierre.md).

### Límites conocidos

| Límite | Tratamiento |
|---|---|
| Si en un municipio vota una sola persona, o todas votan igual, el resultado municipal revela su voto | El enunciado exige resultados por municipio. Un sistema real fijaría un mínimo de papeletas por ámbito |
| Quien administre PostgreSQL podría relacionar filas de la misma transacción con metadatos internos | Es el costo de confirmar ambas juntas. Se limita el acceso a la base; un sistema real cifraría las papeletas |
