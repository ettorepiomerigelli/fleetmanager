package com.fleetmanager.config;

import com.fleetmanager.security.filter.JwtAuthenticationFilter;
import com.fleetmanager.security.JwtTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Import necessari per CORS in Spring Security
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(JwtTokenProvider jwtTokenProvider, UserDetailsService userDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:4200", "http://127.0.0.1:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // NOMI DEI RUOLI (senza prefisso ROLE_)
        final String[] ALL_USER_ROLES = {
                "AMMINISTRATORE",
                "PRIVATO",
                "AZIENDA"
        };

        final String[] STANDARD_USER_ROLES = {
                "PRIVATO",
                "AZIENDA"
        };

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/images/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/test/**").permitAll()

                        .requestMatchers("/api/auth/login").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/utenti").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/manutenzioni/salva")
                        .hasAuthority("ROLE_AMMINISTRATORE")

                        .requestMatchers(HttpMethod.GET, "/api/admin/vehicles/{targa}")
                        .hasAuthority("ROLE_AMMINISTRATORE")

                        .requestMatchers(HttpMethod.POST, "/api/bookings/by-veicolo")
                        .hasAuthority("ROLE_AMMINISTRATORE")

                        .requestMatchers(HttpMethod.DELETE, "/api/*")
                        .hasAuthority("ROLE_AMMINISTRATORE")

                        // Accesso per tutti i ruoli. hasAnyRole aggiunge automaticamente ROLE_
                        .requestMatchers("/api/vehicles/**").hasAnyRole(ALL_USER_ROLES)
                        .requestMatchers(HttpMethod.GET, "/api/{targa}").hasAnyRole(ALL_USER_ROLES)
                        .requestMatchers("/api/Prenotazioni/calcola-totale").hasAnyRole(ALL_USER_ROLES)

                        // Creazione prenotazioni solo per utenti standard
                        .requestMatchers(HttpMethod.POST, "/api/Prenotazioni").hasAnyRole("PRIVATO", "AZIENDA")

                        // Creazione booking (legato alla prenotazione) solo per utenti standard
                        .requestMatchers(HttpMethod.POST, "/api/bookings").hasAnyRole("PRIVATO", "AZIENDA")

                        // PAGAMENTI:
                        // Creazione pagamento: utenti standard
                        .requestMatchers(HttpMethod.POST, "/api/pagamenti").hasAnyRole("PRIVATO", "AZIENDA")
                        .requestMatchers("/api/pagamenti/by-prenotazione/**").hasAnyRole("PRIVATO", "AZIENDA")
                        // Tutti gli altri endpoint di pagamenti (GET/PUT/DELETE ecc.) solo admin
                        .requestMatchers("/api/pagamenti/**").hasRole("AMMINISTRATORE")

                        // Rotte specifiche per l'Amministratore
                        .requestMatchers("/api/amministratori/**").hasRole("AMMINISTRATORE")

                        // Rotte specifiche per utenti standard
                        .requestMatchers("/api/utenti/**").hasAnyRole(STANDARD_USER_ROLES)

                        // Tutte le altre richieste devono essere autenticate
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }



    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}