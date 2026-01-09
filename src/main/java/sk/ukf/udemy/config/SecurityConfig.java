package sk.ukf.udemy.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private CustomAuthenticationSuccessHandler successHandler;


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                        "/",
                        "/pizza",
                        "/pizza/**",
                        "/tag/**",
                        "/auth/**",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/uploads/**",
                        "/webjars/**"
                ).permitAll()

                                // ===== ADMIN / ROLES =====
                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                .requestMatchers("/cook/**").hasRole("COOK")
                                .requestMatchers("/courier/**").hasRole("COURIER")

                                // ===== EDIT OBJEDNÁVKY (CUSTOMER + ADMIN) =====
                                .requestMatchers("/orders/*/edit").hasAnyRole("CUSTOMER", "ADMIN")

                                // ===== OBJEDNÁVKY =====
                                .requestMatchers("/orders/**").hasAnyRole("CUSTOMER", "ADMIN")

                                // ===== OSTATNÉ =====
                                .requestMatchers("/cart/**").hasRole("CUSTOMER")
                                .requestMatchers("/account/**").hasAnyRole("CUSTOMER", "ADMIN","COOK", "COURIER")

                                .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/log-in")
                        .successHandler(successHandler)
                        .failureUrl("/auth/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/auth/login?logout=true")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/auth/error")
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder amb =
                http.getSharedObject(AuthenticationManagerBuilder.class);

        amb.userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());

        return amb.build();
    }
}
