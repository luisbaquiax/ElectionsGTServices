# ADR 0014: Datos que un servicio necesita de otro

## Estado

Aceptado el 27 de diciembre de 2026.
Implementado en `AdminElectoralService`, que publica los datos, y en la consulta del correo desde
`NotificationService`, en la copia de la elección de `PadronService` y en las copias de `VotingService`.

## Contexto

En el Proyecto 1, `voting` consultaba la elección, la papeleta y el padrón por interfaces del mismo
proceso. Ahora están en otras bases, que no puede leer. El enunciado (sección 2, regla 3) permite que
votación obtenga el padrón con una copia local o con consultas HTTP. Exige copias locales de la elección y
la papeleta en votación, y de la elección en empadronamiento.

## Alternativas para el padrón

| Criterio | Copia local por `EmpadronamientoConfirmado` | Consulta HTTP a `PadronService` |
|---|---|---|
| Votar si `PadronService` está caído | Sí | No |
| Carga durante la jornada | Una consulta local por voto | Una llamada entre servicios por voto |
| Vigencia | Puede llegar con retraso | Siempre actual |
| Datos personales | El CUI, la mesa y el municipio quedan en dos bases | En una sola |

## Decisión

| Consumidor | Dato | Cómo lo obtiene | Dueño |
|---|---|---|---|
| Padron | Elección y fecha límite | Copia por `EleccionProgramada` | AdminElectoral |
| Voting | Elección y su estado | Copia por `EleccionProgramada`, `EleccionAbierta` y `EleccionCerrada` | AdminElectoral |
| Voting | Papeleta congelada y municipios | Copia por `EleccionProgramada` | AdminElectoral |
| Voting | Padrón: CUI, mesa y municipio | Copia por `EmpadronamientoConfirmado` | Padron |
| Notification | Correo de un ciudadano | HTTP a `Users` al preparar el envío | Users |

- Las copias son de solo lectura para quien las recibe. Solo cambian al consumir un evento.
- Los ids de otro servicio se guardan sin clave foránea.
- El correo no se copia: puede faltar o cambiar, y una demora solo retrasa la notificación.

## Vigencia y riesgos

| Riesgo | Efecto | Mitigación |
|---|---|---|
| `EmpadronamientoConfirmado` se retrasa | El ciudadano recibe «no empadronado» al votar | El empadronamiento termina antes de la jornada; hay outbox, reintentos y cola de fallidos |
| Un evento termina en la cola de fallidos | La copia queda incompleta | Revisar la cola y reenviar; el consumidor es idempotente |
| `EleccionAbierta` se retrasa | Se rechazan votos por unos instantes | El ciudadano puede volver a intentar |
| Los eventos de Padron y AdminElectoral llegan en otro orden | Se conoce al votante antes que la elección | La copia del padrón no tiene clave foránea hacia la elección |

La papeleta no cambia después de programar la elección, así que su copia no pierde vigencia.

## Nombres de departamentos y municipios

`VotingService` los necesita para el PDF, y en el Proyecto 1 venían de RENAP. `AdminElectoralService` los guarda
al crear o modificar el centro, cuando ya consulta el catálogo, y los incluye en `EleccionProgramada`. Así,
programar la elección no llama a RENAP y votación no necesita otra integración. Si RENAP cambia un nombre
después, se conserva el que tenía al configurar el centro.
