
package com.servicehub.config;

import com.servicehub.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            JwtDecoder decoder,
            UserRepository users
    ) throws Exception {

        http
            .csrf(c -> c.disable())
            .cors(c -> {})
            .sessionManagement(s ->
                s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(a -> a
                .requestMatchers(
                    "/docs",
                    "/docs/**",
                    "/api-docs",
                    "/api-docs/**",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/actuator/health",
                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/api/v1/services",
                    "/api/v1/services/*/reviews",
                    "/api/v1/reviews/*",
                    "/api/v1/info"
                ).permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/services/*").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(o ->
                o.jwt(j ->
                    j.decoder(decoder)
                     .jwtAuthenticationConverter(jwtConverter())
                )
            );

        http.addFilterAfter(
            new ActiveUserFilter(users),
            BearerTokenAuthenticationFilter.class
        );

        return http.build();
    }

    @Bean
    JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {

        byte[] key;

        try {
            key = Base64.getDecoder().decode(secret);
        } catch (Exception e) {
            key = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }

        if (key.length < 32) {
            throw new IllegalStateException(
                "JWT_SECRET deve conter ao menos 32 bytes."
            );
        }

        return NimbusJwtDecoder
            .withSecretKey(new SecretKeySpec(key, "HmacSHA256"))
            .macAlgorithm(
                org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256
            )
            .build();
    }

    @Bean
    JwtAuthenticationConverter jwtConverter() {

        var converter = new JwtAuthenticationConverter();

        var authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${CORS_ALLOWED_ORIGINS:http://localhost:5173}")
            String origins
    ) {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            Arrays.stream(origins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList()
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type", "X-Request-Id")
        );

        configuration.setExposedHeaders(
            List.of("Location", "X-Request-Id")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    static class ActiveUserFilter extends OncePerRequestFilter {

        private final UserRepository users;

        ActiveUserFilter(UserRepository users) {
            this.users = users;
        }

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain chain
        ) throws ServletException, IOException {

            var authentication = org.springframework.security.core.context
                .SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null
                    && authentication.getPrincipal() instanceof Jwt jwt) {

                Long id = jwt.getClaim("uid");

                if (id == null
                        || users.findById(id)
                            .filter(user -> Boolean.TRUE.equals(user.getIsActive()))
                            .isEmpty()) {

                    org.springframework.security.core.context
                        .SecurityContextHolder.clearContext();

                    response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Conta inativa ou inexistente"
                    );

                    return;
                }
            }

            chain.doFilter(request, response);
        }
    }
}
