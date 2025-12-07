package com.example.auth.security.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRoles {
    String[] value();   // e.g. {"ADMIN"} or {"USER","ADMIN"}
}
