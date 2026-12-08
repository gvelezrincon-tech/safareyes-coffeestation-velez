package es.safareyes.coffestation.config;

import es.safareyes.coffestation.security.JwtAuthFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

// seguridad de la API (fase 4): JWT sin estado y autorización por roles en dos niveles:
//   1. aquí, reglas por ruta (lo público, lo que necesita estar autenticado y los informes solo ADMIN)
//   2. en los controladores, @PreAuthorize en cada método con los roles de la tabla de endpoints
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Value("${app.cors.origenes:http://localhost:*}")
    private List<String> origenesPermitidos;

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                // API sin estado: no hay sesión ni cookies, así que CSRF no hace falta
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/v1/auth/**", "/error").permitAll()
                        // la carta y las categorías las ve cualquiera
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos/**", "/api/v1/categorias/**").permitAll()
                        .requestMatchers("/api/v1/informes/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                // 401 y 403 con el mismo formato ProblemDetail que el resto de errores
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> escribirError(req, res, 401,
                                "No autenticado", "Hay que iniciar sesión para hacer esta operación"))
                        .accessDeniedHandler((req, res, ex) -> escribirError(req, res, 403,
                                "Acceso denegado", "Tu rol no tiene permiso para hacer esta operación")))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // las contraseñas se guardan cifradas con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS: el front en otro puerto (4200 o el que sea en local) puede llamar a la API desde el navegador
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(origenesPermitidos);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Location"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    // escribe a mano un ProblemDetail en JSON (estos errores salen antes de llegar a los controladores)
    private static void escribirError(HttpServletRequest request, HttpServletResponse response,
                                      int estado, String titulo, String detalle) throws IOException {
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"type":"about:blank","title":"%s","status":%d,"detail":"%s","instance":"%s"}"""
                .formatted(titulo, estado, detalle, request.getRequestURI()));
    }
}
