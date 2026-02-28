package fr.pd2s.backend.model;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String error, String message) {}
