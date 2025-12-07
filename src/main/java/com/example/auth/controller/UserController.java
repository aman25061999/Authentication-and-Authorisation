package com.example.auth.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/me")
    public String me() {
        return "Hello USER (or ADMIN). This endpoint is for authenticated users.";
    }
}
