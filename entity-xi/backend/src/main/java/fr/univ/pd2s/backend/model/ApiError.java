package fr.univ.pd2s.backend.model;

import java.time.Instant;

/** Standard API error response. */
public record ApiError(
    Instant timestamp, int status, String error, String message, String path, String traceId) {}
