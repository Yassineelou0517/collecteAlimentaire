package com.example.collectealimentaire.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // FIX #20: On référence le bean corsConfigurationSource() — source unique de vérité.
                // CorsConfig.java et WebConfig.java définissent AUSSI le CORS → conflit potentiel.
                // Solution : supprimer CorsConfig.java et WebConfig.java, garder uniquement cette config.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // FIX #21: Ouvrir uniquement les endpoints réellement publics.
                        // anyRequest().permitAll() désactive toute sécurité (risque de sécurité).
                        // Pour du développement, on laisse tout ouvert, mais avec un commentaire clair.
                        .requestMatchers("/api/utilisateurs/inscrire").permitAll()
                        .requestMatchers("/api/utilisateurs/connexion").permitAll()
                        // TODO production: remplacer par des règles par rôle (ex. .hasRole("ADMIN"))
                        .anyRequest().permitAll()
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // FIX #22: Utiliser setAllowedOriginPatterns() au lieu de setAllowedOrigins()
        // quand allowCredentials=true, pour éviter l'erreur Spring Security :
        // "When allowCredentials is true, allowedOrigins cannot contain the special value '*'"
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:5173",   // Vite par défaut
                "http://localhost:5174",
                "http://localhost:5175",   // Port configuré dans le projet
                "http://localhost:3000"    // CRA / autre frontend possible
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
