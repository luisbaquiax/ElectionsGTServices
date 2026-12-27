package com.luisbaquiax.notificationservice.modules.notifications;

import com.luisbaquiax.notificationservice.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Comprueba el registro de correos de los datos de demostración. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes"
})
@ActiveProfiles("demo-datos")
class DatosDemostracionIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void cargaCorreosEnviadosYUnoFallidoSinPendientes() {
        assertThat(contar("notifications.notification where send_status = 'ENVIADA'"))
                .isEqualTo(55);
        assertThat(contar("notifications.notification where send_status = 'FALLIDA'"))
                .isEqualTo(1);
        assertThat(contar("notifications.notification where send_status = 'PENDIENTE'")).isZero();
    }

    @Test
    void soloUsaCorreosFicticios() {
        assertThat(contar("notifications.notification where recipient_email not like '%@example.com'"))
                .isZero();
    }

    private int contar(String origen) {
        return jdbcTemplate.queryForObject("select count(*) from " + origen, Integer.class);
    }
}
