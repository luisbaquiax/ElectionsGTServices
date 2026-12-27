# ADR 0004: Estrategia de integración con RENAP

## Estado

Aceptado. Actualizado el 22 de diciembre de 2026 con los consumidores de los módulos ya
implementados.

## Contexto

El RENAP simulado es la fuente oficial de ciudadanos (CUI, nombres, fecha de nacimiento,
municipio de residencia y habilitación) y de los catálogos de departamentos y municipios.
Tiene estas características:

- exige un token OAuth2 de *client credentials*;
- responde errores con Problem Details;
- admite 60 solicitudes por minuto;
- puede fallar o demorarse al azar;
- tiene CUI reservados con fallos fijos: `9999999990001` responde 503, `9999999990002`
  responde 500 y `9999999990003` tarda 30 segundos y luego responde 503.

El enunciado pide elegir, para ciudadanos y para catálogos, entre consulta bajo demanda,
migración, sincronización o una estrategia híbrida. También pide documentar cómo se evitan los
duplicados, cómo se verifica la vigencia, cómo se manejan los errores de conexión y cómo se
protege la información personal.

## Alternativas

| Estrategia | Ciudadanos | Catálogos |
|---|---|---|
| Consulta bajo demanda | Dato siempre vigente y ninguna copia de datos personales. Depende de que RENAP esté disponible en cada trámite. | Una llamada por cada validación; agota la cuota sin necesidad. |
| Migración (importación única) | Copia masiva de datos personales que nadie actualiza; una habilitación revocada no se vería. | Simple, pero un cambio en RENAP exige otra migración. |
| Sincronización periódica | Copia completa de datos personales y un proceso adicional; los datos siguen viejos entre una sincronización y otra. | Tablas y un proceso programado para datos que casi no cambian. |
| Híbrida | — | Copia en memoria con vencimiento: pocas llamadas y sin tablas. |

## Decisión

La estrategia es **híbrida**:

- **Ciudadanos: consulta bajo demanda.** Se consulta RENAP en el momento de cada trámite que lo
  exige. No hay tablas ni caché de ciudadanos.
- **Catálogos territoriales: copia en memoria con vencimiento.** Se guardan con Caffeine durante
  `RENAP_VIGENCIA_CATALOGOS` (12 horas por defecto). Cada catálogo se pide completo en una
  llamada y los códigos se buscan en esa copia.

Todo el acceso está en el módulo `renap`, que no tiene esquema. Los demás módulos usan su API
pública: `ICiudadanoLookup` y `ITerritorioLookup`.

| Consumidor | Consulta | Para qué |
|---|---|---|
| `users`: registro de cuenta | Ciudadano | El CUI existe y está habilitado |
| `adminelectoral`: empadronamiento | Ciudadano | Existencia, habilitación, 18 años al inicio de la jornada y municipio de residencia |
| `adminelectoral`: inscripción y corrección de candidaturas | Ciudadano | Las mismas validaciones, y el nombre del candidato |
| `adminelectoral`: centros de votación | Catálogos | Departamento y municipio válidos |
| `voting`: resultados en PDF | Catálogos | Nombres de departamentos y municipios |

El login no consulta RENAP: se autentica contra la cuenta local (ver «Vigencia»).

## Duplicados

- **No hay copia de ciudadanos,** así que no pueden existir dos versiones del mismo ciudadano
  ni registros que conciliar.
- **El CUI es la clave natural** en cada tabla que lo guarda. Las restricciones de PostgreSQL
  impiden duplicados aun ante solicitudes simultáneas:

  | Restricción | Garantiza |
  |---|---|
  | `uq_app_user_cui` | Una cuenta por CUI |
  | `uq_voter_registration` | Un empadronamiento por ciudadano y elección |
  | `ux_candidacy_active_citizen` | Una candidatura activa por ciudadano y elección |
  | `ux_party_active_representative` | Un partido activo por representante y elección |
  | `uq_participation` | Una participación por ciudadano y elección |

- **Se valida lo que devuelve RENAP.** El adaptador comprueba que el registro devuelto tenga el
  mismo CUI consultado y todos los campos necesarios; si no, responde `renap-respuesta-invalida`.
- **Catálogos:** solo hay una copia en memoria por catálogo, que se reemplaza completa al
  vencer.

## Vigencia

- **Ciudadanos:** cada trámite usa el dato de RENAP en el momento en que ocurre. Una
  inhabilitación o un cambio de municipio se aplica al trámite siguiente.
- **Empadronamiento:** el municipio y la habilitación verificados se guardan en
  `voter_registration` junto con `verified_at` y se conservan toda la elección, como pide el
  enunciado. Un cambio posterior en RENAP no altera la mesa asignada ni el derecho a votar en
  esa elección.
- **Login:** es local y no vuelve a consultar RENAP. La habilitación se verifica en cada trámite
  que la exige y queda fija al empadronarse. Revisarla en el login no protegería nada más:
  - bloquearía el voto de quien se empadronó habilitado;
  - impediría entrar a todos cuando RENAP falla;
  - gastaría la cuota que necesitan los trámites;
  - no aplica al personal, que no tiene CUI.
- **Nombre del candidato:** se toma de RENAP al inscribir o corregir la candidatura y se guarda
  en `candidate_name`, porque la papeleta y los resultados lo muestran y no deben depender de
  RENAP. Es la única copia de un dato de RENAP; un cambio posterior no se refleja.
- **Catálogos:** un cambio en RENAP puede tardar hasta la vigencia configurada en verse, o hasta
  que se reinicie la aplicación.
- **Token OAuth:** se guarda en memoria, se renueva un minuto antes de vencer y una sola vez
  aunque haya peticiones simultáneas. Pide solo los scopes `citizens:read` y
  `territories:read`.

## Errores de conexión

| Situación | Respuesta de la API | Código |
|---|---|---|
| RENAP responde con error o no se puede conectar | 503, con `Retry-After` si RENAP lo envía | `renap-no-disponible` |
| No responde dentro de `RENAP_TIEMPO_TOTAL` (5 s por defecto) | 504 | `renap-tiempo-agotado` |
| Respuesta incompleta o con otro CUI | 503 | `renap-respuesta-invalida` |
| El CUI no existe | 422 | `ciudadano-no-encontrado` |
| El ciudadano está inhabilitado | 422 | `ciudadano-inhabilitado` |

- El límite de tiempo cubre juntos la obtención del token y la consulta. La conexión tiene su
  propio límite, `RENAP_TIEMPO_CONEXION` (2 s).
- Un 401 de RENAP descarta el token guardado, para que la siguiente consulta pida uno nuevo.
- No hay reintentos automáticos. Un reintento repetiría la demora y superaría el límite de
  tiempo. El cliente recibe el error y puede repetir el trámite.
- **Sin operaciones incompletas:** la consulta ocurre antes de escribir y fuera de cualquier
  transacción. Un fallo no deja cuentas, empadronamientos ni candidaturas a medias y no retiene
  conexiones de la base. En el empadronamiento, la transacción empieza después de verificar en
  RENAP.
- **Catálogos:** solo se guardan respuestas completas y válidas. Después de un fallo, la
  siguiente consulta vuelve a llamar a RENAP.
- Los CUI reservados permiten demostrar estos casos; la colección de Postman los incluye como
  casos negativos.

## Datos personales

- **Mínimo necesario:** de RENAP solo se guarda el CUI de quien hace un trámite, el municipio y
  la habilitación del empadronamiento, y el nombre del candidato. Al registrar una cuenta no se
  guarda nada de RENAP.
- **El CUI no viaja en la URL:** las consultas usan `QUERY /v1/citizens` con el CUI en el
  cuerpo, así que no queda en logs de acceso ni de proxies.
- **El CUI no se escribe en logs de PostgreSQL:** `logServerErrorDetail=false` evita que el
  driver copie en los mensajes de error los valores que violan una restricción.
- **Respuestas de error genéricas:** los errores de RENAP no se reenvían al cliente; se responde
  con un mensaje propio y un código estable.
- **Visibilidad:** el nombre del candidato es público solo cuando la candidatura está aprobada.
- **Credenciales:** `CLIENT_ID` y `CLIENT_SECRET` vienen del entorno y no se versionan.

## Consecuencias

- Los datos de ciudadanos siempre están vigentes en el momento del trámite y no hay copia
  masiva que proteger ni sincronizar.
- Los trámites que consultan ciudadanos no funcionan mientras RENAP falla. Las consultas
  públicas, el login, el voto y los catálogos ya cargados siguen funcionando.
- La cuota de RENAP solo se gasta en registros, empadronamientos, candidaturas y en las cargas de
  catálogos.
- Si RENAP cambia su contrato, solo cambia el módulo `renap`.
