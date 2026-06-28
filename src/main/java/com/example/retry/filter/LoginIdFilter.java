package com.example.retry.filter;

import com.example.retry.context.RequestContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class LoginIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String loginId = request.getHeader("x-login-id");
        if (loginId != null) {
            RequestContext.setLoginId(loginId);
            MDC.put("loginId", loginId);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            RequestContext.clear();
            MDC.remove("loginId");
        }
    }
}
