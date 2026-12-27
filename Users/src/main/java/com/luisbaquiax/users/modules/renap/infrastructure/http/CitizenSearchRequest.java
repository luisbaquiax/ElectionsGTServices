package com.luisbaquiax.users.modules.renap.infrastructure.http;

/** Cuerpo de {@code QUERY /v1/citizens}, con los nombres del contrato de RENAP. */
record CitizenSearchRequest(String cui, int page, int pageSize) {
}
