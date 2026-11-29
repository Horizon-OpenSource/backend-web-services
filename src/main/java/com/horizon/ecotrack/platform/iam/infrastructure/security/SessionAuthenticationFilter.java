package com.horizon.ecotrack.platform.iam.infrastructure.security;

import com.horizon.ecotrack.platform.iam.application.internal.services.SessionService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class SessionAuthenticationFilter
        extends OncePerRequestFilter {

    private final SessionService sessions;

    public SessionAuthenticationFilter(
            SessionService sessions
    ) {
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        String authorization =
                request.getHeader("Authorization");

        if (authorization != null
                && authorization.startsWith("Bearer ")
                && SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

            String token = authorization.substring(7);

            sessions.authenticate(token)
                    .ifPresent(account -> {

                        String role =
                                account.role() == null
                                        ? "UNASSIGNED"
                                        : account.role().name();

                        var authentication =
                                new UsernamePasswordAuthenticationToken(
                                        account,
                                        null,
                                        List.of(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_" + role
                                                )
                                        )
                                );

                        var context =
                                SecurityContextHolder
                                        .createEmptyContext();

                        context.setAuthentication(
                                authentication
                        );

                        SecurityContextHolder.setContext(
                                context
                        );
                    });
        }

        chain.doFilter(request, response);
    }
}