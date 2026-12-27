package com.luisbaquiax.adminelectoralservice.modules.shared.internal.clock;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

record SetClockRequest(
        @NotNull(message = "La fecha es obligatoria, por ejemplo 2027-06-27T07:00:00.")
        LocalDateTime dateTime) {

    /** Se interpreta el texto original para rechazar una "Z" en vez de descartarla. */
    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    static SetClockRequest desdeJson(@JsonProperty("dateTime") String dateTime) {
        return new SetClockRequest(dateTime == null ? null : LocalDateTime.parse(dateTime));
    }
}
