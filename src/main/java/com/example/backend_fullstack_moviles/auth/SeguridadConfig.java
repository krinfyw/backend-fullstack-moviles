package com.example.backend_fullstack_moviles.auth;

import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
class SeguridadConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(16, 32, 1, 19456, 2);
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.origen:http://localhost:5173}") String origen) {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(origen));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type", "Authorization"));

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/v1/**", cors);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var rutas = PathPatternRequestMatcher.withDefaults();
        var registro = rutas.matcher(HttpMethod.POST, "/api/v1/auth/register");
        var login = rutas.matcher(HttpMethod.POST, "/api/v1/auth/login");
        var sesion = rutas.matcher(HttpMethod.GET, "/api/v1/auth/sesion");
        var perfil = rutas.matcher("/api/v1/perfil");
        var listar =rutas.matcher(HttpMethod.GET, "/api/v1/usuarios");
        var obtener = rutas.matcher(HttpMethod.GET, "/api/v1/usuarios/{id}");
        var crear = rutas.matcher(HttpMethod.POST, "/api/v1/usuarios");
        var modificar = rutas.matcher(HttpMethod.PUT, "/api/v1/usuarios/{id}");
        var activar = rutas.matcher(HttpMethod.PUT, "/api/v1/usuarios/{id}/activar");
        var desactivar = rutas.matcher(HttpMethod.DELETE, "/api/v1/usuarios/{id}");
        var cambiarRol = rutas.matcher(HttpMethod.PUT, "/api/v1/usuarios/{id}/rol");
        var catalogo = rutas.matcher(HttpMethod.GET, "/api/v1/catalogo/productos");
        var categorias = rutas.matcher(HttpMethod.GET, "/api/v1/catalogo/categorias");
        var crearPedido = rutas.matcher(HttpMethod.POST, "/api/v1/pedidos");
        var misPedidos = rutas.matcher(HttpMethod.GET, "/api/v1/pedidos/mis");
        var detallePedido = rutas.matcher(HttpMethod.GET, "/api/v1/pedidos/{id}");
        var gestionPedidos = rutas.matcher("/api/v1/admin/pedidos/**");
        var gestionProductos = rutas.matcher("/api/v1/gestion/**");
        var crearCategoria = rutas.matcher(HttpMethod.POST, "/api/v1/admin/categorias");
        var editarCategoria = rutas.matcher(HttpMethod.PUT, "/api/v1/admin/categorias/{id}");
        var desactivarCategoria = rutas.matcher(HttpMethod.DELETE, "/api/v1/admin/categorias/{id}");
        var activarCategoria = rutas.matcher(HttpMethod.PUT, "/api/v1/admin/categorias/{id}/activar");
        
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);

        return http
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.ignoringRequestMatchers(registro, login, crear, modificar, activar, desactivar, cambiarRol,
                                                        crearCategoria, editarCategoria, desactivarCategoria, activarCategoria,
                                                        gestionPedidos, gestionProductos, perfil))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(registro, login).permitAll()
                        .requestMatchers(catalogo, categorias).permitAll()
                        .requestMatchers(
                                rutas.matcher("/swagger-ui.html"),
                                rutas.matcher("/swagger-ui/**"),
                                rutas.matcher("/v3/api-docs/**")).permitAll()
                        .requestMatchers(sesion).authenticated()
                        .requestMatchers(perfil).authenticated()
                        .requestMatchers(listar, obtener, crear, modificar, activar, desactivar, cambiarRol).hasRole("ADMIN")
                        .requestMatchers(crearPedido).hasRole("CLIENTE")
                        .requestMatchers(gestionPedidos, gestionProductos).hasAnyRole("ADMIN", "VENDEDOR")
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers(misPedidos, detallePedido).hasRole("CLIENTE")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }
}