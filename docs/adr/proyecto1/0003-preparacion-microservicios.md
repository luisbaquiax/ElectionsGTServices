# ADR 0003: Preparación para una futura separación en microservicios

## Estado

Aceptado.

## Decisión

Los módulos son dueños de sus esquemas y se comunican mediante APIs y eventos
públicos. No se permiten asociaciones JPA ni claves foráneas entre módulos.

## Consecuencias

Un módulo puede extraerse posteriormente con menor acoplamiento. La decisión
actual no obliga a distribuir el sistema antes de que exista una necesidad
operativa real.
