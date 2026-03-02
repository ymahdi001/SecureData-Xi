package fr.univ.pd2s.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
    @NotBlank(message = "{user.username.notEmpty}") String username,
    @NotBlank(message = "{user.password.notEmpty}") @Size(min = 6, message = "{user.password.size}")
        String password) {}
