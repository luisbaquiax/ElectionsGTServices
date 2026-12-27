# ADR 0018: Escrutinio después del cierre y privacidad del voto

## Estado

Aceptado el 27 de diciembre de 2026: la sección 4 del enunciado fija el flujo por eventos. Modifica el ADR 0008.
Implementado y probado en `AdminElectoralService` (el cierre y el paso a `PUBLICADA`) y en `VotingService` (el voto, el
escrutinio y la publicación).

## Contexto

En el Proyecto 1, el escrutinio corría en la transacción que cerraba la elección: si fallaba, la elección
seguía `ABIERTA`. Ahora el cierre ocurre en `AdminElectoralService` y el escrutinio en `VotingService`, que lo
inicia al recibir `EleccionCerrada`. Entre ambos hay una demora.

## Decisión

1. `AdminElectoralService` cierra la elección y guarda `EleccionCerrada` en su outbox.
2. `VotingService` la recibe. En una transacción bloquea su copia de la elección, la marca `CERRADA` y
   consolida los votos.
3. El administrador publica los resultados preliminares y después los definitivos en `VotingService`.
4. Al publicar los definitivos se emite `ResultadosDefinitivosPublicados`, y `AdminElectoralService` lleva la
   elección a `PUBLICADA`.

### Votos durante la demora

**No se acepta ningún voto después del cierre**, aunque el evento no haya llegado:

- La elección solo puede cerrarse a partir de la hora de cierre de la jornada.
- `VotingService` compara cada voto con esa misma hora, guardada en su copia.
- Un voto en curso bloquea la copia de la elección en modo compartido. El escrutinio la bloquea en modo
  exclusivo, así que espera a que termine y lo cuenta.

Esto supone que los servicios tienen la hora sincronizada.

### Privacidad del voto

- Participación y papeleta se confirman juntas en una transacción de `VotingService`. Ninguna guarda una
  referencia a la otra.
- La papeleta no contiene ciudadano, mesa ni fecha.
- Emitir un voto no publica eventos ni escribe en el outbox. El `traceId` de un voto no debe aparecer en un
  log junto con sus selecciones.
- `EmpadronamientoConfirmado` lleva CUI, mesa y municipio, nunca selecciones.
- `ResultadosDefinitivosPublicados` solo lleva la elección y la fecha.

## Alternativas

| Alternativa | Por qué se descartó |
|---|---|
| Que el cierre llame por HTTP al escrutinio y espere | Contradice el flujo del enunciado; el monolito no podría cerrar si votación está caída |
| Esperar a que se confirme el escrutinio para cerrar | Exige otra SAGA para una operación que se puede reintentar |

## Consecuencias

- **La elección puede estar `CERRADA` sin resultados:** consultar o publicar responde que el escrutinio no está
  disponible. Si falla, el consumidor lo reintenta y no se revierte el cierre.
- **Estado final con demora:** los resultados pueden ser `DEFINITIVO` unos instantes antes de que la elección
  pase a `PUBLICADA`.
- **La copia no llega a `PUBLICADA`:** en `VotingService` la elección queda `CERRADA`; que los resultados sean
  definitivos lo dice su publicación.
- **Eventos en desorden:** el estado de la copia nunca retrocede. Si la apertura llega antes que la elección, falla
  y se reintenta.
- **Evento repetido:** no cuenta los votos dos veces, por `processed_event` y porque el escrutinio de una
  elección se guarda una sola vez.
