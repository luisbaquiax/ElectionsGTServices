package com.luisbaquiax.users.modules.users.application.port.out;

import com.luisbaquiax.users.modules.users.domain.models.Usuario;

import java.time.Instant;

public interface ITokenIssuer {

    TokenEmitido emitir(Usuario usuario);

    record TokenEmitido(String valor, Instant expiraEn) {

        @Override
        public String toString() {
            return "TokenEmitido[expiraEn=" + expiraEn + "]";
        }
    }
}
