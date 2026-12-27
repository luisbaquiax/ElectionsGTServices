package com.luisbaquiax.users.modules.users.usecases.registrar.application;

import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.users.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.users.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.users.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.users.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.users.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.users.modules.shared.application.api.errors.ValidationException;
import com.luisbaquiax.users.modules.shared.Cui;
import com.luisbaquiax.users.modules.users.application.api.events.CuentaRegistrada;
import com.luisbaquiax.users.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.users.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.users.modules.users.domain.models.Rol;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;
import com.luisbaquiax.users.modules.users.usecases.validators.ReglaContrasena;
import org.junit.jupiter.api.BeforeEach;
import com.luisbaquiax.users.modules.users.usecases.validators.ReglaContrasena;
import org.junit.jupiter.api.Test;
import com.luisbaquiax.users.modules.users.usecases.validators.ReglaContrasena;
import org.junit.jupiter.api.extension.ExtendWith;
import com.luisbaquiax.users.modules.users.usecases.validators.ReglaContrasena;
import org.junit.jupiter.params.ParameterizedTest;
import com.luisbaquiax.users.modules.users.usecases.validators.ReglaContrasena;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarCiudadanoUseCaseTest {

    private static final Cui CUI = new Cui("2456789010901");
    private static final Instant AHORA = Instant.parse("2026-12-17T12:00:00Z");
    private static final RegistrarCiudadanoCommand COMMAND = new RegistrarCiudadanoCommand(
            CUI.valor(), " ana@example.com ", "clave-segura");

    @Mock
    private ICiudadanoLookup ciudadanos;
    @Mock
    private IUsuarioRepository usuarios;
    @Mock
    private IPasswordHasher passwordHasher;
    @Mock
    private RegistroOutbox outbox;

    private RegistrarCiudadanoUseCase useCase;

    @BeforeEach
    void preparar() {
        useCase = new RegistrarCiudadanoUseCase(
                new RegistrarCiudadanoValidator(new ReglaContrasena(), usuarios, ciudadanos),
                passwordHasher,
                new RegistrarCiudadanoTransaccion(
                        usuarios,
                        outbox,
                        Clock.fixed(AHORA, ZoneOffset.UTC)));
    }

    @Test
    void guardaUnaCuentaDeCiudadanoConLaContrasenaCifrada() {
        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.of(ciudadano(true)));
        when(passwordHasher.hash("clave-segura")).thenReturn("hash");
        when(usuarios.guardar(any())).thenAnswer(llamada -> conId(llamada.getArgument(0)));

        RegistrarCiudadanoResult resultado = useCase.ejecutar(COMMAND);

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).guardar(guardado.capture());
        assertThat(guardado.getValue()).isEqualTo(new Usuario(
                null, CUI.valor(), CUI, "ana@example.com", "hash", Rol.CIUDADANO, true, AHORA));
        assertThat(resultado.username()).isEqualTo(CUI.valor());
        assertThat(resultado.rol()).isEqualTo(Rol.CIUDADANO);
        verify(outbox).registrar(
                CuentaRegistrada.TIPO,
                7L,
                AHORA,
                new CuentaRegistrada(7, "ana@example.com", AHORA));
    }

    @Test
    void rechazaUnCuiQueRenapNoConoce() {
        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo("ciudadano-no-encontrado");
        verify(usuarios, never()).guardar(any());
    }

    @Test
    void rechazaUnCiudadanoInhabilitado() {
        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.of(ciudadano(false)));

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo("ciudadano-inhabilitado");
        verify(usuarios, never()).guardar(any());
    }

    @Test
    void noConsultaRenapSiLaCuentaYaExiste() {
        when(usuarios.existePorUsername(CUI.valor())).thenReturn(true);

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND))
                .isInstanceOf(ConflictException.class);
        verifyNoInteractions(ciudadanos, outbox);
    }

    @Test
    void noGuardaNadaSiRenapFalla() {
        when(ciudadanos.buscarPorCui(CUI)).thenThrow(
                new ExternalServiceException("renap-no-disponible", "Falla", null, null));

        assertThatThrownBy(() -> useCase.ejecutar(COMMAND))
                .isInstanceOf(ExternalServiceException.class);
        verify(usuarios, never()).guardar(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "corta",
            "          ",
            "áááááááááááááááááááááááááááááááááááááááá"
    })
    void rechazaContrasenasCortasEnBlancoODeMasDe72Bytes(String contrasena) {
        RegistrarCiudadanoCommand command = new RegistrarCiudadanoCommand(
                CUI.valor(), "ana@example.com", contrasena);

        assertThatThrownBy(() -> useCase.ejecutar(command))
                .isInstanceOf(ValidationException.class);
        verifyNoInteractions(ciudadanos, usuarios);
    }

    private static Usuario conId(Usuario usuario) {
        return new Usuario(
                7L,
                usuario.username(),
                usuario.cui(),
                usuario.correo(),
                usuario.passwordHash(),
                usuario.rol(),
                usuario.activo(),
                usuario.creadoEn());
    }

    private static CiudadanoResumen ciudadano(boolean habilitado) {
        return new CiudadanoResumen(
                CUI, "Ana", "Pérez", LocalDate.of(1998, 4, 15), "09", "0901", habilitado);
    }
}
