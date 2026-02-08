package com.example.productstockservice.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

@Component
@Slf4j
public class IncomingRequestLoggingFilter extends OncePerRequestFilter {

    private static final String SERVICE_NAME = "PRODUCT-MS";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            String requestBody = new String(wrappedRequest.getContentAsByteArray(), StandardCharsets.UTF_8);
            String headers = formatHeaders(wrappedRequest.getHeaderNames(), wrappedRequest);

            log.info("""
                    [INCOMING REQUEST]
                    Service: {}
                    Method: {}
                    URL: {}
                    Headers: {}
                    Body: {}
                    Response Status: {}
                    """,
                    SERVICE_NAME,
                    wrappedRequest.getMethod(),
                    wrappedRequest.getRequestURI(),
                    headers,
                    requestBody,
                    wrappedResponse.getStatus());

            wrappedResponse.copyBodyToResponse();
        }
    }

    private String formatHeaders(Enumeration<String> headerNames, HttpServletRequest request) {
        if (headerNames == null) {
            return "{}";
        }

        return Collections.list(headerNames).stream()
                .collect(Collectors.toMap(h -> h, request::getHeader))
                .toString();
    }
}
