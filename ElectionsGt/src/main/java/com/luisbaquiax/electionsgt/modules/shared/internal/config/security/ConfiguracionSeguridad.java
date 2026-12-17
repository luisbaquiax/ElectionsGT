package com.luisbaquiax.electionsgt.modules.shared.internal.config.security;

import com.luisbaquiax.electionsgt.modules.shared.internal.config.security.handlers.JsonAccessDeniedHandler;
import com.luisbaquiax.electionsgt.modules.shared.internal.config.security.handlers.JsonAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/** Única cadena de seguridad de la aplicación. Las rutas son privadas salvo las enumeradas. */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class ConfiguracionSeguridad {

    private static final String[] RUTAS_DE_INFRAESTRUCTURA = {
            "/actuator/health/**",
            "/actuator/info",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    private static final String[] RUTAS_DE_ACCESO = {
            "/api/auth/registro",
            "/api/auth/login"
    };

    private static final String[] RUTAS_DE_TERRITORIOS = {
            "/api/departamentos",
            "/api/departamentos/{codigo}/municipios"
    };

    private static final String[] RUTAS_DE_ELECCIONES = {
            "/api/elecciones",
            "/api/elecciones/{codigo}",
            "/api/elecciones/{codigo}/partidos",
            "/api/elecciones/{codigo}/candidaturas",
            "/api/elecciones/{codigo}/participacion",
            "/api/elecciones/{codigo}/resultados"
    };

    /** Solo entrega imágenes públicas; las privadas responden 404. */
    private static final String RUTA_DE_ARCHIVOS = "/api/archivos/{id}";

    @Bean
    SecurityFilterChain cadenaDeSeguridad(
            HttpSecurity http,
            JwtAuthenticationConverter convertidorDeRoles,
            JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(RUTAS_DE_INFRAESTRUCTURA).permitAll()
                        .requestMatchers(HttpMethod.POST, RUTAS_DE_ACCESO).permitAll()
                        .requestMatchers(HttpMethod.GET, RUTAS_DE_TERRITORIOS).permitAll()
                        .requestMatchers(HttpMethod.GET, RUTAS_DE_ELECCIONES).permitAll()
                        .requestMatchers(HttpMethod.GET, RUTA_DE_ARCHIVOS).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .oauth2ResourceServer(recurso -> recurso
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorDeRoles)));
        return http.build();
    }
}
