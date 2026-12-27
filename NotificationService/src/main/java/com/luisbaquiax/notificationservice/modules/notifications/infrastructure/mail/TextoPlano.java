package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.mail;

import org.springframework.web.util.HtmlUtils;

import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Texto alternativo para los clientes que no muestran HTML. Supone plantillas simples. */
final class TextoPlano {

    private static final Pattern CABECERA = Pattern.compile("(?is)<head.*?</head>");
    private static final Pattern SALTO = Pattern.compile("(?i)<br\\s*/?>|</(p|tr|table)>");
    private static final Pattern ETIQUETA = Pattern.compile("<[^>]+>");
    private static final Pattern ESPACIOS = Pattern.compile("\\s+");

    private TextoPlano() {
    }

    static String desde(String html) {
        String texto = CABECERA.matcher(html).replaceAll("");
        texto = ESPACIOS.matcher(texto).replaceAll(" ");
        texto = SALTO.matcher(texto).replaceAll("\n");
        texto = ETIQUETA.matcher(texto).replaceAll("");
        return HtmlUtils.htmlUnescape(texto).lines()
                .map(linea -> ESPACIOS.matcher(linea).replaceAll(" ").strip())
                .filter(linea -> !linea.isEmpty())
                .collect(Collectors.joining("\n"));
    }
}
