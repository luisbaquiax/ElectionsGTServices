# 05 · Seguridad y resiliencia

## Autenticación

| | Token de usuario | Credencial de servicio |
|---|---|---|
| Lo emite | `Users`, al iniciar sesión | El servicio que hace la llamada |
| Emisor (`iss`) | `electionsgt` | El nombre del servicio, por ejemplo `padron-service` |
| Rol | Ciudadano, revisor o administrador | `SERVICE` |
| Vigencia | 1 hora | 1 minuto |
| Sirve para | Rutas de usuario | Rutas `/internal/**` |

El Gateway valida el JWT en la entrada, y **cada servicio lo vuelve a validar** junto con los permisos. Llamar a un
servicio directamente, sin pasar por el Gateway, no evita ningún control:

| Caso | Respuesta |
|---|---|
| Petición directa sin credencial | 401 |
| Usuario sin el rol necesario | 403 |
| Usuario en una ruta interna | 403 |
| Servicio no autorizado, o credencial de servicio de más de 5 minutos | 401 |
| Credencial de servicio en una ruta de usuario | 403 |

**Público, sin token:** registro, login, territorios, elecciones, partidos y candidaturas, participación, resultados
publicados y archivos públicos.

**Secretos:** se leen de `infra/.env`, que Git ignora. `infra/.env.example` muestra qué variables existen.

**Límite conocido:** todos los servicios comparten el secreto que firma los JWT; quien lo obtenga puede firmar como
cualquiera. Se reduciría con claves asimétricas por servicio ([ADR 0016](../adr/0016-comunicacion-y-seguridad-entre-servicios.md)).

## Resiliencia

| Llamada | Patrón | Si falla |
|---|---|---|
| Padron → AdminElectoral | Tiempo máximo, reintentos y **CircuitBreaker** | 503 o 504, y la SAGA compensa si hace falta |
| Notification → Users | Tiempo máximo, reintentos y **fallback** | La notificación sigue `PENDIENTE` y se intenta después |
| Notification → SMTP | Reintentos programados | Tras 5 intentos queda `FALLIDA`; el administrador puede reintentarla |
| Servicios → RENAP | Tiempo máximo | 503 o 504, sin operaciones incompletas |

### Valores de Padron → AdminElectoral

| Parámetro | Valor |
|---|---|
| Conexión y respuesta | 2 s cada una |
| Intentos | 3, con esperas de 0.5 s y 1 s |
| Ventana del circuito | Últimas 10 llamadas, mínimo 5 |
| Se abre con | 50 % de fallos |
| Tiempo abierto | 10 s, y luego 2 llamadas de prueba |

- **Se reintenta** solo ante 503, tiempo agotado o conexión rechazada; nunca ante 400, 401, 403, 404 o 409.
- **Cuentan para el circuito** los errores 5xx y de red. Un 409 `sin-cupo` es una respuesta válida y no lo abre.
- **Reintentar es seguro** porque reservar y liberar son idempotentes.
- **El Gateway no reintenta** y espera 15 s: más que el peor caso de estos reintentos, 14.5 s.
- Los valores se cambian en `infra/.env`. Para la demostración se baja el mínimo de llamadas a 3.

```mermaid
stateDiagram-v2
    [*] --> Cerrado
    Cerrado --> Abierto : 50 % de fallos
    Abierto --> Semiabierto : 10 s
    Semiabierto --> Cerrado : las pruebas responden
    Semiabierto --> Abierto : las pruebas fallan
```

Con el circuito abierto se responde 503 sin llamar. La justificación está en el [ADR 0017](../adr/0017-resiliencia.md).

## Estados de una notificación

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE
    PENDIENTE --> ENVIADA : el SMTP la acepta
    PENDIENTE --> PENDIENTE : falla, espera de 10 s a 10 min
    PENDIENTE --> FALLIDA : 5 intentos
    FALLIDA --> PENDIENTE : reintento del administrador
    ENVIADA --> [*]
```
