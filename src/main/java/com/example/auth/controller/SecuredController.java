package com.example.auth.controller;

import com.example.auth.security.annotation.RequireRoles;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2")
@Slf4j
public class SecuredController {

    @GetMapping("/public")
    public String publicEndpoint() {
        return "Anyone can access this if not restricted by SecurityConfig.";
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user-only")
    public String userOnly() {
        return "Only ROLE_USER (or ROLE_ADMIN if you configure hierarchy) can access.";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin-only")
    public String adminOnly() {
        return "Only ROLE_ADMIN can access this.";
    }

//    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_ADMIN')")
    @RequireRoles({"USER"})
//    @RequireRoles({"USER", "ADMIN"})
    @GetMapping("/user-or-admin")
    public String userOrAdmin() {
        log.info("Accessed /user-or-admin endpoint");
        return "Both USER and ADMIN can access.";
    }
}