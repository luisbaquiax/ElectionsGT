package com.luisbaquiax.electionsgt.modules.shared.internal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Reloj inyectable: las pruebas fijan la hora sin depender del sistema. */
@Configuration
class ConfiguracionReloj {

    @Bean
    Clock reloj() {
        return Clock.systemUTC();
    }
}
