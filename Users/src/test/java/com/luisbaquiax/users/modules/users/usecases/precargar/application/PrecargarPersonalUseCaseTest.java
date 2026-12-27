package com.luisbaquiax.users.modules.users.usecases.precargar.application;

import com.luisbaquiax.users.modules.shared.application.api.errors.ValidationException;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrecargarPersonalUseCaseTest {

    private static final Instant AHORA = Instant.parse("2026-12-17T12:00:00Z");

    @Mock
    private IUsuarioRepository usuarios;
    @Mock
    private IPasswordHasher passwordHasher;

    private PrecargarPersonalUseCase useCase;

    @BeforeEach
    void preparar() {
        useCase = new PrecargarPersonalUseCase(
                usuarios,
                passwordHasher,
                new ReglaContrasena(),
                Clock.fixed(AHORA, ZoneOffset.UTC));
    }

    @Test
    void creaLaCuentaSinCui() {
        when(passwordHasher.hash("clave-admin")).thenReturn("hash");

        assertThat(useCase.ejecutar(command("clave-admin"))).isTrue();
        verify(usuarios).guardar(new Usuario(
                null,
                "admin",
                null,
                "admin@example.com",
                "hash",
                Rol.ADMINISTRADOR_ELECTORAL,
                true,
                AHORA));
    }

    @Test
    void noModificaUnaCuentaExistente() {
        when(usuarios.existePorUsername("admin")).thenReturn(true);

        assertThat(useCase.ejecutar(command("otra-clave"))).isFalse();
        verify(usuarios, never()).guardar(any());
    }

    @Test
    void rechazaUnaContrasenaDebil() {
        assertThatThrownBy(() -> useCase.ejecutar(command("")))
                .isInstanceOf(ValidationException.class);
        verify(usuarios, never()).guardar(any());
    }

    private static PrecargarPersonalCommand command(String contrasena) {
        return new PrecargarPersonalCommand(
                "admin", "admin@example.com", contrasena, Rol.ADMINISTRADOR_ELECTORAL);
    }
}
