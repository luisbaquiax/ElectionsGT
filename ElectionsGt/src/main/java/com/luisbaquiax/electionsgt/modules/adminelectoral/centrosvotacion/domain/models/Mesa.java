package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models;

public record Mesa(Long id, long centroId, String codigo, int capacidad, int ocupados) {

    public int disponibles() {
        return capacidad - ocupados;
    }

    public Mesa conCapacidad(int nuevaCapacidad) {
        return new Mesa(id, centroId, codigo, nuevaCapacidad, ocupados);
    }
}
