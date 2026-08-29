package com.barberia.model.enums;

public enum Role {
    BARBERO,
    ADMIN;

    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
