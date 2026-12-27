package com.luisbaquiax.users.modules.users.infrastructure.bootstrap;

import com.luisbaquiax.users.modules.users.usecases.precargar.application.PrecargarPersonalCommand;
import com.luisbaquiax.users.modules.users.usecases.precargar.application.PrecargarPersonalUseCase;
import com.luisbaquiax.users.modules.users.domain.models.Rol;
import com.luisbaquiax.users.modules.users.infrastructure.config.PropiedadesPersonal;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Crea al arrancar el administrador y los revisores definidos en la configuración externa. */
@Component
@RequiredArgsConstructor
class InicializadorPersonalElectoral implements ApplicationRunner {

    private static final Logger LOG =
            LoggerFactory.getLogger(InicializadorPersonalElectoral.class);

    private final PropiedadesPersonal propiedades;
    private final PrecargarPersonalUseCase precargarPersonal;

    @Override
    public void run(ApplicationArguments args) {
        precargar(propiedades.administrador(), Rol.ADMINISTRADOR_ELECTORAL);
        propiedades.revisores()
                .forEach(revisor -> precargar(revisor, Rol.REVISOR_ELECTORAL));
    }

    private void precargar(PropiedadesPersonal.Cuenta cuenta, Rol rol) {
        if (cuenta == null || !cuenta.configurada()) {
            LOG.warn("Hay una cuenta {} sin configurar; no se creó", rol);
            return;
        }
        if (cuenta.correo() == null || cuenta.correo().isBlank())
            throw new IllegalStateException(
                    "Falta el correo de la cuenta precargada " + cuenta.username());

        boolean creada = precargarPersonal.ejecutar(new PrecargarPersonalCommand(
                cuenta.username().trim(),
                cuenta.correo().trim(),
                cuenta.contrasena(),
                rol));
        if (creada)
            LOG.info("Cuenta {} precargada: {}", rol, cuenta.username());
    }
}
