package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions.DepartmentNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions.InvalidTerritoryCodeException;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Catálogos territoriales de RENAP. Cada catálogo se pide completo y se conserva en
 * memoria, así que un código inexistente no consume la cuota de RENAP.
 */
public class RenapTerritorioAdapter implements ITerritorioLookup {

    private static final String DEPARTAMENTOS = "/v1/departments";
    private static final String MUNICIPIOS = "/v1/municipalities";

    private final RenapCliente renap;
    private final Cache<String, List<DepartamentoResumen>> departamentos;
    private final Cache<String, List<MunicipioResumen>> municipios;

    public RenapTerritorioAdapter(RenapCliente renap, Duration vigencia) {
        this.renap = renap;
        this.departamentos = Caffeine.newBuilder().expireAfterWrite(vigencia).build();
        this.municipios = Caffeine.newBuilder().expireAfterWrite(vigencia).build();
    }

    @Override
    public List<DepartamentoResumen> listarDepartamentos() {
        return obtener(
                departamentos,
                DEPARTAMENTOS,
                Department[].class,
                Department::completo,
                origen -> new DepartamentoResumen(origen.code(), origen.name()));
    }

    @Override
    public List<MunicipioResumen> listarMunicipios(String codigoDepartamento) {
        validar(codigoDepartamento, 2, "El código de departamento debe tener 2 dígitos.");

        List<MunicipioResumen> encontrados = catalogoDeMunicipios().stream()
                .filter(municipio -> municipio.codigoDepartamento().equals(codigoDepartamento))
                .toList();
        // Todo departamento tiene municipios: si no hay ninguno, el código no existe.
        if (encontrados.isEmpty())
            throw new DepartmentNotFoundException();
        return encontrados;
    }

    @Override
    public Optional<MunicipioResumen> buscarMunicipio(String codigoMunicipio) {
        validar(codigoMunicipio, 4, "El código de municipio debe tener 4 dígitos.");

        return catalogoDeMunicipios().stream()
                .filter(municipio -> municipio.codigo().equals(codigoMunicipio))
                .findFirst();
    }

    private List<MunicipioResumen> catalogoDeMunicipios() {
        return obtener(
                municipios,
                MUNICIPIOS,
                Municipality[].class,
                Municipality::completo,
                origen -> new MunicipioResumen(
                        origen.code(),
                        origen.name(),
                        origen.departmentCode()));
    }

    /**
     * No usa {@code Cache.get(clave, carga)}: si RENAP falla, las peticiones simultáneas
     * reintentarían una tras otra y superarían el límite de tiempo.
     */
    private <O, R> List<R> obtener(
            Cache<String, List<R>> cache,
            String ruta,
            Class<O[]> tipo,
            Predicate<O> completo,
            Function<O, R> convertir) {

        List<R> guardado = cache.getIfPresent(ruta);
        if (guardado != null)
            return guardado;

        O[] respuesta = renap.consultar(cliente -> cliente.get().uri(ruta), tipo);
        if (respuesta == null || respuesta.length == 0)
            throw RenapCliente.respuestaInvalida();
        if (!Stream.of(respuesta).allMatch(origen -> origen != null && completo.test(origen)))
            throw RenapCliente.respuestaInvalida();

        List<R> catalogo = Stream.of(respuesta).map(convertir).toList();
        cache.put(ruta, catalogo);
        return catalogo;
    }

    private static void validar(String codigo, int digitos, String mensaje) {
        if (codigo == null || !codigo.matches("\\d{" + digitos + "}"))
            throw new InvalidTerritoryCodeException(mensaje);
    }
}
