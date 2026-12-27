package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.mail;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Llena las plantillas reales y comprueba su versión en texto plano. */
class ThymeleafPlantillaCorreoTest {

    private static final String PIE = """
            Este es un correo automático, por favor no lo responda.
            ElectionsGT es una simulación académica.""";

    private final ThymeleafPlantillaCorreo plantillas = new ThymeleafPlantillaCorreo(motor());

    @Test
    void cuentaRegistrada() {
        comprueba(llenar(TipoNotificacion.CUENTA, "REGISTRADO", null, Map.of("fecha", "hoy")), """
                Le damos la bienvenida. Su cuenta quedó registrada.
                Trámite: Registro de cuenta
                Estado: REGISTRADO
                Fecha: hoy
                Inicie sesión con su CUI y la contraseña que eligió.""");
    }

    @Test
    void partidoNuevo() {
        comprueba(llenar(TipoNotificacion.PARTIDO, "PENDIENTE", null, Map.of(
                "tramite", "partido", "nombre", "Alianza", "siglas", "ALI", "fecha", "hoy")), """
                Recibimos su solicitud de inscripción de partido.
                Nombre: Alianza
                Siglas: ALI
                Estado: PENDIENTE
                Fecha: hoy
                Le avisaremos por este medio cuando se revise.""");
    }

    @Test
    void candidaturaCorregida() {
        comprueba(llenar(TipoNotificacion.CANDIDATURA, "PENDIENTE", null, Map.of(
                "tramite", "candidatura", "nombre", "Ana", "cargo", "Alcaldía",
                "municipio", "0101", "anterior", "OBSERVADO", "fecha", "hoy")), """
                Recibimos la corrección de su solicitud de inscripción de candidatura.
                Nombre: Ana
                Cargo: Alcaldía
                Código de municipio: 0101
                Estado anterior: OBSERVADO
                Estado: PENDIENTE
                Fecha: hoy
                Le avisaremos por este medio cuando se revise.""");
    }

    @Test
    void solicitudObservada() {
        comprueba(revisada("OBSERVADO", "Logotipo ilegible"), """
                Se revisó su solicitud de inscripción de partido.
                OBSERVADO
                Nombre: Alianza
                Motivo: Logotipo ilegible
                Fecha: hoy
                Corrija y reenvíe la solicitud antes de que venza el plazo.""");
    }

    @Test
    void solicitudRechazada() {
        comprueba(revisada("RECHAZADO", "Documento falso"), """
                Se revisó su solicitud de inscripción de partido.
                RECHAZADO
                Nombre: Alianza
                Motivo: Documento falso
                Fecha: hoy""");
    }

    @Test
    void solicitudAprobadaSinMotivo() {
        for (String motivo : new String[]{null, " "})
            comprueba(revisada("APROBADO", motivo), """
                    Se revisó su solicitud de inscripción de partido.
                    APROBADO
                    Nombre: Alianza
                    Fecha: hoy""");
    }

    @Test
    void empadronamientoConfirmado() {
        comprueba(llenar(TipoNotificacion.EMPADRONAMIENTO, "REGISTRADO", null, Map.of(
                "eleccion", "Elección 2027", "centro", "Escuela Central",
                "direccion", "Zona 1", "mesa", "M-2", "fecha", "hoy")), """
                Su empadronamiento quedó confirmado. Este es su lugar de votación:
                Estado: REGISTRADO
                Elección: Elección 2027
                Centro: Escuela Central
                Dirección: Zona 1
                Mesa: M-2
                Fecha: hoy""");
    }

    @Test
    void elTextoDelUsuarioNoSeInterpretaComoHtml() {
        Mensaje mensaje = revisada("RECHAZADO", "<img src=x onerror=alert(1)>");

        assertThat(mensaje.html()).doesNotContain("<img").contains("&lt;img");
    }

    private Mensaje revisada(String estado, String motivo) {
        return llenar(TipoNotificacion.PARTIDO, estado, motivo, Map.of(
                "tramite", "partido", "nombre", "Alianza", "fecha", "hoy"));
    }

    private Mensaje llenar(
            TipoNotificacion tramite,
            String estado,
            String motivo,
            Map<String, String> datos) {

        return plantillas.llenar(Notificacion.pendiente(
                new Origen(UUID.randomUUID(), null),
                Destinatario.porCorreo("ana@example.com"),
                tramite,
                5,
                estado,
                motivo,
                new Contenido("Asunto", datos),
                Instant.EPOCH));
    }

    private static void comprueba(Mensaje mensaje, String texto) {
        assertThat(mensaje.asunto()).isEqualTo("Asunto");
        assertThat(mensaje.html()).contains("<title>Asunto</title>").doesNotContain(" th:");
        assertThat(TextoPlano.desde(mensaje.html()))
                .isEqualTo("ElectionsGT\n" + texto + "\n" + PIE);
    }

    private static SpringTemplateEngine motor() {
        ClassLoaderTemplateResolver plantillas = new ClassLoaderTemplateResolver();
        plantillas.setPrefix("templates/");
        plantillas.setSuffix(".html");
        plantillas.setCharacterEncoding("UTF-8");
        SpringTemplateEngine motor = new SpringTemplateEngine();
        motor.setTemplateResolver(plantillas);
        return motor;
    }
}
