package com.luisbaquiax.adminelectoralservice.modules.files.application.port.out;

/** Contenido de los archivos en el servicio externo. */
public interface IObjetoStorage {

    /** Sube el contenido y devuelve el bucket donde quedó. */
    String subir(String clave, String tipoContenido, byte[] contenido);

    byte[] leer(String bucket, String clave);

    void eliminar(String bucket, String clave);
}
