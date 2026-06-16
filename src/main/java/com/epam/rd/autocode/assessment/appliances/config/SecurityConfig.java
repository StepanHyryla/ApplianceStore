package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.security.CustomSuccessHandler;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configurers.userdetails.DaoAuthenticationConfigurer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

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
                        .requestMatchers("/h2-console/**", "/css/**", "/js/**", "/images/**", "/login").permitAll()

                        .requestMatchers(HttpMethod.GET,"/appliances").permitAll()

                        .requestMatchers("/appliances/add", "/appliances/edit/**", "/appliances/delete/**").hasRole("EMPLOYEE")

                        .requestMatchers("/manufacturers/**").hasRole("EMPLOYEE")

                        .requestMatchers( "/clients/**", "/employees/**").hasRole("EMPLOYEE")

                        .requestMatchers("/orders/**").hasAnyRole("CLIENT", "EMPLOYEE"
                        )
                        .anyRequest().authenticated()
                ).formLogin(form -> form.loginPage("/login")
                        .successHandler(customSuccessHandler)
                        .permitAll()
                ).logout(logout ->  logout.permitAll()
                );
        return http.build();
    }
}
