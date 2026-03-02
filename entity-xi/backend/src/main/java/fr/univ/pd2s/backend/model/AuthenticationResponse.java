package fr.univ.pd2s.backend.model;

/** DTO sent back after successful authentication. */
public record AuthenticationResponse(String token) {}
