package fr.univ.pd2s.backend.model;

public record EncryptionResult(String encryptedPayload, String encryptedKs, String iv) {}
