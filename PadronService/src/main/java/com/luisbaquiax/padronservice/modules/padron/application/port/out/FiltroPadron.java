package com.luisbaquiax.padronservice.modules.padron.application.port.out;

/** Los códigos nulos no filtran. */
public record FiltroPadron(String departamento, String municipio, String centro, String mesa) {
}
