package com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application;

import com.luisbaquiax.users.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.users.modules.users.domain.exceptions.AccountNotFoundException;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultarContactoUseCaseTest {

    private static final String CUI = "2456789010901";

    private final IUsuarioRepository usuarios = mock(IUsuarioRepository.class);
    private final ConsultarContactoUseCase useCase = new ConsultarContactoUseCase(usuarios);

    @Test
    void devuelveElCorreoDeLaCuenta() {
        Usuario usuario = mock(Usuario.class);
        when(usuario.correo()).thenReturn("ana@example.com");
        when(usuarios.buscarPorCui(CUI)).thenReturn(Optional.of(usuario));

        ConsultarContactoResult result = useCase.ejecutar(new ConsultarContactoQuery(CUI));

        assertThat(result.correo()).isEqualTo("ana@example.com");
        assertThat(result.toString()).doesNotContain("ana@example.com");
    }

    @Test
    void sinCuentaLanzaNoEncontrado() {
        when(usuarios.buscarPorCui(CUI)).thenReturn(Optional.empty());

        assertThatExceptionOfType(AccountNotFoundException.class)
                .isThrownBy(() -> useCase.ejecutar(new ConsultarContactoQuery(CUI)));
    }
}
