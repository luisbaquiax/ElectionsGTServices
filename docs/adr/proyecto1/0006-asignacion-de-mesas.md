# ADR 0006: Asignación de mesas al empadronar

## Estado

Aceptado.

## Contexto

Cada ciudadano recibe una mesa con lugares disponibles de su municipio de residencia. El criterio
queda a elección del estudiante. Nunca debe excederse la capacidad de una mesa, aunque lleguen
solicitudes simultáneas, y el lugar ocupado y el registro en el padrón se confirman juntos.

## Alternativas

| Criterio | A favor | En contra |
|---|---|---|
| Más lugares libres | Reparte a los votantes entre mesas | Las solicitudes simultáneas eligen la misma mesa y se esperan entre sí |
| Primera mesa con lugar | Simple | Llena unas mesas y deja otras vacías |
| Al azar | Menos espera entre solicitudes | No es predecible ni fácil de explicar o probar |

## Decisión

Asignar la mesa con más lugares libres del municipio y, en empate, la de menor id. El lugar se ocupa
con una sola sentencia, que solo actualiza la mesa si `occupied < capacity`. Si no actualiza nada,
otra solicitud tomó el último lugar y se vuelve a elegir mesa.

## Consecuencias

- **Capacidad:** la protegen esa sentencia y la restricción `ck_polling_table_occupied`.
- **Duplicados:** `uq_voter_registration` admite un registro por ciudadano y elección. Un duplicado
  revierte la transacción, incluido el lugar ocupado.
- **Último lugar:** si lo tomó otra solicitud del mismo ciudadano, la respuesta es `ya-empadronado`,
  no `sin-cupo`.
- **Estado:** la elección se bloquea en modo compartido. Los empadronamientos no se bloquean entre
  sí por ella, pero no puede cambiar de estado a la mitad de uno.
- **RENAP:** se consulta antes de la transacción para no retener una conexión a la base.
- **Espera:** las solicitudes del mismo municipio se esperan al actualizar la misma mesa. La
  transacción es corta y no hace llamadas externas.
