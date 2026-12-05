package com.incidentmanagement.app.common.filter;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class GlobalLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws IOException, ServletException {

        String correlationId = UUID.randomUUID().toString();

        MDC.put("correlationId", correlationId);

        long startTime = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            int status = response.getStatus();
            String query = request.getQueryString() != null ? "?" + request.getQueryString() : "";

            if (status >= 500) {
                log.error("HTTP {} {}{} | status={} | duration={}ms | ip={}",
                        request.getMethod(), request.getRequestURI(), query, status, durationMs,
                        request.getRemoteAddr());
            } else if (status >= 400) {
                log.warn("HTTP {} {}{} | status={} | duration={}ms | ip={}",
                        request.getMethod(), request.getRequestURI(), query, status, durationMs,
                        request.getRemoteAddr());
            } else {
                log.info("HTTP {} {}{} | status={} | duration={}ms | ip={}",
                        request.getMethod(), request.getRequestURI(), query, status, durationMs,
                        request.getRemoteAddr());
            }

            MDC.clear();

        }

    }

}
