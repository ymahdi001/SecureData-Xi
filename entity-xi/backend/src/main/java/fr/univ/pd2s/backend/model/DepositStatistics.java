package fr.univ.pd2s.backend.model;

/**
 * Statistics about a deposit operation.
 *
 * @param validCount number of records successfully processed
 * @param invalidCount number of records that failed to process
 * @param durationMs time taken in milliseconds to complete the deposit
 */
public record DepositStatistics(int validCount, int invalidCount, long durationMs) {}
