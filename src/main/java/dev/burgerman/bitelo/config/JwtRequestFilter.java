package dev.burgerman.bitelo.config;

import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.rsocket.RSocketSecurity.AuthorizePayloadsSpec.Access;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.qos.logback.core.subst.Token;
import dev.burgerman.bitelo.model.dto.ErrorResponse;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.services.AccessTokenBlackListService;
import dev.burgerman.bitelo.services.CustomUserDetailsService;
import dev.burgerman.bitelo.services.JwtTokenService;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    @Autowired
    private JwtTokenService jwtService;
    @Autowired
    private CustomUserDetailsService userDetailsService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AccessTokenBlackListService blackListService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String id = null;
        String jwtToken = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtToken = authHeader.substring(7);
            if (blackListService.isTokenBlacklisted(jwtToken)) {
                log.warn("Attempt to use blacklisted token for request to {}", request.getRequestURI());
                writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token is blacklisted", request);
                return;

            }
            try {
                id = jwtService.extractUUID(jwtToken);
            } catch (ExpiredJwtException e) {
                log.warn("JWT expired: {}", e.getMessage());
                writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token has expired", request);
                return;
            } catch (IllegalArgumentException e) {
                log.error("Invalid JWT: {}", e.getMessage());
                writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid token", request);
                return;
            } catch (Exception e) {
                log.error("JWT parsing error", e);
                writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid token", request);
                return;
            }
        }

        if (id != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(id);
            if (jwtService.validateToken(jwtToken, userDetails)) {
                var authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                log.warn("JWT validation failed for phone: {}", id);
                writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token validation failed",
                        request);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void writeErrorResponse(HttpServletResponse response, int status, String message,
            HttpServletRequest request)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");

        ErrorResponse errorResponse = new ErrorResponse(
                DomainErrorType.INVALID_TOKEN,
                message,
                request.getRequestURI(),
                getOrGenerateTraceId(request));

        String json = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(json);
    }

    private String getOrGenerateTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        return traceId != null ? traceId : UUID.randomUUID().toString();
    }
}
