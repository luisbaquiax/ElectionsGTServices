# ADR 0002: Idempotencia de escrituras

## Estado

Aceptado.

## Decisión

Las operaciones de escritura que se incorporen usarán una clave de
idempotencia persistida en `shared.idempotency_key`. La respuesta asociada a
una misma clave se reutiliza para evitar duplicados ante reintentos.

El autorregistro tampoco usa clave: la unicidad del CUI en PostgreSQL impide la
cuenta duplicada y un reintento responde HTTP 409.

El registro del voto queda explícitamente excluido: un reintento ambiguo se
resuelve con HTTP 409 para preservar la integridad y trazabilidad electoral.

La creación de elecciones, centros y mesas tampoco usa clave: sus códigos únicos impiden el
duplicado y un reintento responde HTTP 409.
