package fr.pd2s.backend.model;

import jakarta.validation.constraints.NotBlank;

/* Represents a single Xi node that this hub can request data from. */
public record Xi(@NotBlank String url, String alias) {}
