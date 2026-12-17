package com.clinic.clinic.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(JwtService jwtService,
                          CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    // سلسلة الـ API: JWT من غير جلسة
    @Bean
    @Order(1)
    public SecurityFilterChain apiChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // مفتوح للكل
                .requestMatchers("/api/auth/**").permitAll()

                // قراءة الأطباء والتخصصات لأي مسجّل دخول
                .requestMatchers(HttpMethod.GET,
                        "/api/doctors", "/api/doctors/**",
                        "/api/specializations", "/api/specializations/**").authenticated()

                // باقي عمليات الأطباء والتخصصات والمستخدمين والمرضى: للمدير بس
                .requestMatchers("/api/doctors/**", "/api/specializations/**",
                        "/api/users/**", "/api/patients/**").hasRole("ADMIN")

                // المواعيد
                .requestMatchers(HttpMethod.GET,
                        "/api/appointments", "/api/appointments/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/appointments")
                        .hasAnyRole("PATIENT", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/appointments/*")
                        .hasAnyRole("PATIENT", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/appointments/*/confirm")
                        .hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/appointments/*/cancel")
                        .authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/appointments/*")
                        .hasRole("ADMIN")

                // أي حاجة تانية ممنوعة
                .anyRequest().denyAll())
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .addFilterBefore(
                new JwtAuthenticationFilter(jwtService, userDetailsService),
                UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // سلسلة الصفحات: تسجيل دخول بنموذج وجلسة
    @Bean
    @Order(2)
    public SecurityFilterChain webChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/register", "/error").permitAll()

                .requestMatchers("/users/**", "/specializations/**",
                        "/doctors/**", "/patients/**").hasRole("ADMIN")

                .requestMatchers("/appointments/add", "/appointments/save",
                        "/appointments/edit/**", "/appointments/update/**")
                        .hasAnyRole("PATIENT", "ADMIN")
                .requestMatchers("/appointments/confirm/**")
                        .hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers("/appointments/delete/**").hasRole("ADMIN")

                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/appointments", true)
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }
}