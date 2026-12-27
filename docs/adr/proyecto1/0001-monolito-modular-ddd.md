# ADR 0001: Monolito modular y límites de los módulos

## Estado

Aceptado. Actualizado el 21 de diciembre de 2026 con los seis módulos implementados.

## Contexto

El sistema cubre procesos con reglas y datos distintos: cuentas de acceso, consulta de
ciudadanos en RENAP, preparación de la elección, votación secreta, archivos y correos. El
enunciado exige un monolito modular con límites de dominio claros. Además, el voto tiene una
restricción fuerte: ningún dato, evento ni log puede relacionar a un ciudadano con sus
selecciones.

Hace falta decidir cuántos módulos hay, qué datos posee cada uno y cómo se comunican, de modo
que los límites se puedan verificar y no dependan solo de la disciplina del equipo.

## Decisión

La aplicación es un único despliegue de Spring Boot dividido en seis módulos de Spring Modulith
más `shared`. Cada módulo es un contexto delimitado y es dueño de un esquema de PostgreSQL.

| Módulo | Responsabilidad | Datos propios | Publica |
|---|---|---|---|
| `renap` | Adaptador del RENAP simulado: ciudadanos y catálogos territoriales | Ninguno (ADR 0004) | `ICiudadanoLookup`, `ITerritorioLookup` |
| `users` | Registro de ciudadanos, login, emisión de JWT, personal precargado | `users.app_user` | `IUsuarioLookup`; evento `CuentaRegistrada` |
| `files` | Metadatos, validación y acceso a archivos en el almacenamiento externo | `files.stored_file` | `IArchivoStorage` |
| `adminelectoral` | Elección y calendario, centros y mesas, padrón, partidos, candidaturas y revisiones | Esquema `adminelectoral` (7 tablas) | `IEleccionLookup`, `IEleccionControl`, `IPadronLookup`, `ICandidaturaLookup`; enums públicos; eventos de trámites y `EleccionCerrada` |
| `voting` | Participación, papeletas, escrutinio y publicación de resultados | Esquema `voting` (5 tablas) | Nada: ningún módulo depende de él |
| `notifications` | Registro y envío de correos, reintentos | `notifications.notification` | Nada: solo escucha eventos |
| `shared` | Errores y Problem Details, seguridad JWT, CORS, paginación, idempotencia, reloj | `shared.idempotency_key` | Contratos en `application/api` |

### Por qué estos límites

- **`adminelectoral` agrupa toda la preparación.** Al principio la elección era un módulo aparte.
  Se fusionó porque para programar la elección hay que revisar a la vez centros, mesas y
  candidaturas aprobadas. Además, cada inscripción y cada empadronamiento depende del estado y
  los plazos de la elección. Separarlos obligaba a hacer llamadas en ambos sentidos y a coordinar
  transacciones entre módulos. Dentro del módulo, cada subdominio tiene sus propias capas:
  `eleccion`, `centrosvotacion`, `padron` e `inscripcion`. `comun` solo contiene lo que usan dos
  o más de ellos.
- **`voting` está separado de `adminelectoral`.** Un límite propio aísla los datos sensibles del
  voto: su esquema no tiene columnas que relacionen la participación con la papeleta (ADR 0008).
  `voting` consulta la elección, el padrón y la papeleta, pero `adminelectoral` nunca lee votos.
  El escrutinio se dispara con el evento `EleccionCerrada`, así que no se crea una dependencia
  inversa.
- **`renap` no tiene esquema.** Aísla el protocolo, el token OAuth y los errores del proveedor.
  Si el contrato de RENAP cambia, solo cambia este módulo.
- **`users` solo maneja acceso.** El enunciado no pide gestión de usuarios. El rol de
  representante no es un dato de `users`: se deriva del partido registrado en `adminelectoral`.
- **`files` y `notifications` envuelven servicios externos.** Así, el resto del sistema no
  depende de MinIO ni de SMTP. `notifications` reacciona a eventos; los módulos que originan un
  trámite no conocen plantillas, destinatarios ni reintentos.
- **`shared` no contiene reglas de negocio.** No depende de ningún módulo y solo tiene
  preocupaciones transversales.

### Reglas de dependencia

Un módulo solo usa de otro su API pública:

- interfaces y records de `application/api`, declarados con `@NamedInterface("api")`;
- los eventos de `application/api/events`;
- en `adminelectoral`, los enums de `application/api/enums`.

Dominio, casos de uso, puertos y adaptadores son internos. Cada `package-info.java` declara sus
dependencias permitidas:

| Módulo | Puede depender de |
|---|---|
| `renap`, `files` | `shared` |
| `users` | `renap :: api`, `shared` |
| `adminelectoral` | `renap :: api`, `files :: api`, `shared` |
| `voting` | `adminelectoral :: api`, `:: enums`, `:: events`, `renap :: api`, `shared` |
| `notifications` | `users :: api`, `:: events`, `adminelectoral :: api`, `:: enums`, `:: events`, `shared` |

El grafo es acíclico. Dos pruebas lo verifican:

- `ApplicationModules.verify()` comprueba ciclos y accesos a paquetes internos.
- `ArquitecturaTest` comprueba que las entidades, repositorios y mappers de persistencia solo
  se usen dentro de su módulo.

### Datos

Ningún módulo lee ni escribe tablas de otro esquema. Entre esquemas no hay claves foráneas ni
asociaciones JPA: se guardan identificadores (`election_id`, `candidacy_id`, `*_file_id`, CUI) y
el módulo dueño los valida mediante su API. Las claves foráneas solo existen dentro de un mismo
esquema (ADR 0003).

### Comunicación

| Mecanismo | Cuándo se usa | Ejemplos |
|---|---|---|
| Llamada síncrona a la API | El que llama necesita una respuesta para continuar | `voting` consulta el padrón antes de aceptar un voto; `adminelectoral` guarda un logotipo en `files` |
| Evento dentro de la misma transacción | La reacción debe confirmarse junto con el cambio | `EleccionCerrada` ejecuta el escrutinio; las notificaciones obligatorias quedan registradas antes del commit |
| Evento después del commit | La reacción no debe revertir el trámite | Envío de correos; aviso de cuenta registrada |

Ninguna operación del voto publica eventos, de modo que ningún mensaje lleva identidad junto con
selecciones.

## Alternativas descartadas

| Alternativa | Motivo |
|---|---|
| Monolito en capas sin módulos | Nada impide que un caso de uso lea tablas de otro contexto; los límites no se verifican |
| Un módulo por entidad (partido, candidatura, mesa, elección) | Las reglas de programación y plazos quedarían repartidas y con dependencias cíclicas |
| `elections` como módulo aparte de `adminelectoral` | Fue la primera versión; generaba llamadas en ambos sentidos al programar la elección y al inscribir |
| `voting` dentro de `adminelectoral` | Mezcla datos del voto con datos de identidad y debilita la garantía de privacidad |
| Microservicios desde el inicio | Agregan red, consistencia eventual y operación sin una necesidad real (ADR 0003) |

## Consecuencias

- Los límites se verifican en cada compilación de pruebas, no solo por convención.
- Las operaciones que tocan varios módulos se confirman en una sola transacción local, sin sagas.
- Cada módulo puede extraerse más adelante: ya tiene esquema propio, contratos públicos y eventos.
- Algunas consultas que cruzan módulos se resuelven en memoria o en dos pasos en lugar de con un
  `JOIN`. Por ejemplo, los resultados combinan los conteos de `voting` con los nombres de
  `adminelectoral`.
- El diagrama de módulos está en `docs/manualtecnico/diagramas/01-arquitectura.md`.
