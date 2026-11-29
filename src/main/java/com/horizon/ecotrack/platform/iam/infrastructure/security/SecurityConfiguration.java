package com.horizon.ecotrack.platform.iam.infrastructure.security;

import com.horizon.ecotrack.platform.iam.application.internal.services.SessionService;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SessionService sessions,
            Environment environment
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource()
                ))

                .httpBasic(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(
                                (request, response, exception) ->
                                        response.sendError(401)
                        )
                        .accessDeniedHandler(
                                (request, response, exception) ->
                                        response.sendError(403)
                        )
                )

                .authorizeHttpRequests(auth -> {

                    auth.dispatcherTypeMatchers(
                            DispatcherType.ERROR
                    ).permitAll();

                    auth.requestMatchers(
                            HttpMethod.OPTIONS,
                            "/**"
                    ).permitAll();

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/auth/sign-up",
                            "/api/v1/auth/sign-in"
                    ).permitAll();

                    if (environment.acceptsProfiles(
                            Profiles.of("org-local")
                    )) {

                        auth.requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll();
                    }

                    auth.requestMatchers(
                            "/api/v1/auth/me",
                            "/api/v1/auth/sign-out"
                    ).authenticated();

                    // Other business endpoints remain blocked
                    // until tenant and role authorization is added.
                    auth.requestMatchers(
                            "/api/v1/organizations",
                            "/api/v1/organizations/**"
                    ).access((authentication, context) -> {

                        var current = authentication.get();

                        var request = context.getRequest();

                        String path = request.getRequestURI()
                                .substring(
                                        request.getContextPath().length()
                                );

                        boolean allowed = current != null
                                && current.isAuthenticated()
                                && current.getPrincipal()
                                    instanceof com.horizon.ecotrack.platform.iam.application.internal.services.AccountView account
                                && OrganizationAccessPolicy.allows(
                                        account,
                                        request.getMethod(),
                                        path
                                );

                        return new org.springframework.security.authorization.AuthorizationDecision(
                                allowed
                        );
                    });

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/auth/forgot-password",
                            "/api/v1/auth/reset-password"
                    ).permitAll();

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/iam/invitations/accept"
                    ).authenticated();

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/iam/invitations"
                    ).hasRole("ADMIN");

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/iam/users"
                    ).hasRole("ADMIN");

                    auth.requestMatchers(
                            HttpMethod.PATCH,
                            "/api/v1/iam/users/*/role"
                    ).hasRole("ADMIN");

                    auth.anyRequest().denyAll();
                })

                .addFilterBefore(
                        new SessionAuthenticationFilter(sessions),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    private CorsConfigurationSource corsConfigurationSource() {

        var config = new CorsConfiguration();

        config.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        config.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        config.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        var source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                config
        );

        return source;
    }
}