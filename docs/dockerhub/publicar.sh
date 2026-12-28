#!/usr/bin/env bash
# Crea la imagen de cada servicio y la sube a Docker Hub.
#
#   ./publicar.sh                  crea y sube la versión 1.0.0
#   ./publicar.sh 1.0.1            crea y sube otra versión
#   ./publicar.sh 1.0.0 --sin-subir   solo las crea, para probarlas antes
#
# Antes de subir: docker login
set -euo pipefail

USUARIO="${DOCKERHUB_USUARIO:-luisbaquiax}"
VERSION="${1:-1.0.0}"
OPCION="${2:-}"

# carpeta del servicio : nombre de la imagen
SERVICIOS=(
    "EurekaService:electionsgt-eureka-service"
    "Gateway:electionsgt-gateway"
    "Users:electionsgt-users-service"
    "AdminElectoralService:electionsgt-admin-electoral-service"
    "PadronService:electionsgt-padron-service"
    "VotingService:electionsgt-voting-service"
    "NotificationService:electionsgt-notification-service"
)

if [[ ! "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Versión inválida: $VERSION. Use tres números, por ejemplo 1.0.0" >&2
    exit 1
fi
if [[ -n "$OPCION" && "$OPCION" != "--sin-subir" ]]; then
    echo "Opción desconocida: $OPCION. La única es --sin-subir" >&2
    exit 1
fi

cd "$(dirname "${BASH_SOURCE[0]}")/../.."

if [[ -n "$(git status --porcelain -- '*/src' '*/pom.xml' '*/Dockerfile')" ]]; then
    echo "Aviso: hay código sin confirmar en Git; las imágenes lo van a incluir."
fi

# Primero se crean todas: si una no compila, no se sube ninguna.
for servicio in "${SERVICIOS[@]}"; do
    carpeta="${servicio%%:*}"
    imagen="$USUARIO/${servicio##*:}"
    echo "==> Creando $imagen:$VERSION"
    docker build --quiet --tag "$imagen:$VERSION" --tag "$imagen:latest" "$carpeta"
done

if [[ "$OPCION" == "--sin-subir" ]]; then
    echo "Listo: 7 imágenes creadas. No se subió ninguna."
    exit 0
fi

for servicio in "${SERVICIOS[@]}"; do
    imagen="$USUARIO/${servicio##*:}"
    echo "==> Subiendo $imagen:$VERSION"
    docker push --quiet "$imagen:$VERSION"
    docker push --quiet "$imagen:latest"
done

echo "Listo: 7 imágenes en https://hub.docker.com/u/$USUARIO"
