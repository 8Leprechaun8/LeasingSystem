package ru.bell.security.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import ru.bell.security.filter.AuthenticationLoggingFilter;
import ru.bell.security.form.FormAuthenticationSuccessHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final AuthenticationProvider authenticationProvider;
    private final FormAuthenticationSuccessHandler formAuthenticationSuccessHandler;
    private final AuthenticationLoggingFilter authenticationLoggingFilter;

    @Autowired
    public SecurityConfig(AuthenticationProvider authenticationProvider,
                          FormAuthenticationSuccessHandler formAuthenticationSuccessHandler,
                          AuthenticationLoggingFilter authenticationLoggingFilter) {
        this.authenticationProvider = authenticationProvider;
        this.formAuthenticationSuccessHandler = formAuthenticationSuccessHandler;
        this.authenticationLoggingFilter = authenticationLoggingFilter;
    }

    @Bean
    public SecurityFilterChain configure(HttpSecurity httpSecurity) throws Exception {

        httpSecurity.csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/users/signup", "/api/users/**")
        );

        httpSecurity.authenticationProvider(authenticationProvider);

        httpSecurity.authorizeHttpRequests(c -> c
                .requestMatchers(
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/swagger-resources/**",
                        "/api-docs/swagger-config",
                        "/api-docs/**").permitAll()
                .requestMatchers("/api/users/signup").permitAll()
                .requestMatchers(
                        "/api/cars/**",
                        "/api/clients/**",
                        "/api/contracts/**",
                        "/api/payments/**").authenticated()
                .anyRequest().denyAll()
        );

        httpSecurity.formLogin(c -> c.successHandler(formAuthenticationSuccessHandler));

//        httpSecurity.httpBasic(Customizer.withDefaults());

        httpSecurity.csrf(c -> c.disable());

        httpSecurity.addFilterAfter(authenticationLoggingFilter, BasicAuthenticationFilter.class);

        return httpSecurity.build();
    }
}
