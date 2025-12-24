//package com.maxfit.maxfit.config;
//
//
//import com.maxfit.maxfit.auth.JwtAuthenticationFilter;
//import com.maxfit.maxfit.auth.JwtUtils;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//@EnableMethodSecurity(prePostEnabled = true) // enables @PreAuthorize
//public class SecurityConfig {
//
//    private final JwtUtils jwtUtils;
//
//    public SecurityConfig(JwtUtils jwtUtils) {
//        this.jwtUtils = jwtUtils;
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(jwtUtils);
//
//        http
//                .csrf(csrf -> csrf.disable()) // APIs typically disable CSRF; re-evaluate if using cookies
//                .cors(Customizer.withDefaults())
//                .authorizeHttpRequests(auth -> auth
//                        // public API endpoints
//                        .requestMatchers("/api/auth/**").permitAll()
//                        // static resources if any
//                        .requestMatchers("/public/**", "/images/**", "/css/**", "/js/**").permitAll()
//                        // actuator (only if you enabled exposure)
//                        .requestMatchers("/actuator/**").permitAll()
//                        .requestMatchers(HttpMethod.GET, "/api/products/**").authenticated()
//
//
//
//
//                        .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
//                        .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
//                        .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
//                        // everything else requires authentication
//                        .anyRequest().authenticated()
//                )
//                // Add the JWT filter before the UsernamePasswordAuthenticationFilter
//                .addFilterBefore(jwtFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
//
//        return http.build();
//    }


//}

package com.maxfit.maxfit.config;

import com.maxfit.maxfit.auth.JwtAuthenticationFilter;
import com.maxfit.maxfit.auth.JwtUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtUtils jwtUtils;

    public SecurityConfig(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})   // allow CORS, but don’t enforce auth
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()   // 🔥 EVERYTHING OPEN
                );

        return http.build();
    }
}

