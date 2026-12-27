package com.luisbaquiax.users.modules.users.usecases.autenticar.application;

import com.luisbaquiax.users.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.users.modules.users.application.port.out.ITokenIssuer;
import com.luisbaquiax.users.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.users.modules.users.domain.exceptions.InvalidCredentialsException;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Inicio de sesión contra la cuenta local, sin consultar RENAP.
 *
 * <p>Usuario inexistente, contraseña incorrecta y cuenta inactiva responden lo mismo,
 * para no revelar qué cuentas existen.
 */
@Service
@RequiredArgsConstructor
public class AutenticarUsuarioUseCase {

    private final IUsuarioRepository usuarios;
    private final IPasswordHasher passwordHasher;
    private final ITokenIssuer tokenIssuer;

    /**
     * Sin @Transactional a propósito: solo lee la cuenta, y comparar con BCrypt dentro de
     * una transacción retendría una conexión durante el cálculo.
     */
    public AutenticarUsuarioResult ejecutar(AutenticarUsuarioCommand command) {
        Usuario usuario = usuarios.buscarPorUsername(command.username().trim()).orElse(null);
        // Sin cuenta se compara igualmente, para que el tiempo de respuesta no la delate.
        if (usuario == null) {
            passwordHasher.simularComparacion(command.contrasena());
            throw new InvalidCredentialsException();
        }
        boolean coincide = passwordHasher.coincide(command.contrasena(), usuario.passwordHash());
        if (!coincide || !usuario.activo())
            throw new InvalidCredentialsException();
        ITokenIssuer.TokenEmitido token = tokenIssuer.emitir(usuario);
        return new AutenticarUsuarioResult(token.valor(), token.expiraEn(), usuario.rol());
    }
}
