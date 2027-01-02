package com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.http;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application.ConsultarResultadosQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarresultados.application.ConsultarResultadosUseCase;
import com.luisbaquiax.votingservice.modules.voting.usecases.exportarresultados.application.ExportarResultadosResult;
import com.luisbaquiax.votingservice.modules.voting.usecases.exportarresultados.application.ExportarResultadosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.accept.HeaderContentNegotiationStrategy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.NativeWebRequest;

import java.util.List;

/** Atiende la consulta en JSON y la exportación en PDF, que comparten ruta. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Resultados")
class ConsultarResultadosEndpoint {

    private final HeaderContentNegotiationStrategy cabeceraAccept =
            new HeaderContentNegotiationStrategy();
    private final ConsultarResultadosUseCase consultarResultados;
    private final ExportarResultadosUseCase exportarResultados;

    /**
     * Un solo método para ambos formatos: con dos, Spring no sabría cuál elegir cuando el
     * cliente acepta cualquiera. Otro tipo responde 406 por {@code produces}.
     */
    @GetMapping(
            value = "/api/v1/elecciones/{codigo}/resultados",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_PDF_VALUE})
    @Operation(summary = "Resultados publicados en JSON, o en PDF si son definitivos")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", content = {
            @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ConsultarResultadosResponse.class)),
            @Content(
                    mediaType = MediaType.APPLICATION_PDF_VALUE,
                    schema = @Schema(type = "string", format = "binary"))})
    ResponseEntity<?> consultar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject ConsultarResultadosRequest request,
            @Valid @ParameterObject SolicitudPagina solicitud,
            NativeWebRequest peticion) throws HttpMediaTypeNotAcceptableException {

        if (prefierePdf(cabeceraAccept.resolveMediaTypes(peticion))) {
            ExportarResultadosResult pdf = exportarResultados.ejecutar(
                    ConsultarResultadosHttpMapper.aExportarQuery(codigo, request));
            return pdf(codigo, pdf.contenido());
        }
        ConsultarResultadosQuery query = ConsultarResultadosHttpMapper.aQuery(
                codigo,
                request,
                solicitud);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(ConsultarResultadosHttpMapper.aResponse(consultarResultados.ejecutar(query)));
    }

    /** Los tipos llegan en orden de preferencia; si admite ambos a la vez, se entrega JSON. */
    private static boolean prefierePdf(List<MediaType> aceptados) {
        for (MediaType aceptado : aceptados) {
            if (aceptado.isCompatibleWith(MediaType.APPLICATION_JSON))
                return false;
            if (aceptado.isCompatibleWith(MediaType.APPLICATION_PDF))
                return true;
        }
        return false;
    }

    private static ResponseEntity<byte[]> pdf(String codigo, byte[] contenido) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("resultados-" + codigo + ".pdf")
                        .build()
                        .toString())
                .body(contenido);
    }
}
