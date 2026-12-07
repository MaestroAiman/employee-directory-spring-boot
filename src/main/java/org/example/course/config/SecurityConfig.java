package org.example.course.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Comptes et roles stockes dans les tables users/authorities (schema standard attendu par JdbcUserDetailsManager).
    // Les mots de passe sont prefixes {bcrypt} : le DelegatingPasswordEncoder par defaut de Spring Security
    // sait donc les verifier sans qu'on ait besoin de declarer explicitement un bean PasswordEncoder.
    @Bean
    public JdbcUserDetailsManager userDetailsManager(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    // Chaine dediee a l'API REST (/api/**). Le reste de l'application (pages Thymeleaf) n'est pas
    // encore protege : ce sera fait en section 8 avec une deuxieme chaine de securite.
    @Bean
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/**").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.POST, "/api/**").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/**").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .httpBasic(withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Pas de cookie de session (Basic Auth + STATELESS) : l'API n'est pas exposee au risque
                // que CSRF protege (une attaque CSRF s'appuie sur un cookie envoye automatiquement par le navigateur).
                .csrf(csrf -> csrf.disable());
        return http.build();
    }
}
