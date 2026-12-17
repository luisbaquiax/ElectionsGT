package com.luisbaquiax.electionsgt.modules.notifications.domain.models;

/** Correo en texto plano. Se guarda para poder reintentar el envío. */
public record Mensaje(String asunto, String cuerpo) {
}
