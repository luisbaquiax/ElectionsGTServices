package com.luisbaquiax.adminelectoralservice.modules.files.application.api;

/** Para qué se guarda un archivo; determina los tipos y el tamaño permitidos. */
public enum UsoArchivo {

    /** Logotipo o fotografía: PNG o JPEG de hasta 2 MB. */
    IMAGEN,

    /** Documentación o documento legal: PDF de hasta 5 MB, siempre privado. */
    DOCUMENTO
}
