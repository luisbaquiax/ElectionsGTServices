#!/usr/bin/env bash
# Se ejecuta UNA sola vez, cuando el volumen de datos de PostgreSQL está vacío.
# Crea un usuario (svc_<servicio>) y una base (bd_<servicio>) por microservicio.
# Las tablas las crea Flyway en cada servicio; el diseño está en docs/sql.
set -euo pipefail

SERVICIOS=(users adminelectoral padron voting notifications)

psql_admin() {
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -c "$1"
}

for s in "${SERVICIOS[@]}"; do
  echo ">> Creando usuario svc_${s} y base bd_${s}"
  psql_admin "CREATE ROLE svc_${s} LOGIN PASSWORD '${SVC_DB_PASSWORD}'"
  psql_admin "CREATE DATABASE bd_${s} OWNER svc_${s}"
  # Ningún otro servicio puede conectarse a esta base
  psql_admin "REVOKE ALL ON DATABASE bd_${s} FROM PUBLIC"
done

echo ">> Listo: ${#SERVICIOS[@]} bases creadas"
