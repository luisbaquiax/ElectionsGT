package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.config;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Map;

@Configuration
class ConfiguracionNotificaciones {

    private static final int HILOS = 2;
    private static final int COLA = 200;
    private static final int ESPERA_AL_CERRAR = 20;

    @Bean
    ThreadPoolTaskExecutor ejecutorNotificaciones() {
        ThreadPoolTaskExecutor ejecutor = new ThreadPoolTaskExecutor();
        ejecutor.setCorePoolSize(HILOS);
        ejecutor.setMaxPoolSize(HILOS);
        ejecutor.setQueueCapacity(COLA);
        ejecutor.setThreadNamePrefix("correo-");
        ejecutor.setTaskDecorator(ConfiguracionNotificaciones::conCorrelacion);
        ejecutor.setWaitForTasksToCompleteOnShutdown(true);
        ejecutor.setAwaitTerminationSeconds(ESPERA_AL_CERRAR);
        return ejecutor;
    }

    /** Los logs del envío conservan el identificador de la petición que lo originó. */
    private static Runnable conCorrelacion(Runnable tarea) {
        Map<String, String> contexto = MDC.getCopyOfContextMap();
        return () -> {
            if (contexto != null)
                MDC.setContextMap(contexto);
            try {
                tarea.run();
            } finally {
                MDC.clear();
            }
        };
    }
}
