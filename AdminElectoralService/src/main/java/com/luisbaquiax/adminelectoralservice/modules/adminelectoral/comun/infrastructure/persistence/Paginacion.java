package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

public final class Paginacion {

    private Paginacion() {
    }

    public static PageRequest pedir(SolicitudPagina solicitud, Sort orden) {
        return PageRequest.of(solicitud.pagina(), solicitud.tamano(), orden);
    }

    public static <T> Pagina<T> convertir(Page<T> pagina) {
        return new Pagina<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements());
    }
}
