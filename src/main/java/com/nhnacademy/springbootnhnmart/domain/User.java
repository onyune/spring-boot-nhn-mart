package com.nhnacademy.springbootnhnmart.domain;

import com.nhnacademy.springbootnhnmart.domain.enums.Role;

public record User(
        String id,
        String password,
        String name,
        Role role
) {
    public boolean isCsAdmin(){
        return Role.CS_ADMIN.equals(this.role);
    }
}
