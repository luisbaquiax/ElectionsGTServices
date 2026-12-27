#!/bin/sh
# Sube a MinIO los archivos ficticios con las claves que usa db/demo de AdminElectoralService.
set -eu

BUCKET=elections-gt
mc alias set egt http://minio:9000 "$MINIO_ROOT_USER" "$MINIO_ROOT_PASSWORD" >/dev/null
mc mb --ignore-existing "egt/$BUCKET"

subir() {
    mc cp --quiet --attr "Content-Type=$3" "/init/archivos/$1" "egt/$BUCKET/demo/$2" >/dev/null
}

i=1
while [ "$i" -le 6 ]; do
    subir logo.png "partido-$i-logo.png" image/png
    subir documento.pdf "partido-$i-documento.pdf" application/pdf
    i=$((i + 1))
done

i=1
while [ "$i" -le 78 ]; do
    subir foto.png "candidatura-$i-foto.png" image/png
    subir documento.pdf "candidatura-$i-documento.pdf" application/pdf
    i=$((i + 1))
done
echo "Archivos de demostración cargados en $BUCKET."
