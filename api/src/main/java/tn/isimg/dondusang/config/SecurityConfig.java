package tn.isimg.dondusang.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tn.isimg.dondusang.exception.ApiError;

import java.io.IOException;
import java.util.List;

/**
 * Sécurité HTTP Basic.
 * <ul>
 *   <li>Swagger UI et /v3/api-docs : accessibles sans authentification.</li>
 *   <li>GET /api/** : rôles ADMIN ou CONSULTANT.</li>
 *   <li>POST / PUT / DELETE /api/** : rôle ADMIN uniquement.</li>
 * </ul>
 * Les erreurs 401 et 403 sont renvoyées au même format JSON que les autres erreurs de l'API.
 */
@Configuration
public class SecurityConfig {

    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API REST sans état, consommée par des clients non-navigateurs : CSRF inutile
                .csrf(AbstractHttpConfigurer::disable)
                // CORS : autorise un client web servi depuis une autre origine (ex. frontend/index.html ouvert à part)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/error").permitAll()
                        // Interface web (fichier statique) : elle appelle ensuite l'API avec les identifiants saisis
                        .requestMatchers("/", "/index.html", "/favicon.ico").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("ADMIN", "CONSULTANT")
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(authenticationEntryPoint()))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler()))
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .headers(Customizer.withDefaults());
        return http.build();
    }

    /**
     * Utilisateurs de test en mémoire. Les mots de passe sont hachés (BCrypt) au démarrage :
     * ils n'apparaissent en clair que dans ce code, ce qui n'est acceptable qu'en contexte pédagogique.
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode("admin123")).roles("ADMIN").build(),
                User.withUsername("consultant").password(encoder.encode("consult123")).roles("CONSULTANT").build());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /** Origines, méthodes et en-têtes acceptés pour les appels cross-origin vers /api/**. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        config.setExposedHeaders(List.of("Location"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    /**
     * 401 : identifiants absents ou incorrects.
     * L'en-tête WWW-Authenticate n'est pas envoyé aux appels JavaScript (X-Requested-With),
     * sinon le navigateur afficherait sa propre fenêtre de connexion par-dessus l'interface.
     */
    private AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, ex) -> {
            if (!"XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                response.setHeader("WWW-Authenticate", "Basic realm=\"ISIMG Don du Sang\"");
            }
            write(request, response, HttpServletResponse.SC_UNAUTHORIZED, "NON_AUTHENTIFIE",
                    "Identifiants absents ou incorrects : authentification HTTP Basic requise");
        };
    }

    /** 403 : utilisateur authentifié mais sans le rôle requis. */
    private AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) -> write(request, response, HttpServletResponse.SC_FORBIDDEN,
                "ACCES_REFUSE", "Votre rôle ne permet pas cette opération (rôle ADMIN requis)");
    }

    private void write(HttpServletRequest request, HttpServletResponse response,
                       int status, String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(),
                ApiError.of(status, code, message, request.getRequestURI()));
    }
}
