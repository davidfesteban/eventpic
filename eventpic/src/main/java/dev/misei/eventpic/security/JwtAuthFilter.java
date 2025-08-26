package dev.misei.eventpic.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7).trim();
        try {
            Claims claims = jwtService.parse(token);
            String subject = claims.getSubject();
            Object rolesObj = claims.get("roles");
            Collection<SimpleGrantedAuthority> authorities = List.of().stream().map(r -> new SimpleGrantedAuthority("ROLE_USER")).collect(Collectors.toList());
            if (rolesObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> roles = (List<Object>) rolesObj;
                authorities = roles.stream()
                        .map(Object::toString)
                        .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r.toUpperCase())
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
            }

            var auth = new UsernamePasswordAuthenticationToken(subject, token, authorities);
            // Optionally attach claims for downstream handlers
            request.setAttribute("jwt.claims", claims);
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (Exception ex) {
            // Invalid token: clear context and continue (SecurityConfig will respond 401)
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
