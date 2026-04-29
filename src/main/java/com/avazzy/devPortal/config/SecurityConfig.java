package com.avazzy.devPortal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Desabilitado para facilitar testes com Postman
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/v1/registries/**").permitAll() // Público
                        .requestMatchers("/api/v1/registries/import").hasRole("ADMIN") // Restrito
                        .requestMatchers("/dashboard/**").permitAll() // Ou .hasRole("ADMIN") se quiser proteger
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults()) // Autenticação básica (Usuário/Senha)
                .headers(headers -> headers.frameOptions(frame -> frame.disable())); // Para o H2

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // Criando um usuário em memória para teste
        UserDetails admin = User.withDefaultPasswordEncoder()
                .username("admin")
                .password("password123")
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(admin);
    }
}

