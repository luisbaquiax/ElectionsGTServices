# Imágenes en Docker Hub

Una imagen por servicio, en [hub.docker.com/u/luisbaquiax](https://hub.docker.com/u/luisbaquiax), con su versión y
`latest`. Son para `linux/amd64`.

| Servicio | Imagen |
|---|---|
| `EurekaService` | `luisbaquiax/electionsgt-eureka-service` |
| `Gateway` | `luisbaquiax/electionsgt-gateway` |
| `Users` | `luisbaquiax/electionsgt-users-service` |
| `AdminElectoralService` | `luisbaquiax/electionsgt-admin-electoral-service` |
| `PadronService` | `luisbaquiax/electionsgt-padron-service` |
| `VotingService` | `luisbaquiax/electionsgt-voting-service` |
| `NotificationService` | `luisbaquiax/electionsgt-notification-service` |

Las imágenes no contienen secretos: se leen de `infra/.env` al arrancar.

## Publicar

```bash
docker login
./docs/dockerhub/publicar.sh 1.0.0
```

Con `--sin-subir` al final solo las crea. Si cambia el código después de publicar, usar otra versión.

## Arrancar desde Docker Hub

En `infra/.env`, `IMAGE_PREFIX=luisbaquiax` e `IMAGE_TAG` con la versión publicada. Desde `infra`:

```bash
docker compose pull
docker compose up -d --no-build
docker compose ps
```

`--no-build` asegura que se usen las imágenes descargadas y no se compile nada. Con la demostración, agregar
`-f docker-compose.yml -f docker-compose.demo.yml` a los dos comandos.
