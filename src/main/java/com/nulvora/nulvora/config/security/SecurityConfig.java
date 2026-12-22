
package com.nulvora.nulvora.config.security;

import com.nulvora.nulvora.config.exceptions.GlobalExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            ObjectMapper objectMapper,
            BearerTokenResolver bearerTokenResolver
    ) throws Exception {

        AuthenticationEntryPoint authenticationEntryPoint =
                (request, response, authException) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.setCharacterEncoding("UTF-8");

                    GlobalExceptionHandler.ErrorResponse error =
                            new GlobalExceptionHandler.ErrorResponse(
                                    HttpStatus.UNAUTHORIZED.value(),
                                    "AUTHENTICATION_REQUIRED",
                                    "Autenticação necessária"
                            );

                    objectMapper.writeValue(
                            response.getOutputStream(),
                            error
                    );
                };

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/category/**").permitAll()
                        .requestMatchers("/api/webhooks/stripe").permitAll()
                        .requestMatchers(
                                "/api/shipping/calculate",
                                "/api/shipping/oauth/authorize",
                                "/api/shipping/oauth/callback"
                        ).permitAll()
                        .requestMatchers(
                                "/api/shipping/oauth/authorize",
                                "/api/shipping/oauth/callback"
                        ).permitAll()
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/uploads/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2
                                .bearerTokenResolver(bearerTokenResolver)
                                .authenticationEntryPoint(authenticationEntryPoint)
                                .jwt(jwt ->
                                        jwt.jwtAuthenticationConverter(
                                                jwtAuthenticationConverter
                                        )
                                )
                );

        return http.build();
    }

    @Bean
    public BearerTokenResolver bearerTokenResolver() {
        DefaultBearerTokenResolver resolver = new DefaultBearerTokenResolver();

        PathPatternRequestMatcher.Builder matcher =
                PathPatternRequestMatcher.withDefaults();

        RequestMatcher publicRoutes = new OrRequestMatcher(
                matcher.matcher("/api/auth/**"),
                matcher.matcher("/api/category/**"),
                matcher.matcher("/api/webhooks/stripe"),
                matcher.matcher("/swagger-ui/**"),
                matcher.matcher("/swagger-ui.html"),
                matcher.matcher("/v3/api-docs/**"),
                matcher.matcher("/uploads/**")
        );

        return request -> {
            if (publicRoutes.matches(request)) {
                return null;
            }

            return resolver.resolve(request);
        };
    }
}
