package com.example.project3.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@OpenAPIDefinition(info = @Info(title = "Bank Management System API", version = "v1"),
        security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        String[] docs = {"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"};

        String[] customer = {
                "/api/v1/customer/get",
                "/api/v1/customer/update/*",
                "/api/v1/customer/delete/*",
                "/api/v1/account/add",
                "/api/v1/account/get",
                "/api/v1/account/delete/*",
                "/api/v1/account/deposit/*",
                "/api/v1/account/withdraw/*",
                "/api/v1/account/transfer"
        };

        String[] staff = {
                "/api/v1/account/active-account/*",
                "/api/v1/account/block-account/*"
        };

        String[] admin = {
                "/api/v1/employee/add-employee",
                "/api/v1/employee/get-all",
                "/api/v1/employee/update/*",
                "/api/v1/employee/delete/*",
                "/api/v1/customer/get-all",
                "/api/v1/account/get-all"
        };

        return http
                // No cookies or sessions: every request carries its own credentials, so CSRF does not apply.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(docs).permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/customer/add-customer").permitAll()
                        .requestMatchers(customer).hasAuthority("CUSTOMER")
                        .requestMatchers("/api/v1/employee/get").hasAuthority("EMPLOYEE")
                        .requestMatchers(staff).hasAnyAuthority("EMPLOYEE", "ADMIN")
                        .requestMatchers(admin).hasAuthority("ADMIN")
                        // A new endpoint stays closed until someone decides who may use it.
                        .anyRequest().denyAll()
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}
