package com.luisbaquiax.adminelectoralservice.modules.files.usecases.guardar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.UsoArchivo;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.EmptyFileException;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.FileTooLargeException;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.InvalidFileTypeException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Reconoce el tipo por los primeros bytes; la extensión y el Content-Type se pueden falsear. */
@Component
public class GuardarArchivoValidator {

    private static final int MEGABYTE = 1024 * 1024;
    private static final byte[] FIRMA_PNG =
            {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] FIRMA_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] FIRMA_PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    /** Devuelve el tipo de contenido reconocido. */
    public String validar(UsoArchivo uso, byte[] contenido) {
        if (contenido == null || contenido.length == 0)
            throw new EmptyFileException();
        return switch (uso) {
            case IMAGEN -> {
                String tipo = tipoDeImagen(contenido);
                verificarTamano(contenido, 2);
                yield tipo;
            }
            case DOCUMENTO -> {
                if (!empiezaCon(contenido, FIRMA_PDF))
                    throw new InvalidFileTypeException("El documento debe ser un PDF.");
                verificarTamano(contenido, 5);
                yield "application/pdf";
            }
        };
    }

    private static String tipoDeImagen(byte[] contenido) {
        if (empiezaCon(contenido, FIRMA_PNG))
            return "image/png";
        if (empiezaCon(contenido, FIRMA_JPEG))
            return "image/jpeg";
        throw new InvalidFileTypeException("La imagen debe ser PNG o JPEG.");
    }

    private static void verificarTamano(byte[] contenido, int megabytes) {
        if (contenido.length > megabytes * MEGABYTE)
            throw new FileTooLargeException(megabytes);
    }

    private static boolean empiezaCon(byte[] contenido, byte[] firma) {
        return contenido.length >= firma.length
                && Arrays.equals(contenido, 0, firma.length, firma, 0, firma.length);
    }
}
