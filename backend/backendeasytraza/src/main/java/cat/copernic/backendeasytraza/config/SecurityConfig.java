package cat.copernic.backendeasytraza.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import cat.copernic.backendeasytraza.security.CustomAuthFailureHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/password/oblidat-contrasenya",
                                "/password/solicitar-contrasenya",
                                "/password/verificar",
                                "/password/novaContrasenya",
                                "/rest/**")
                        .permitAll()
                        .requestMatchers(
                                "/usuaris/**",
                                "/proveidors/**",
                                "/materies/**",
                                "/productes/**",
                                "/clients/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                "/albarans-proveidor/**",
                                "/albarans-client/**",
                                "/informes/**",
                                "/lots/**",
                                "/perfil/**",
                                "/tracabilitat/**")
                        .hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .invalidSessionUrl("/login?expired")
                        .maximumSessions(1)
                        .expiredUrl("/login?expired"))
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/lots", true)
                        .failureUrl("/login?error")
                        .failureHandler(new CustomAuthFailureHandler())
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .exceptionHandling(ex -> ex
                .accessDeniedHandler((request, response, accessDeniedException) -> {

                        // API → JSON
                        if (request.getHeader("Accept") != null &&
                        request.getHeader("Accept").contains("application/json")) {

                        response.setStatus(HttpStatus.FORBIDDEN.value());
                        response.setContentType("application/json");
                        response.getWriter().write("{\"error\":\"error.forbidden.access\"}");
                        return;
                        }

                        // HTML → Thymeleaf
                        request.setAttribute("errorMessage", "error.forbidden.access");
                        request.getRequestDispatcher("/error/403").forward(request, response);
                })
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
