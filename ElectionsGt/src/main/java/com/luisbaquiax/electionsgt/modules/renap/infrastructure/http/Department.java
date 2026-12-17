package com.luisbaquiax.electionsgt.modules.renap.infrastructure.http;

/** Elemento de {@code GET /v1/departments}. */
record Department(String code, String name) {

    boolean completo() {
        return code != null
                && code.matches("\\d{2}")
                && name != null;
    }
}
