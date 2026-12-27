package com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.storage;

import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.config.PropiedadesArchivos;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.StorageTimeoutException;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.StorageUnavailableException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.security.GeneralSecurityException;

/** Guarda los objetos en un servicio compatible con S3 y traduce sus fallos. */
@Component
@RequiredArgsConstructor
public class MinioObjetoStorage implements IObjetoStorage {

    private final MinioClient cliente;
    private final PropiedadesArchivos propiedades;

    /** Crea el bucket, privado por defecto, si es la primera subida. */
    @Override
    public String subir(String clave, String tipoContenido, byte[] contenido) {
        String bucket = propiedades.bucket();
        return ejecutar(() -> {
            try {
                enviar(bucket, clave, tipoContenido, contenido);
            } catch (ErrorResponseException ex) {
                if (!tieneCodigo(ex, "NoSuchBucket"))
                    throw ex;
                crearBucket(bucket);
                enviar(bucket, clave, tipoContenido, contenido);
            }
            return bucket;
        });
    }

    @Override
    public byte[] leer(String bucket, String clave) {
        return ejecutar(() -> {
            GetObjectArgs solicitud = GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(clave)
                    .build();
            try (GetObjectResponse respuesta = cliente.getObject(solicitud)) {
                return respuesta.readAllBytes();
            }
        });
    }

    @Override
    public void eliminar(String bucket, String clave) {
        ejecutar(() -> {
            cliente.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(clave)
                    .build());
            return null;
        });
    }

    private void enviar(
            String bucket,
            String clave,
            String tipoContenido,
            byte[] contenido) throws MinioException, IOException, GeneralSecurityException {

        cliente.putObject(PutObjectArgs.builder()
                .bucket(bucket)
                .object(clave)
                .contentType(tipoContenido)
                .stream(new ByteArrayInputStream(contenido), contenido.length, -1)
                .build());
    }

    private void crearBucket(String bucket)
            throws MinioException, IOException, GeneralSecurityException {

        try {
            cliente.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        } catch (ErrorResponseException ex) {
            // Otra subida simultánea lo creó antes.
            if (!tieneCodigo(ex, "BucketAlreadyOwnedByYou"))
                throw ex;
        }
    }

    private static boolean tieneCodigo(ErrorResponseException ex, String codigo) {
        return codigo.equals(ex.errorResponse().code());
    }

    private static <T> T ejecutar(Operacion<T> operacion) {
        try {
            return operacion.ejecutar();
        } catch (MinioException | IOException | GeneralSecurityException ex) {
            throw traducir(ex);
        }
    }

    private static ExternalServiceException traducir(Exception ex) {
        for (Throwable causa = ex; causa != null; causa = causa.getCause()) {
            if (causa instanceof InterruptedIOException)
                return new StorageTimeoutException(ex);
        }
        return new StorageUnavailableException(ex);
    }

    @FunctionalInterface
    private interface Operacion<T> {

        T ejecutar() throws MinioException, IOException, GeneralSecurityException;
    }
}
