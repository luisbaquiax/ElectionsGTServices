# ADR 0011: Vertical Slice Architecture dentro de cada módulo

## Estado

Aceptado. Reemplaza la organización interna descrita en el ADR 0001; los límites entre módulos
no cambian.

## Contexto

Cada módulo estaba dividido en `domain`, `application` e `infrastructure`.
- Los casos de uso estaban en `application/usecase/<operación>` y los endpoints en
  `infrastructure/http`, así que una sola operación quedaba repartida en dos árboles.
- Algunas operaciones compartían Commands y DTOs: inscribir y corregir un partido usaban el
  mismo `DatosPartidoCommand`.
- Los errores se creaban con excepciones genéricas y códigos sueltos: `NoEncontrado`,
  `ErroresVotacion`, `new ConflictException("...")`.

En la revisión del proyecto se pidió una Vertical Slice Architecture estricta, igual en todos los
módulos. Al abrir la carpeta de un caso de uso debe verse todo lo relacionado con él.

## Alternativas

| Alternativa | A favor | En contra |
|---|---|---|
| Mantener capas con casos de uso por carpeta | Sin cambios | La operación queda repartida; los DTOs compartidos acoplan operaciones distintas |
| Slice plano, todas las clases juntas (VSA original) | Lo más cercano a la propuesta de Jimmy Bogard | Mezcla el endpoint con la lógica de aplicación |
| Slice con `core` y `http` (ejemplo del curso) | Separa HTTP de la lógica | `core` se confunde con el dominio |
| **Slice con `application` y `http`** | Separa HTTP de la lógica y conserva el vocabulario hexagonal del proyecto | Dos carpetas por slice |

No hay un estándar para nombrar las carpetas internas de un slice. Se eligió el nombre que ya
usaban el resto del proyecto y sus ADR.

## Decisión

```text
<módulo>/
├── domain/
│   ├── models/          entidades, objetos de valor y enums internos
│   ├── services/        políticas del dominio que no son una entidad (FlujoRevision)
│   └── exceptions/      una excepción por error
├── application/
│   ├── api/             contrato público del módulo
│   ├── XApi             implementación de ese contrato (EleccionApi, ArchivoApi)
│   ├── port/out/        puertos de salida
│   └── readmodel/       vistas compartidas por varios slices o por un puerto
├── usecases/
│   ├── validators/      reglas que usan varios slices
│   ├── helpers/         apoyo técnico que usan varios slices
│   └── <operación>/
│       ├── application/ XCommand o XQuery, XValidator, XUseCase, XTransaccion, XResult
│       └── http/        XEndpoint, XRequest, XResponse, XHttpMapper
└── infrastructure/      persistencia, RENAP, MinIO, correo, PDF y listeners
```

- **Un slice por operación.** Cada uno tiene su propio Request, Command, Result y Response,
  aunque tenga los mismos atributos que otra operación.
- **Sin subcarpetas dentro del slice.** Lo que usa un solo slice va dentro de él. Lo que
  comparten varios sube a `validators/` o `helpers/`, a nivel de entidad o de módulo. Esas clases
  no son casos de uso.
- **Validación orquestada.** El `XValidator` de cada slice llama a las reglas en orden; por
  ejemplo, `InscribirPartidoValidator` aplica el plazo, el nombre único y el representante único.
- **Conversiones en un mapper por slice.** `XHttpMapper` convierte Request en Command y Result en
  Response. Request y Response solo tienen campos y Bean Validation.
- **Excepciones de dominio.** Cada error es una clase en `domain/exceptions`, por ejemplo
  `PartyNameTakenException` o `AlreadyVotedException`.
  - Hereda de la base de `shared` que corresponde: `NotFoundException`, `ConflictException`,
    `BusinessRuleException` y las demás.
  - Fija su código en `CODE`. Quien la lanza solo escribe `throw new XException()`.
  - El `GlobalExceptionHandler` no cambia, porque traduce por la base.
- **Transacción visible.**
  - Cada caso de uso que escribe lleva `@Transactional`, y las consultas
    `@Transactional(readOnly = true)`.
  - Si el caso llama a RENAP o MinIO antes de escribir, el UseCase va sin anotación, con un
    comentario que lo explica (ADR 0004). La escritura va en `XTransaccion`, otro bean con
    `@Transactional`. Tiene que ser otro bean porque la anotación funciona por proxy y una
    llamada interna con `this` la ignoraría.
- `adminelectoral` aplica la misma forma dentro de cada subdominio (`eleccion`,
  `centrosvotacion`, `padron`, `inscripcion`) y agrupa los slices por entidad:
  `inscripcion/usecases/partido/inscribir`.

## Consecuencias

- Cada operación se lee completa en su carpeta: entrada, reglas, transacción y salida.
- Cambiar una operación no afecta a otra que tenga atributos parecidos.
- Hay más clases y se repiten campos entre Requests, Commands y Results de operaciones
  similares. Se acepta a cambio del desacoplamiento.
- La reestructuración no cambió el comportamiento. Antes y después se comprobó que no cambiaron
  las 42 rutas, las reglas de autorización, los 84 códigos de error ni los mensajes. También pasó
  `./mvnw verify` con todas las pruebas.
- Las pruebas unitarias viven en el slice que prueban. La cobertura de JaCoCo para unitarias se
  mide sobre `**/usecases/**/application/**`.
- Excepciones a la forma general:
  - `exportarresultados` no tiene endpoint propio. Comparte la ruta de `consultarresultados` y la
    cabecera `Accept` decide entre JSON y PDF.
  - `escrutar` no tiene HTTP: lo dispara el evento `EleccionCerrada`.
