package com.luisbaquiax.electionsgt.modules.renap.infrastructure.http;

/** Elemento de {@code GET /v1/municipalities}. */
record Municipality(String code, String name, String departmentCode) {

    boolean completo() {
        return code != null
                && code.matches("\\d{4}")
                && name != null
                && departmentCode != null
                && departmentCode.equals(code.substring(0, 2));
    }
}
