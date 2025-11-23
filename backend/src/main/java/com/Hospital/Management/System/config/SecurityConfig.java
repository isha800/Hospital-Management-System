package com.Hospital.Management.System.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ✅ Disable CSRF for REST APIs
            .csrf(csrf -> csrf.disable())

            // ✅ Enable CORS (important for Angular calls)
            .cors(Customizer.withDefaults())

            // ✅ Permit all your project endpoints
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                	"/api/doctor/**",
                    "/api/user/**",
                    "/api/patients/**",
                    "/api/patient/**",
                    "/api/doctors/**",
                    "/api/dashboard/**",
                    "/api/auth/**",
                    "/api/appointments/**",
                    "/api/admin/**",
                    "/api/ai/**",
                    "/api/notifications/**",
                    "/api/analytics",
                    "/api/ai/forecast"
                ).permitAll()
                // ✅ Allow everything else temporarily (so no 401)
                .anyRequest().permitAll()
            )

            // ❌ Remove httpBasic() (you are not using username/password auth)
            .httpBasic(httpBasic -> {})

            // ✅ Optional: Disable session creation completely (stateless REST)
            .sessionManagement(session -> session.disable());

        return http.build();
    }
}
