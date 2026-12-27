# 06 · Operación y pruebas

## Arranque

Los pasos completos, con la demostración y el sistema normal, están en [infra/README.md](../../infra/README.md).

| Herramienta | Dirección |
|---|---|
| Gateway | `http://localhost:8080` |
| Panel de Eureka | `http://localhost:8081` |
| Consola de RabbitMQ | `http://localhost:15672` |
| Consola de MinIO | `http://localhost:9001` |
| Bandeja de Mailpit | `http://localhost:8025` |

## Health checks

Cada servicio publica `/actuator/health`, que incluye su base y RabbitMQ. También se consulta por el Gateway, por
ejemplo `/padron-service/actuator/health`. Docker Compose usa estos estados para arrancar en orden.

## Logs y trazas

Todos los servicios escriben JSON, una línea por registro, con `service.name` y `traceId`. El mismo `traceId` recorre
el Gateway, las llamadas HTTP y los eventos. Para seguir una petición:

```bash
docker compose logs --no-log-prefix | grep '<traceId>'
```

## Pruebas

Las unitarias se ejecutan con `sh ./mvnw test`. Las de integración usan PostgreSQL y RabbitMQ reales, con
Testcontainers, y necesitan Docker: `sh ./mvnw verify` ejecuta ambas.

| Qué se comprueba | Prueba |
|---|---|
| Si falla el padrón, se libera el lugar | `EmpadronamientoIT.siFallaElPadronLiberaElLugarYNoQuedaNada` |
| Si la reserva no responde, se compensa | `EmpadronamientoIT.siLaReservaNoRespondeATiempoResponde504YLiberaElLugar` |
| Se retoman las SAGA interrumpidas | `EmpadronamientoIT.retomaLasSagaInterrumpidas` |
| Circuito abierto: 503 sin llamar | `EmpadronamientoIT.conElCircuitoAbiertoResponde503SinLlamar` |
| Evento duplicado: un registro y un correo | `NotificacionesIT.unEventoRepetidoDejaUnSoloRegistroYUnSoloCorreo` |
| Evento duplicado en la copia de la elección | `EmpadronamientoIT.unEventoRepetidoNoTieneEfecto` |
| Reservas simultáneas sin exceder la capacidad | `ReservasIT.nuncaExcedeLaCapacidadDeLasMesas` |
| Liberar dos veces libera un solo lugar | `ReservasIT.liberarDosVecesLiberaUnSoloLugar` |
| Votos simultáneos: una sola papeleta | `ConcurrenciaVotoIT.elMismoCiudadanoDejaUnaParticipacionYUnaPapeleta` |
| El cierre espera al voto en curso | `ConcurrenciaVotoIT.elCierreEsperaAlVotoEnCursoYLoCuenta` |
| Los logs no revelan el voto | `VotacionIT.losLogsNoMuestranElCuiNiLasSelecciones` |

## Evidencia ejecutable

| Qué muestra | Archivo |
|---|---|
| Registro, login y 401 | [01-acceso.http](../http/produccion/01-acceso.http) |
| 401 y 403 directos al servicio, sin pasar por el Gateway | [04-elecciones.http](../http/produccion/04-elecciones.http), peticiones 18 a 20 |
| SAGA exitosa | [06-empadronamiento.http](../http/produccion/06-empadronamiento.http) |
| SAGA compensada y circuito abierto | [06b-saga-fallos.http](../http/produccion/06b-saga-fallos.http) |
| Notificaciones, estados y reintento | [07-notificaciones.http](../http/produccion/07-notificaciones.http) |
| Evento duplicado ignorado | [07b-evento-duplicado.http](../http/produccion/07b-evento-duplicado.http) |
| Votación, cierre, escrutinio y publicación | [08-ciclo-completo.http](../http/produccion/08-ciclo-completo.http) |
