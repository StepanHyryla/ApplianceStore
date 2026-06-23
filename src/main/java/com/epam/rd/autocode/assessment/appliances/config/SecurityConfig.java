package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.security.CustomSuccessHandler;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.access.AccessDeniedException;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomSuccessHandler customSuccessHandler;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frameOptionsConfig -> frameOptionsConfig.disable()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/h2-console/**", "/css/**", "/js/**", "/images/**", "/login", "/login/**").permitAll()

                        .requestMatchers("/register", "/register/**").permitAll()

                        .requestMatchers("/manufacturers", "/manufacturers/**").permitAll()

                        .requestMatchers("/clients/edit", "/clients/edit/**", "/clients/delete", "/clients/delete/**").hasAnyRole("CLIENT", "EMPLOYEE")

                        .requestMatchers(HttpMethod.GET, "/", "/appliances", "/appliances/**").permitAll()

                        .requestMatchers("/appliances/add", "/appliances/add/**", "/appliances/edit/**", "/appliances/delete/**").hasRole("EMPLOYEE")

                        .requestMatchers("/manufacturers/add", "/manufacturers/add/**").hasRole("EMPLOYEE")

                        .requestMatchers( "/clients/**", "/employees/**").hasRole("EMPLOYEE")

                        .requestMatchers("/orders/*/approved", "/orders/*/unapproved").hasRole("EMPLOYEE")

                        .requestMatchers("/orders/**").hasAnyRole("CLIENT", "EMPLOYEE")
                        .anyRequest().authenticated()
                ).formLogin(form -> form.loginPage("/login")
                        .successHandler(customSuccessHandler)
                        .permitAll()
                ).logout(logout ->  logout
                        .logoutSuccessUrl("/appliances")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll());
        return http.build();
    }
}
