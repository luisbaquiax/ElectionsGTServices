# ADR 0005: Almacenamiento de archivos compatible con S3

## Estado

Aceptado.

## Contexto

Logotipos, fotografías y documentos deben guardarse en un servicio externo al backend. La base
conserva solo referencias y metadatos, y los documentos privados no pueden quedar públicos. La
demostración debe poder ejecutarse con Docker Compose.

## Alternativas

| Alternativa | A favor | En contra |
|---|---|---|
| `pgsty/minio`, fork comunitario de MinIO | Contenedor local, API S3, incluye el cliente `mc` y funciona con el SDK `io.minio` | Depende de una comunidad más pequeña; la versión debe fijarse |
| RustFS | Contenedor local y API S3 | Exigía adaptar Compose y la carga de los archivos de demostración |
| Servicio en la nube | Sin operación propia y con alta disponibilidad | Requiere cuenta e internet durante la demostración |

La imagen oficial de MinIO se descartó porque ya no se descarga de Docker Hub.

## Decisión

Usar `pgsty/minio:RELEASE.2026-08-04T00-00-00Z` mediante el SDK `io.minio`. Solo el adaptador
`MinioObjetoStorage` conoce el SDK; los demás módulos usan `IArchivoStorage`.

## Consecuencias

- **Cambio de proveedor:** otro servicio compatible con S3 requiere cambiar la configuración y,
  si no usa la región `us-east-1`, también `ConfiguracionArchivos`.
- **Privacidad:** el bucket es privado y no se exponen sus URL. La aplicación entrega el
  contenido, así que cada descarga pasa por ella. La clave es un UUID, sin CUI ni nombre.
- **Acceso:** todo archivo nace privado y solo una imagen puede hacerse pública. Uno privado
  responde el mismo 404 que uno inexistente.
- **Consistencia:** no hay transacción común entre la base y el almacenamiento. Se sube primero
  el objeto y, si fallan los metadatos, se elimina. Si también falla esa eliminación, o la subida
  agota el tiempo después de completarse, puede quedar un objeto huérfano, privado y sin
  referencia. No hay limpieza automática.
- **Fallos:** indisponibilidad o credenciales inválidas responden 503; el tiempo agotado, 504.
  `MINIO_TIEMPO_TOTAL` limita cada llamada. La aplicación arranca aunque el servicio esté caído.
- **Memoria:** el contenido se maneja completo en memoria, con un máximo de 5 MB por archivo.
- **Credenciales:** la aplicación usa las del administrador de MinIO. Es suficiente para el
  proyecto; en producción convendría una cuenta limitada al bucket.
