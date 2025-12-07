package com.example.auth.security.aspect;

import com.example.auth.security.annotation.RequireRoles;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.*;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class AuthorizationAspect {

    @Around("@annotation(com.example.auth.security.annotation.RequireRoles)")
    public Object authorize(ProceedingJoinPoint joinPoint) throws Throwable {
        // 🔹 1. Get annotation from method using JoinPoint
        log.info("AuthorizationAspect: checking roles for method {}", joinPoint.getSignature().getName());
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        RequireRoles requireRoles = method.getAnnotation(RequireRoles.class);
        if (requireRoles == null) {
            // should not happen because of pointcut, but safe guard
            return joinPoint.proceed();
        }

        String[] requiredRoles = requireRoles.value();

        // 🔹 2. Get current auth from SecurityContext (set by JwtAuthenticationFilter)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("Access denied: no authentication for method {}()", method.getName());
            throw new AccessDeniedException("Not authenticated");
        }

        // 🔹 3. Get user authorities (e.g. ROLE_ADMIN, ROLE_USER)
        Set<String> userAuthorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        log.debug("User '{}' authorities: {}", authentication.getName(), userAuthorities);

        // 🔹 4. Check if user has at least one required role
        boolean allowed = Arrays.stream(requiredRoles)
                .anyMatch(role -> {
                    // allow passing "ADMIN" -> check "ROLE_ADMIN"
                    String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
                    return userAuthorities.contains(roleWithPrefix);
                });

        if (!allowed) {
            log.warn("Access denied for user '{}' on method {}(). Required roles: {}, user authorities: {}",
                    authentication.getName(), method.getName(), Arrays.toString(requiredRoles), userAuthorities);

            throw new AccessDeniedException("Forbidden");
        }

        // 🔹 5. Proceed if allowed
        return joinPoint.proceed();
    }
}