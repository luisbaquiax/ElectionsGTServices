package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Entorno común de las pruebas de partidos y candidaturas: PostgreSQL real, y dobles de RENAP
 * y del almacenamiento. El contenedor se comparte porque Spring reutiliza el contexto.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
abstract class EntornoSolicitudes {

    static final String ELECCION = "/api/v1/elecciones/" + DatosElectorales.CODIGO;
    static final String ANA = "1000000000101";
    static final String LUIS = "1000000000202";
    static final String CANDIDATO = "2000000000101";
    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1};
    static final byte[] PDF = "%PDF-1.7 ficticio".getBytes(StandardCharsets.US_ASCII);

    @Autowired
    MockMvc mockMvc;
    @Autowired
    JdbcTemplate jdbc;
    @MockitoBean
    ICiudadanoLookup ciudadanos;
    @MockitoBean
    IObjetoStorage objetos;

    /** Elección con los plazos abiertos según la hora real y un centro en 0101. */
    @BeforeEach
    void prepararEleccion() {
        DatosElectorales.limpiar(jdbc);
        jdbc.execute("truncate files.stored_file");
        jdbc.update("""
                insert into adminelectoral.election
                    (code, name, party_registration_deadline, candidacy_registration_deadline,
                     voter_registration_deadline, voting_start, voting_end)
                values (?, 'Elección', now() + interval '1 day', now() + interval '2 days',
                        now() + interval '3 days', now() + interval '4 days',
                        now() + interval '5 days')
                """, DatosElectorales.CODIGO);
        jdbc.update("""
                insert into adminelectoral.polling_center
                    (election_id, code, name, address, department_code, department_name,
                     municipality_code, municipality_name)
                select id, 'C-1', 'Centro', 'Parque', '01', 'Guatemala', '0101', 'Guatemala'
                from adminelectoral.election
                """);
        when(objetos.subir(any(), any(), any())).thenReturn("pruebas");
        when(objetos.leer(any(), any())).thenReturn(PDF);
        for (String cui : List.of(ANA, LUIS, CANDIDATO))
            when(ciudadanos.buscarPorCui(new Cui(cui))).thenReturn(Optional.of(
                    new CiudadanoResumen(
                            new Cui(cui),
                            "Ana Lucía",
                            "Pérez",
                            LocalDate.of(1980, 1, 1),
                            "01",
                            "0101",
                            true)));
    }

    static RequestPostProcessor ciudadano(String cui) {
        return jwt()
                .jwt(token -> token.subject(cui.substring(10)).claim("cui", cui))
                .authorities(new SimpleGrantedAuthority("ROLE_CIUDADANO"));
    }

    static RequestPostProcessor personal(String rol) {
        return jwt()
                .jwt(token -> token.subject("2"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    static RequestPostProcessor revisor() {
        return personal("REVISOR_ELECTORAL");
    }

    ResultActions inscribirPartido(String cui, String nombre, String siglas) throws Exception {
        return inscribirPartido(ciudadano(cui), nombre, siglas);
    }

    ResultActions inscribirPartido(
            RequestPostProcessor quien,
            String nombre,
            String siglas) throws Exception {

        return mockMvc.perform(multipart(ELECCION + "/partidos")
                .file(new MockMultipartFile("logotipo", "logo.png", "image/png", PNG))
                .file(new MockMultipartFile("documentacion", "acta.pdf", "application/pdf", PDF))
                .param("nombre", nombre)
                .param("siglas", siglas)
                .param("telefono", "55500001")
                .with(quien));
    }

    ResultActions inscribirCandidatura(
            String representante,
            String cui,
            String cargo,
            String municipio) throws Exception {

        return inscribirCandidatura(ciudadano(representante), cui, cargo, municipio);
    }

    ResultActions inscribirCandidatura(
            RequestPostProcessor quien,
            String cui,
            String cargo,
            String municipio) throws Exception {

        return mockMvc.perform(multipart(ELECCION + "/candidaturas")
                .file(new MockMultipartFile("fotografia", "foto.png", "image/png", PNG))
                .file(new MockMultipartFile("documento", "legal.pdf", "application/pdf", PDF))
                .param("cui", cui)
                .param("cargo", cargo)
                .param("municipio", municipio)
                .with(quien));
    }

    ResultActions revisar(String ruta, String estado, String motivo, long version)
            throws Exception {

        return mockMvc.perform(post(ruta + "/revisiones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estado":"%s","motivo":"%s","version":%d}
                        """.formatted(estado, motivo, version))
                .with(revisor()));
    }

    ResultActions consultar(String ruta, RequestPostProcessor quien) throws Exception {
        return mockMvc.perform(get(ruta).with(quien));
    }

    static void error(ResultActions respuesta, int http, String codigo) throws Exception {
        respuesta.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
    }

    /** Ruta del último partido o de la última candidatura. */
    String ultima(String tabla, String recurso) {
        return "/api/v1/" + recurso + "/" + jdbc.queryForObject(
                "select max(id) from adminelectoral." + tabla, Long.class);
    }

    String partidoAprobado(String cui, String nombre, String siglas) throws Exception {
        inscribirPartido(cui, nombre, siglas).andExpect(status().isCreated());
        String ruta = ultima("party", "partidos");
        revisar(ruta, "APROBADO", "", 0).andExpect(status().isOk());
        return ruta;
    }

    long contar(String origen) {
        return jdbc.queryForObject("select count(*) from " + origen, Long.class);
    }
}
