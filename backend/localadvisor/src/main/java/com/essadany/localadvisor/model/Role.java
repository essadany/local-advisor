package com.essadany.localadvisor.model;

public enum Role {
    USER, ADMIN;

    public String authority() {
        return "ROLE_" + this.name();
    }
}
