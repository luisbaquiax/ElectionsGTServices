# ADR 0008: Privacidad y consistencia del voto

## Estado

Aceptado.

## Contexto

Cada ciudadano emite una sola papeleta, incluso ante solicitudes simultáneas. Quién votó y qué se
votó se confirman juntos, pero ningún dato, evento, log o reporte puede relacionarlos.

## Decisión

### Una sola papeleta

- `uq_participation` admite una participación por elección y ciudadano.
- La participación se inserta con `ON CONFLICT DO NOTHING`. Ante votos simultáneos, los demás
  esperan al primero y responden 409 `ya-voto`. Como no hay error de base, PostgreSQL no escribe
  el CUI en su log.
- Lo primero que se comprueba es si el ciudadano ya votó. Un reintento responde lo mismo aunque
  cambien las selecciones o haya terminado la jornada. No hay idempotencia (ADR 0002).

### Confirmación conjunta y cierre

- Participación, papeleta y selecciones se guardan en una transacción.
- El voto bloquea la elección en modo compartido: los votos no se esperan entre sí. El cierre la
  bloquea en modo exclusivo, así que espera a los votos en curso y los cuenta.
- El escrutinio corre en la transacción del cierre. Si falla, la elección sigue `ABIERTA`.

### Separación

- La papeleta lleva un UUID aleatorio, la elección, el municipio y las selecciones. No lleva
  ciudadano, mesa ni fecha.
- La respuesta del voto solo incluye la elección y la fecha.
- Votar no publica eventos ni envía correos, así que ningún mensaje entre módulos ni ninguna
  notificación lleva la identidad junto con las selecciones. El correo del empadronamiento
  solo informa el centro y la mesa.
- Los objetos del voto redefinen `toString`, porque Spring escribe el cuerpo con nivel `DEBUG`.
- Los triggers de la base impiden modificar o eliminar participaciones y papeletas.

## Límites conocidos

| Límite | Tratamiento |
|---|---|
| Donde vota una sola persona, o todas votan igual, el resultado municipal revela su voto. | El enunciado exige resultados por municipio. Se publican completos y se documenta. Un sistema real fijaría un mínimo de papeletas por ámbito. |
| Quien administre PostgreSQL podría relacionar filas de la misma transacción (`xmin`, orden físico o WAL). | No se puede evitar sin perder la confirmación conjunta. Se limita el acceso a la base y sus respaldos. Un sistema real usaría cifrado de las papeletas. |

Los datos de demostración muestran el primer límite: 15 municipios tienen una sola papeleta.

## Alternativas descartadas

- **Guardar la papeleta en otra transacción o en una cola:** dificulta relacionar las filas, pero
  un fallo dejaría una participación sin papeleta.
- **Ocultar ámbitos con pocas papeletas:** protege el voto, pero contradice el enunciado.
