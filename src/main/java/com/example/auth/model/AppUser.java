package com.example.auth.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Set;

@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {

    @Id
    private String id;

    private String username; // unique
    private String password; // encoded (BCrypt)
    private Set<String> roles; // e.g. ["ROLE_USER", "ROLE_ADMIN"]
}