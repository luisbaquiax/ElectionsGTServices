package com.luisbaquiax.votingservice.modules.voting.domain.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Porcentajes con dos decimales. */
public final class Porcentaje {

    public static final BigDecimal CERO = new BigDecimal("0.00");
    public static final BigDecimal CIEN = new BigDecimal("100.00");

    private Porcentaje() {
    }

    /** Con un total de cero, el porcentaje es 0.00. */
    public static BigDecimal de(long parte, long total) {
        if (total == 0)
            return CERO;
        return BigDecimal.valueOf(parte)
                .multiply(CIEN)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
