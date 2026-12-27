package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.NoCapacityException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.ResidenceWithoutCentersException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Criterio: la mesa con más lugares libres del municipio y, en empate, la de menor id. */
@Component
@RequiredArgsConstructor
class AsignadorMesa {

    private final ICentroRepository centros;
    private final IMesaRepository mesas;

    /** Ocupa un lugar y devuelve su mesa. Requiere una transacción abierta. */
    Mesa asignar(long eleccionId, String municipio) {
        if (!centros.municipiosConCentros(eleccionId).contains(municipio))
            throw new ResidenceWithoutCentersException();
        Optional<Long> elegida = mesas.buscarConMasLugares(eleccionId, municipio);
        while (elegida.isPresent()) {
            Mesa mesa = mesas.bloquear(elegida.get()).orElseThrow(NoCapacityException::new);
            if (mesa.tieneLugar())
                return mesas.guardar(mesa.reservarLugar());
            // Otra petición tomó el último lugar mientras se esperaba el bloqueo.
            elegida = mesas.buscarConMasLugares(eleccionId, municipio);
        }
        throw new NoCapacityException();
    }
}
