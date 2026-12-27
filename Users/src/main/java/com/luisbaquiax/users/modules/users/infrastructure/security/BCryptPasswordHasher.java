package com.luisbaquiax.users.modules.users.infrastructure.security;

import com.luisbaquiax.users.modules.users.application.port.out.IPasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class BCryptPasswordHasher implements IPasswordHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final String hashSenuelo = encoder.encode(UUID.randomUUID().toString());

    @Override
    public String hash(String contrasena) {
        return encoder.encode(contrasena);
    }

    @Override
    public boolean coincide(String contrasena, String hash) {
        return encoder.matches(contrasena, hash);
    }

    @Override
    public void simularComparacion(String contrasena) {
        encoder.matches(contrasena, hashSenuelo);
    }
}
