package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.http;

record ModificarCentroResponse(
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        long mesas,
        long capacidad,
        long ocupados) {
}
