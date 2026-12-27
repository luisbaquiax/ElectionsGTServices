package com.luisbaquiax.adminelectoralservice.modules.files.application.api;

/**
 * Archivos guardados en el almacenamiento externo.
 *
 * <p>Este módulo no conoce permisos sobre partidos ni candidaturas: quien llama a
 * {@link #abrir} autoriza antes. Salvo {@link #publicar}, las operaciones llaman al
 * almacenamiento y fallan si hay una transacción abierta.
 */
public interface IArchivoStorage {

    /** Valida y sube el archivo como privado. Devuelve su id. */
    long guardar(NuevoArchivo archivo);

    /** Devuelve el archivo aunque sea privado. */
    ArchivoContenido abrir(long id);

    /** Hace pública una imagen. Participa en la transacción de quien llama. */
    void publicar(long id);

    /**
     * Compensa una operación fallida. No falla si el archivo no existe ni si el
     * almacenamiento no responde, para no ocultar el error original.
     */
    void eliminar(long id);
}
