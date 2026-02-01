package com.soenas.aircraft.inspection.dto;

import jakarta.validation.constraints.NotBlank;
import com.soenas.aircraft.inspection.model.Role;
import org.antlr.v4.runtime.misc.NotNull;

public class UserForm {

    private Long id;

    @NotBlank
    private String username;

    // en EDIT puede venir vacío (no cambia password)
    private String password;

    @NotNull
    private Role role;

    private boolean enabled = true;

    //GETTER Y SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
