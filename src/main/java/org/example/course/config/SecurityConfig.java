package org.example.course.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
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

    // Chaine n1 (la plus prioritaire) : API REST. Reprise telle quelle depuis la section 5, seulement
    // deplacee dans cette classe avec un @Order explicite puisqu'il y a maintenant deux chaines.
    @Bean
    @Order(1)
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

    // Chaine n2 : pages Thymeleaf (section 8). Session classique + formulaire de login : ici CSRF reste
    // actif, les formulaires Thymeleaf (th:action) ajoutent automatiquement le jeton cache necessaire.
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // "/error" doit rester public : quand la chaine API (n1) rejette une requete avec
                        // sendError (401/403), le conteneur transfere en interne vers /error, qui ne correspond
                        // pas a /api/** et retombe donc ici. Sans ce permitAll, cette chaine redirigerait
                        // ce transfert vers /login et ecraserait le vrai statut 401/403 de l'API.
                        .requestMatchers("/login", "/error", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/employees/*/delete").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/employees/new", "/employees/*/edit").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.POST, "/employees", "/employees/*").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.GET, "/employees", "/employees/**").hasRole("EMPLOYEE")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied"));
        return http.build();
    }
}
