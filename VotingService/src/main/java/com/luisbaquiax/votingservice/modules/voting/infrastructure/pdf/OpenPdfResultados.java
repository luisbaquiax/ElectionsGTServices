package com.luisbaquiax.votingservice.modules.voting.infrastructure.pdf;

import com.luisbaquiax.votingservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadosPdf;
import com.luisbaquiax.votingservice.modules.voting.application.readmodel.ResultadosPublicados;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito.VotosCandidatura;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ResultadoAmbito;
import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
class OpenPdfResultados implements IResultadosPdf {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final float[] ANCHOS = {5, 4, 2, 2};
    private static final int MARGEN = 40;

    @Override
    public byte[] generar(ResultadosPublicados resultados, Map<String, String> territorios) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try (Document documento = new Document(
                PageSize.LETTER, MARGEN, MARGEN, MARGEN, MARGEN)) {
            PdfWriter.getInstance(documento, salida);
            documento.open();
            documento.add(new Paragraph("Resultados definitivos", fuente(16, true)));
            documento.add(new Paragraph(
                    resultados.eleccion().nombre() + " (" + resultados.eleccion().codigo() + ")",
                    fuente(11, false)));
            documento.add(new Paragraph(
                    "Publicados el " + fecha(resultados.publicacion().definitivaEn())
                            + ", hora de Guatemala",
                    fuente(9, false)));
            for (ResultadoAmbito ambito : resultados.ambitos()) {
                documento.add(tabla(ambito, territorios));
            }
        }
        return salida.toByteArray();
    }

    private static PdfPTable tabla(ResultadoAmbito ambito, Map<String, String> territorios) {
        PdfPTable tabla = new PdfPTable(ANCHOS);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(14);
        // El título y los encabezados se repiten si la tabla pasa a otra página.
        tabla.setHeaderRows(2);
        PdfPCell titulo = new PdfPCell(new Phrase(titulo(ambito, territorios), fuente(10, true)));
        titulo.setColspan(ANCHOS.length);
        tabla.addCell(titulo);
        fila(tabla, true, "Candidatura", "Partido", "Votos", "Porcentaje");

        for (VotosCandidatura opcion : ambito.candidaturas())
            fila(tabla, false,
                    opcion.candidatura().nombre(),
                    opcion.candidatura().partido() + " (" + opcion.candidatura().siglas() + ")",
                    String.valueOf(opcion.votos()),
                    ambito.porcentaje(opcion.votos()) + " %");
        fila(tabla, false,
                "Votos en blanco",
                "",
                String.valueOf(ambito.enBlanco()),
                ambito.porcentaje(ambito.enBlanco()) + " %");
        fila(tabla, true,
                "Total de papeletas",
                "",
                String.valueOf(ambito.papeletas()),
                ambito.porcentaje(ambito.papeletas()) + " %");
        return tabla;
    }

    private static void fila(PdfPTable tabla, boolean negrita, String... celdas) {
        for (String celda : celdas)
            tabla.addCell(new Phrase(celda, fuente(9, negrita)));
    }

    private static String titulo(ResultadoAmbito ambito, Map<String, String> territorios) {
        String cargo = switch (ambito.cargo()) {
            case PRESIDENCIA -> "Presidencia";
            case ALCALDIA -> "Alcaldía";
        };
        return cargo + " - " + switch (ambito.nivel()) {
            case NACIONAL -> "Nacional";
            case DEPARTAMENTAL -> "Departamento: " + nombre(ambito.departamento(), territorios);
            case MUNICIPAL -> "Municipio: " + nombre(ambito.municipio(), territorios)
                    + ", " + nombre(ambito.departamento(), territorios);
        };
    }

    private static String nombre(String codigo, Map<String, String> territorios) {
        return territorios.getOrDefault(codigo, codigo);
    }

    private static String fecha(Instant instante) {
        return HoraGuatemala.desde(instante).format(FECHA);
    }

    private static Font fuente(float tamano, boolean negrita) {
        return FontFactory.getFont(
                negrita ? FontFactory.HELVETICA_BOLD : FontFactory.HELVETICA,
                tamano);
    }
}
