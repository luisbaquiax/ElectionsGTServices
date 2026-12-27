package com.luisbaquiax.padronservice.modules.padron.infrastructure.demo;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IFalloProvocado;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.DemonstrationFailureException;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import org.junit.jupiter.api.Test;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.convert.ConversionService;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.CUI;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FalloProvocadoTest {

    private final ApplicationContextRunner contexto = new ApplicationContextRunner()
            .withUserConfiguration(SinFalloProvocado.class, FalloProvocado.class)
            .withBean(ConversionService.class, ApplicationConversionService::getSharedInstance)
            .withPropertyValues("app.demo.cui-con-fallo=1000000000101,2000000000101");

    /** Aunque alguien defina la propiedad, sin el perfil no tiene efecto. */
    @Test
    void sinElPerfilDemoNoExiste() {
        contexto.run(ctx -> {
            assertThat(ctx).doesNotHaveBean(FalloProvocado.class);
            assertThatCode(() -> ctx.getBean(IFalloProvocado.class).comprobar(CUI))
                    .doesNotThrowAnyException();
        });
    }

    @Test
    void conElPerfilDemoFallaSoloParaLosCuiConfigurados() {
        contexto.withPropertyValues("spring.profiles.active=demo").run(ctx -> {
            IFalloProvocado fallo = ctx.getBean(IFalloProvocado.class);
            assertThatThrownBy(() -> fallo.comprobar(CUI))
                    .isInstanceOf(DemonstrationFailureException.class);
            assertThatCode(() -> fallo.comprobar(new Cui("3000000000101")))
                    .doesNotThrowAnyException();
        });
    }
}
