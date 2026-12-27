# ADR 0010: SQL directo en la persistencia de `voting`

## Estado

Aceptado.

## Contexto

Los módulos `users`, `adminelectoral`, `files` y `notifications` guardan sus datos con entidades JPA y
repositorios de Spring Data. `voting` tiene otras necesidades: detectar un voto repetido sin exponer el
CUI, guardar registros que no se modifican y consolidar votos con agregaciones.

## Alternativas

| Alternativa | A favor | En contra |
|---|---|---|
| Entidades JPA y Spring Data | Misma forma que los demás módulos; menos SQL para operaciones simples | Un duplicado llega como error de la base y PostgreSQL puede escribir el CUI en su log; los conteos necesitan consultas propias de todos modos |
| JPA con consultas nativas | Permite `on conflict` | Mantiene entidades que casi no se usarían |
| `JdbcClient` y `JdbcTemplate` | Control exacto del SQL; sin entidades intermedias; inserción por lotes | SQL y conversiones escritos a mano; dos estilos de persistencia en el proyecto |

## Decisión

Los adaptadores de `voting` usan `JdbcClient`, y `JdbcTemplate` para insertar los conteos por lotes. No
hay entidades ni repositorios JPA en el módulo. Los demás módulos conservan JPA.

## Consecuencias

- **Voto repetido:** `on conflict ... do nothing` informa que no se insertó la participación sin
  producir un error. Ver también el ADR 0008.
- **Inmutabilidad:** la participación y las papeletas solo se insertan; los triggers de la base rechazan
  cualquier cambio. Solo se actualiza el estado de publicación de los resultados.
- **Escrutinio:** los votos se cuentan en PostgreSQL con `group by`, sin cargar las papeletas en memoria.
- **Errores en el SQL:** no se detectan al compilar ni al arrancar, solo al ejecutar la consulta. Las
  pruebas de integración contra PostgreSQL son las que los encuentran.
- **Estructura:** `voting/infrastructure/persistence` solo tiene `adapters`, sin `entities` ni
  `repositories`.
- **Aislamiento:** la persistencia sigue detrás de los puertos de `application/port/out`; cambiar a JPA
  no afectaría a los casos de uso.
