package com.luisbaquiax.users.modules.users.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Cuentas precargadas, {@code app.personal.*}. Una cuenta sin username se omite. */
@ConfigurationProperties(prefix = "app.personal")
public record PropiedadesPersonal(Cuenta administrador, List<Cuenta> revisores) {

    public PropiedadesPersonal {
        revisores = revisores == null ? List.of() : List.copyOf(revisores);
    }

    public record Cuenta(String username, String correo, String contrasena) {

        public boolean configurada() {
            return username != null && !username.isBlank();
        }

        @Override
        public String toString() {
            return "Cuenta[username=" + username + "]";
        }
    }
}
