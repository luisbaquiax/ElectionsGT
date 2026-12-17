package com.luisbaquiax.electionsgt.modules.shared.internal.config.web;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
class ConfiguracionFiltros {

    /**
     * El filtro no se declara como bean: Modulith Observability lo envolvería en un proxy
     * CGLIB que deja sin inicializar los campos de {@code GenericFilterBean}.
     */
    @Bean
    FilterRegistrationBean<FiltroCorrelacion> registroFiltroCorrelacion() {
        FilterRegistrationBean<FiltroCorrelacion> registro =
                new FilterRegistrationBean<>(new FiltroCorrelacion());
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registro;
    }
}
