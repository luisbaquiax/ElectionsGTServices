# ElectionsGTServices

Sistema electoral en microservicios: inscripción de partidos y candidaturas, empadronamiento, votación y resultados.
Java 25, Spring Boot, Spring Cloud, PostgreSQL, RabbitMQ y MinIO.

## Arranque rápido

Requiere Docker. La demostración trae datos ficticios y cuentas de prueba:

```bash
cd infra
cp -n .env.example .env      # y completar los secretos vacíos
docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d --build
```

Cuando `docker ps` muestre los contenedores como `healthy`, el sistema responde en `http://localhost:8080`. El sistema
normal, las variables de `.env` y el orden de las peticiones están en [infra/README.md](infra/README.md).

## Documentación

| Documento | Contenido |
|---|---|
| [Manual técnico](docs/manual_tecnico/README.md) | Arquitectura, SAGA, datos, seguridad y pruebas |
| [Decisiones de arquitectura](docs/adr/README.md) | ADR del proyecto |
| [Catálogo de eventos](docs/events/eventos.md) | Eventos, campos y ejemplos |
| [OpenAPI](docs/openapi) | Contrato de cada servicio |
| [Peticiones `.http`](docs/http) | Recorridos de demostración y completo |
| [Docker Hub](docs/dockerhub/README.md) | Imágenes publicadas y cómo arrancar desde ellas |
