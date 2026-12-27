# ADR 0012: Extracción de servicios

## Estado

Aceptado el 27 de diciembre de 2026. Reemplaza el ADR 0003.
Implementado: los siete proyectos, sus bases y la lógica de `Users`.

## Contexto

El Proyecto 1 es un monolito modular con los módulos `users`, `renap`, `adminelectoral`, `files`,
`voting` y `notifications`. El enunciado (sección 2) fija estas reglas:

1. La capacidad y la ocupación de las mesas permanecen en el monolito.
2. El padrón y la votación salen de él, juntos o separados.
3. Notificaciones es un servicio obligatorio.
4. Se admiten servicios adicionales si se justifican. No dan puntos adicionales.

En el Proyecto 1, el padrón y las mesas estaban en el mismo módulo y se confirmaban en una sola transacción.

## Decisión

| Servicio | Responsabilidad | Base propia | Razón para separarlo |
|---|---|---|---|
| `AdminElectoralService` (el monolito) | Elecciones, centros, mesas y ocupación, partidos, candidaturas y archivos | `bd_adminelectoral` | Conserva los módulos restantes |
| `Users` | Cuentas, registro, login y emisión del JWT | `bd_users` | Aísla las credenciales y mantiene el login disponible si cae el monolito |
| `PadronService` | Padrón y SAGA de empadronamiento | `bd_padron` | Su carga se concentra antes de la jornada |
| `VotingService` | Papeleta, voto, participación, escrutinio y resultados | `bd_voting` | Su carga se concentra en la jornada, y protege el voto en una base aparte |
| `NotificationService` | Correos, reintentos y su registro | `bd_notifications` | Depende de un proveedor externo cuyos fallos no deben afectar los trámites |

`Gateway` y `EurekaService` son infraestructura. Cada servicio tiene su base, su usuario de PostgreSQL y
sus migraciones en un mismo servidor. Ese usuario no puede conectarse a las demás bases.

### Diferencia con la descomposición propuesta

El enunciado propone que el monolito administre las cuentas y emita los tokens (secciones 2 y 9). Aquí lo
hace `Users`:

- El formato, el emisor (`iss=electionsgt`) y el secreto compartido son los del Proyecto 1. El Gateway y los
  servicios validan los tokens como pide la sección 9.
- El acoplamiento era bajo: `users` solo dependía de RENAP, y solo notificaciones consumía su API.
- El catedrático dejó la descomposición a criterio del estudiante.

## Alternativas

| Alternativa | A favor | Por qué se descartó |
|---|---|---|
| `users` en el monolito | Sigue la propuesta literal; un despliegue y una base menos | Si cae el monolito, nadie puede iniciar sesión, y las credenciales comparten base con el resto |
| Padrón y votación en un solo servicio | Sin copia del padrón ni eventos entre ellos | Tienen picos en periodos distintos, y una falla del empadronamiento afectaría la votación |
| `files` como servicio | Podría reutilizarse | Solo lo usan partidos y candidaturas; agregaría una llamada y otra compensación |
| Extraer solo dos servicios | Cumple el mínimo con menos operación | No separa las cargas que describe el enunciado |

## Consecuencias

- **Disponibilidad:** quien ya tiene un token puede votar aunque estén caídos `Users`, `PadronService` o
  el monolito. Si cae `Users`, nadie nuevo puede iniciar sesión hasta que se recupere.
- **Consistencia:** empadronar ya no es una transacción local (ADR 0013) y varios datos llegan con retraso
  (ADR 0014).
- **Operación:** hay más procesos, bases e imágenes. Cada servicio repite su copia de `shared`, para no crear
  una librería de negocio que los obligue a cambiar juntos.
