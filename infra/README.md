# Manual de ejecución

Hay dos formas de levantar el sistema. Usan los mismos puertos, así que **se levanta una u otra**, y cada una
guarda sus datos en volúmenes propios.

| | Normal ("producción") | Demostración |
|---|---|---|
| Para mostrar | Todo el flujo desde cero, con la SAGA y el circuito en vivo | Consultas con datos, votar, cerrar y publicar |
| Datos al empezar | Base vacía | Elección `EG-2027` abierta, 50 empadronados, 30 votos |
| Cuentas | Las de `infra/.env` | Incluidas |
| Correo | Mailpit: <http://localhost:8025> | Mailpit: <http://localhost:8025> |
| Peticiones | `docs/http/produccion` | `docs/http/demo` |
| Ambiente en IntelliJ | `dev` | `demo` |

Todos los comandos se ejecutan **desde `ElectionsGTServices/infra`**.

## Resumen de comandos

Desde `ElectionsGTServices/infra`, con `.env` ya preparado (sección 1). Antes de cambiar de sistema, detener el otro.

### Con el código local

Compila lo que hay en el equipo. `IMAGE_TAG=local` evita reemplazar las imágenes `1.0.0` descargadas o publicadas.

```bash
# Normal
IMAGE_TAG=local docker compose up -d --build

# Demostración
IMAGE_TAG=local docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d --build
```

### Con las imágenes de Docker Hub

Usa la versión de `IMAGE_TAG` en `.env` (`1.0.0`) y no compila nada.

```bash
# Normal
docker compose pull
docker compose up -d --no-build

# Demostración
docker compose -f docker-compose.yml -f docker-compose.demo.yml pull
docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d --no-build
```

### Ver, detener y borrar

Son iguales con código local o con imágenes de Docker Hub.

| Acción | Normal | Demostración |
|---|---|---|
| Ver el estado | `docker compose ps` | `docker compose -p electionsgt-demo ps` |
| Ver los logs | `docker compose logs -f <servicio>` | `docker compose -p electionsgt-demo logs -f <servicio>` |
| Detener, sin borrar datos | `docker compose down` | `docker compose -p electionsgt-demo down` |
| **Detener y borrar sus datos** | `docker compose down -v` | `docker compose -p electionsgt-demo down -v` |

> **Con el código local, poner `IMAGE_TAG=local` en todos los `up`**, también en los de las secciones siguientes
> que no lo muestran. Sin él, Compose recrea los contenedores con la versión de `.env`.

## 1. Preparación (una sola vez)

1. Si no existe `.env`: `cp .env.example .env`, y completar los secretos y `CLIENT_ID` / `CLIENT_SECRET` de RENAP.
2. Para el sistema normal, definir en `.env`:

   | Variable | Valor |
   |---|---|
   | `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Usuario `admin` |
   | `REVISOR1_USERNAME`, `REVISOR1_EMAIL`, `REVISOR1_PASSWORD` | Usuario `revisor1` |
   | `REVISOR2_USERNAME`, `REVISOR2_EMAIL`, `REVISOR2_PASSWORD` | Usuario `revisor2` |
   | `RELOJ_CONFIGURABLE` | `true` |
   | `MAIL_HOST`, `MAIL_PORT` | `mailpit` y `1025`, los valores de `.env.example` |

   Las contraseñas llevan al menos 8 caracteres. Una cuenta que ya se creó no cambia al editar `.env`.
   `MAIL_HOST=localhost` no sirve: dentro del contenedor es el propio contenedor.

   **Correo real (opcional).** Con Gmail: `MAIL_HOST=smtp.gmail.com`, `MAIL_PORT=587`, `MAIL_USERNAME`,
   `MAIL_PASSWORD` con una contraseña de aplicación, `MAIL_SMTP_AUTH=true`, `MAIL_SMTP_STARTTLS=true` y
   `MAIL_REMITENTE` vacío. La demostración usa siempre Mailpit.
3. Para los `.http` de producción, en `docs/http`: copiar `http-client.private.env.example.json` como
   `http-client.private.env.json` y poner las mismas contraseñas de `ADMIN_PASSWORD` y `REVISOR1_PASSWORD`,
   y `RABBITMQ_USER` y `RABBITMQ_PASSWORD` para `07b-evento-duplicado`. Git lo ignora. La demostración solo lo
   necesita si se ejecuta `07b` en ella.

## 2. Demostración

```bash
docker compose down                                                             # detiene el normal; no borra datos
IMAGE_TAG=local docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d --build
docker compose -p electionsgt-demo ps                                           # esperar "healthy"
```

`--build` solo hace falta la primera vez o si cambió el código.

En IntelliJ, elegir el ambiente `demo` y ejecutar en orden:

| Archivo | Qué muestra | ¿Se puede repetir? |
|---|---|---|
| `01-archivos` | Archivo público y privado | Sí |
| `02-consultas` | Candidaturas, SAGA completada, compensada y fallida, ocupación, correos | Sí |
| `03-votacion` | Votar, doble voto, cerrar, escrutar y publicar | **No**, una vez por carga |
| `04-consultar-resultados` | Participación, resultados y PDF | Sí, después de `03` |

Cada archivo se puede ejecutar completo: donde hay que esperar un evento, la petición hace una pausa de 4 segundos.
Si `03-votacion` se ejecuta por segunda vez, votar, cerrar y publicar responden 409: es lo correcto, porque ya se
hizo. Para repetirlo hay que empezar de nuevo.

Cuentas: `admin` / `admin-demo-2027`; `revisor1` y `revisor2` / `revisor-demo-2027`; ciudadanos, su CUI /
`ciudadano-demo-2027`. Aún no vota: `3615917650103`. Ya votó: `2884964280101`.

**Empezar de nuevo.** La jornada va desde las 00:00 del día de la carga y dura 7 días (`DEMO_DURACION_JORNADA`).
Para volver a tener la elección abierta:

```bash
docker compose -p electionsgt-demo down -v      # borra SOLO los datos de demostración
docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d
```

**Volver al sistema normal:**

```bash
docker compose -p electionsgt-demo down
docker compose up -d
```

## 3. Sistema normal

```bash
docker compose -p electionsgt-demo down         # solo si la demostración está levantada
IMAGE_TAG=local docker compose up -d --build
docker compose ps                               # los 11 contenedores deben estar "healthy"
```

En IntelliJ, elegir el ambiente `dev` y ejecutar en este orden, **sobre una base vacía**:

| Orden | Archivo | Qué hace | Necesita antes |
|---|---|---|---|
| 1 | `01-acceso` | Registro y login; errores de RENAP | — |
| 2 | `02-territorios` | Departamentos y municipios (solo consultas) | — |
| 3 | `03-reloj` | **Login del administrador** y prueba del reloj | `ADMIN_*` |
| 4 | `04-elecciones` | Elección, centros y mesas | 01, 03 |
| 5 | `05-partidos-candidaturas` | Login del revisor, solicitudes y revisión | 01, 03, 04 y `REVISOR1_*` |
| 6 | `06-empadronamiento` | Programar la elección y SAGA correcta | 01, 03, 04, 05 |
| 7 | `06b-saga-fallos` | Compensación y CircuitBreaker | 06 y los valores de abajo |
| 8 | `07-notificaciones` | Registro de correos y reintentos | 01, 03, 05 |
| 9 | `07b-evento-duplicado` | El mismo evento dos veces: una notificación y un correo | 03 |
| 10 | `08-ciclo-completo` | Abrir, votar, cerrar, escrutar y publicar | 01, 03, 04, 05, 06 |
| 11 | `09-consultar-resultados` | Resultados y PDF | 08 |

- **`06b` va después de `06`**, aunque IntelliJ pueda mostrarlo antes en la lista. Se puede omitir: `07` y `08` no
  lo necesitan. Pero no puede hacerse después de `08`, porque la elección ya estará publicada.
- `02`, `07b` y `09` se pueden repetir. Los demás crean datos: el recorrido completo se hace **una vez por base**.
- Todos se pueden ejecutar completos, menos `06b-saga-fallos`, que va petición por petición porque necesita comandos
  en la terminal.

### Antes de `06b-saga-fallos`

En `.env`: `PADRON_PERFIL=demo`, `DEMO_CUI_FALLO=3615917650103` y `CIRCUITO_MINIMO_LLAMADAS=3`. Si se cambiaron con
el sistema levantado: `docker compose up -d padron-service`. Pueden quedarse puestos durante todo el recorrido.

Este perfil `demo` solo provoca el fallo del padrón; no carga los datos de demostración.

Durante el archivo hay dos pasos en la terminal:

| Petición | Antes de ejecutarla |
|---|---|
| 11 | `docker compose pause admin-electoral-service` |
| 12 | Nada: ejecutarla antes de 10 segundos, con el circuito abierto |
| 14 | `docker compose unpause admin-electoral-service` y esperar 20 segundos |

Usar `pause`, no `stop`: reiniciar un servicio devuelve su reloj a la hora real.

### Repetir el recorrido

> **Borra todos los datos del sistema normal.**

```bash
docker compose down -v
docker compose up -d
```

## 4. Otras cosas que mostrar

- **Votar con `PadronService` caído:** `docker compose pause padron-service` antes de votar (petición 13 de
  `produccion/08`, o 5 de `demo/03`) y `docker compose unpause padron-service` después. En la demostración, los
  comandos llevan `-p electionsgt-demo`.
- **Seguir una petición entre servicios:** copiar la cabecera `X-Correlation-Id` de la respuesta y buscarla en
  los logs. Con un registro de cuenta aparece en el Gateway, `users-service` y `notification-service`:

  ```bash
  docker compose logs --no-log-prefix | grep <valor>
  ```

- **Evento duplicado:** `produccion/07b-evento-duplicado` y, en los logs, `duplicado: se ignora`:

  ```bash
  docker compose logs --no-log-prefix notification-service | grep duplicado
  ```

- **Correos enviados:** <http://localhost:8025>. Se pierden al recrear el contenedor; el registro queda en
  `GET /api/v1/notificaciones`.
- **Eureka:** <http://localhost:8081>
- **RabbitMQ:** <http://localhost:15672>, con `RABBITMQ_USER` y `RABBITMQ_PASSWORD` de `.env`.

## 5. Si algo falla

| Síntoma | Causa probable |
|---|---|
| `container name is already in use` al levantar | El otro sistema sigue arriba: hacer su `down` |
| 401 en medio del recorrido | El token dura una hora (`JWT_EXPIRATION`): repetir el login |
| El login de `admin` da 401 | Falta `ADMIN_*` en `.env`, o la clave no coincide con la de `http-client.private.env.json` |
| `/api/v1/clock` da 404 | `RELOJ_CONFIGURABLE` no es `true` |
| 409 `transicion-fuera-de-fecha` o plazo vencido | Un servicio se reinició y perdió su hora simulada: repetir las peticiones del reloj |
| 409 al votar, cerrar o publicar | Ese recorrido ya se hizo en esta base: empezar de nuevo |
| 409 al crear la elección en `04` | La base no está vacía: ver "Repetir el recorrido" |
| Correos en `PENDIENTE` o `FALLIDA` | Revisar `MAIL_*` y ejecutar `docker compose up -d notification-service` |
| Un servicio no llega a `healthy` | `docker compose logs <servicio>` |
