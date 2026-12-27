# ADR 0016: Comunicación y seguridad entre servicios

## Estado

Aceptado el 27 de diciembre de 2026.
Implementado: rutas del Gateway, validación en cada servicio, credencial de servicio y traza por HTTP.
También los endpoints internos, la llamada de `NotificationService` a `Users` y las de `PadronService` a las
reservas.

## Contexto

Las llamadas internas van directas, sin pasar por el Gateway, y se resuelven con Eureka (secciones 7 y 8).
Cada servicio valida las credenciales por sí mismo, porque una petición puede llegarle directamente. Una
compensación o un consumidor de eventos necesita llamar a otro servicio sin que haya un usuario conectado
(sección 9).

## Cuándo usar HTTP y cuándo eventos

- **HTTP**, si se necesita la respuesta para continuar.
- **Evento**, si solo se informa algo que ya ocurrió.

| Llama | A | Para |
|---|---|---|
| `PadronService` | `AdminElectoralService` | Reservar y liberar un lugar |
| `NotificationService` | `Users` | Obtener el correo de un ciudadano |

## Alternativas para autenticar servicios

| Alternativa | A favor | Por qué se descartó |
|---|---|---|
| Clave fija compartida (`X-Clave-Interna`, usada en TransportesGT) | Simple | No identifica a quien llama ni expira, como exige la sección 9 |
| Propagar el token del usuario | Conserva la identidad | No sirve para compensaciones ni consumidores |
| Token de servicio emitido por otro servicio | Emisión centralizada | Si el emisor cae, nadie puede llamar |
| **JWT corto firmado por quien llama** | Identifica al servicio, expira y no depende de otro | Todos comparten el secreto de firma |

## Decisión

- **Credencial de servicio:** cada servicio firma su JWT con `iss` igual a su nombre, rol `SERVICE` y un minuto
  de vigencia. Quien lo recibe rechaza los que duran más de cinco.
- **Autorización:** cada servicio declara qué servicios pueden llamarlo. `AdminElectoralService` acepta a
  `padron-service`, y `Users` a `notification-service`.
- **Rutas internas:** van bajo `/internal/**`, no tienen ruta en el Gateway y solo aceptan `SERVICE`. Las rutas
  de usuario rechazan ese rol.
- **Tokens de usuario:** los emite `Users` y nunca llevan el rol `SERVICE`.
- **Gateway:** valida el JWT en la entrada, define CORS y deja públicas solo las rutas públicas del Proyecto 1.
- **Datos personales:** el CUI viaja en el cuerpo de las llamadas internas, no en la URL, para que no quede en
  los registros de acceso.
- **Traza:** `X-Correlation-Id` se propaga por HTTP y en los mensajes, y aparece en los logs como `traceId`.
  Los logs son JSON (formato ECS de Spring Boot): una línea por registro, con `service.name` y `traceId`.

| Caso | Respuesta |
|---|---|
| Petición directa sin credencial | 401 |
| Usuario en una ruta interna | 403 |
| Servicio no autorizado, o credencial de servicio de larga duración | 401 |
| Credencial de servicio en una ruta de usuario | 403 |

## Consecuencias

- **Secreto compartido:** quien lo obtenga puede firmar como cualquier servicio. Es el modelo que fija la
  sección 9. Con claves asimétricas por servicio se reduciría el riesgo.
- **RabbitMQ** no usa JWT: tiene sus propias credenciales, externas a Git.
- **Relojes:** la vigencia corta exige que los servicios tengan la hora sincronizada.
