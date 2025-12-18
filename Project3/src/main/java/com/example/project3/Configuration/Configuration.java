package com.example.project3.Configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@org.springframework.context.annotation.Configuration
@EnableWebSecurity
public class Configuration {

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        String[] publicEndpoints = {
                "/api/v1/employee/add-employee",
                "/api/v1/customer/add-customer"
        };

        String[] employeeEndpoints = {
                "/api/v1/employee/delete/{employeeId}",
                "/api/v1/employee/get",
                "/api/v1/employee/update/{employeeId}"
        };

        String[] adminEndpoints = {
                "/api/v1/employee/get-all",
                "/api/v1/account/get-all",
                "/api/v1/customer/get-all",
                "/api/v1/account/block-account/{accountId}"
        };

        String[] customerEndpoints = {
                "/api/v1/customer/get",
                "/api/v1/customer/delete/{customerId}",
                "/api/v1/customer/update/",
                "/api/v1/account/get",
                "/api/v1/account/update/{accountId}",
                "/api/v1/account/delete/{accountId}",
                "/api/v1/account/add/{customerId}",
                "/api/v1/account/active-account/{accountId}",
                "/api/v1/account/transfer/{fromAccountId}/{toAccountId}/{funds}",
                "/api/v1/account/deposit/{accountId}/{funds}"
        };

        return http
                .csrf(csrf->csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )
                .authorizeHttpRequests(Auth -> Auth
                        .requestMatchers(publicEndpoints).permitAll()
                        .requestMatchers(employeeEndpoints).hasAuthority("EMPLOYEE")
                        .requestMatchers(customerEndpoints).hasAuthority("CUSTOMER")
                        .requestMatchers(adminEndpoints).hasAuthority("ADMIN")
                        .anyRequest().authenticated()
                )
                .logout(logout -> logout
                        .logoutUrl("/api/v1/auth/logout")
                        .deleteCookies("JSESSIONID")
                        .invalidateHttpSession(true))
                .
                httpBasic(basic -> {}).build();
    }

}
