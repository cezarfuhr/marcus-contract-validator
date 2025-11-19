package com.openfinance.gateway.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(1) // Executar primeiro para garantir que o trace ID esteja disponível
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            // Obter ou gerar trace ID
            String traceId = request.getHeader(TRACE_ID_HEADER);
            if (traceId == null || traceId.isEmpty()) {
                traceId = UUID.randomUUID().toString();
            }

            // Adicionar ao MDC para logging
            MDC.put(TRACE_ID_MDC_KEY, traceId);

            // Adicionar ao response header
            response.setHeader(TRACE_ID_HEADER, traceId);

            log.debug("Request received with trace ID: {}", traceId);

            filterChain.doFilter(request, response);

        } finally {
            // Limpar MDC
            MDC.remove(TRACE_ID_MDC_KEY);
        }
    }
}
