package com.luisbaquiax.users.modules.users.application.port.out;

public interface IPasswordHasher {

    String hash(String contrasena);

    boolean coincide(String contrasena, String hash);

    /** Tarda lo mismo que {@link #coincide}; se usa cuando la cuenta no existe. */
    void simularComparacion(String contrasena);
}
