# ADR 0019: Ubicación de las integraciones externas

## Estado

Propuesto. Implementado en `Users` y `AdminElectoralService`. Amplía el ADR 0004, que sigue vigente.

## Contexto

El enunciado deja al estudiante la ubicación de cada integración externa. RENAP se necesita en el registro de
cuentas, el empadronamiento, los centros y las candidaturas, que ahora están en tres servicios. RENAP
admite 60 solicitudes por minuto.

El diagrama de arquitectura del enunciado muestra a RENAP conectado solo al monolito, como «una ubicación
posible». Su diagrama de la SAGA muestra al servicio de empadronamiento consultándolo directamente, que es lo
que se adopta aquí.

## Alternativas para RENAP

| Alternativa | A favor | En contra |
|---|---|---|
| **Un adaptador en cada servicio que lo usa** | Sin intermediario; cada servicio pide solo los permisos que necesita | El adaptador se repite en tres servicios |
| Un servicio dedicado a RENAP | Un solo adaptador, y control central de la cuota | Otro punto de falla en cada trámite, y no lo pide el enunciado |
| Consultar a través del monolito | Reutiliza el código | Registrar una cuenta dependería del monolito |

## Decisión propuesta

| Integración | Servicio | Uso |
|---|---|---|
| RENAP, ciudadanos | `Users` | Existencia y habilitación al registrarse |
| RENAP, ciudadanos | `PadronService` | Existencia, habilitación, edad y municipio |
| RENAP, ciudadanos y territorios | `AdminElectoralService` | Representantes, candidatos y catálogos para los centros |
| MinIO | `AdminElectoralService` | Logotipos, fotografías y documentos |
| SMTP | `NotificationService` | Es el único que llama al proveedor de correo |

`VotingService` no llama a ningún sistema externo.

- Ninguna de estas llamadas ocurre dentro de una transacción (ADR 0004).
- Los tiempos máximos son configurables, y las credenciales están fuera de Git.
- No se guarda una copia de ciudadanos. En el padrón solo quedan el municipio y la habilitación verificados.

## Consecuencias

- **Cuota compartida:** los tres servicios usan las mismas credenciales, así que comparten el límite de 60
  solicitudes por minuto. Si se excede, el trámite responde 503.
- **Token por servicio:** cada uno obtiene y renueva el suyo.
- **Código repetido:** un cambio en el contrato de RENAP se aplica en tres lugares.
