package com.example.revame.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import jakarta.servlet.DispatcherType;

@Configuration
@EnableWebSecurity
public class SegurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider proveedorAutenticacion(
            DetallesUsuarioServicio detallesUsuarioServicio,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(detallesUsuarioServicio);

        proveedor.setPasswordEncoder(passwordEncoder);

        return proveedor;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider proveedor) {

        return new ProviderManager(proveedor);
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(
            HttpSecurity http,
            JwtFiltro jwtFiltro,
            DaoAuthenticationProvider proveedor) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        .requestMatchers("/error").permitAll()

                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login")
                        .permitAll()

                        .requestMatchers(HttpMethod.GET,
                                "/api/videojuegos/**",
                                "/api/resenas/**")
                        .permitAll()

                        .requestMatchers(HttpMethod.POST,
                                "/api/videojuegos/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT,
                                "/api/videojuegos/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/videojuegos/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        .anyRequest().authenticated())

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, error) -> response.setStatus(401))
                        .accessDeniedHandler((request, response, error) -> response.setStatus(403)))

                .authenticationProvider(proveedor)

                .addFilterBefore(
                        jwtFiltro,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
