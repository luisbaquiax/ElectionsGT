package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

/** Operaciones que exigen una transacción ya abierta por quien las llama. */
public interface IEleccionControl {

    /**
     * Impide que la elección cambie de estado hasta que termine la transacción, sin bloquear
     * a otros lectores. Lanza {@code NotFoundException} si no existe.
     */
    EleccionResumen bloquearCompartida(String codigo);

    /** Pasa de CERRADA a PUBLICADA. Solo la usa {@code voting} al publicar los definitivos. */
    void marcarPublicada(long id);
}
