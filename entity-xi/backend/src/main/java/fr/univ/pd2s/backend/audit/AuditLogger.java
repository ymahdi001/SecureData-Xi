package fr.univ.pd2s.backend.audit;

import java.time.Instant;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * Centralized audit logger for security traceability on Entity-XI.
 *
 * <p>Logs only request metadata (who, when, which endpoint, which tag). Never logs plaintext
 * personal data.
 */
@Slf4j
@Component
public class AuditLogger {

  private static final String AUDIT_MARKER = "[AUDIT]";

  /**
   * Log a deposit operation: user stored a batch of encrypted records.
   *
   * @param username authenticated user who triggered the deposit
   * @param tag data tag for the deposited batch
   * @param validCount number of records successfully processed
   * @param invalidCount number of records that failed to process
   * @param durationMs time taken in milliseconds to complete the deposit
   */
  public void logDeposit(
      String username, String tag, int validCount, int invalidCount, long durationMs) {
    log.info(
        "{} deposit | who={} | when={} | tag={} | validRecords={} | invalidRecords={} | durationMs={}",
        AUDIT_MARKER,
        username,
        Instant.now(),
        tag,
        validCount,
        invalidCount,
        durationMs);
  }

  /**
   * Log a deletion operation: user physically removed records by tag.
   *
   * @param username authenticated user who triggered the deletion
   * @param tag data tag that was deleted
   * @param deletedCount number of documents removed from the store
   */
  public void logDeletion(String username, String tag, long deletedCount) {
    log.info(
        "{} deletion | who={} | when={} | tag={} | deletedCount={}",
        AUDIT_MARKER,
        username,
        Instant.now(),
        tag,
        deletedCount);
  }

  /**
   * Log a fetch request: Hub-R retrieved encrypted records using hashed indexes. Only hashed index
   * keys/values are recorded — never plaintext data.
   *
   * @param callerIp IP address of the Hub-R node that issued the request
   * @param endpoint request URI
   * @param indexHashes map of hashed index keys → hashed values
   */
  public void logFetch(String callerIp, String endpoint, Map<String, String> indexHashes) {
    log.info(
        "{} fetch | who={} | when={} | endpoint={} | hashes={}",
        AUDIT_MARKER,
        callerIp,
        Instant.now(),
        endpoint,
        indexHashes);
  }

  /**
   * Generic request audit log.
   *
   * @param who user identifier (username or IP)
   * @param method HTTP method
   * @param endpoint request URI
   */
  public void logRequest(String who, String method, String endpoint) {
    log.info(
        "{} request | who={} | when={} | method={} | endpoint={}",
        AUDIT_MARKER,
        who,
        Instant.now(),
        method,
        endpoint);
  }

  /**
   * Request audit log with an explicit trace ID written to MDC for structured logging. MDC is
   * always cleared in a {@code finally} block to prevent thread-local leakage.
   *
   * @param who user identifier
   * @param method HTTP method
   * @param endpoint request URI
   * @param traceId correlation / trace identifier
   */
  public void logWithTrace(String who, String method, String endpoint, String traceId) {
    MDC.put("traceId", traceId);
    MDC.put("who", who);
    try {
      log.info(
          "{} traced-request | who={} | when={} | method={} | endpoint={} | traceId={}",
          AUDIT_MARKER,
          who,
          Instant.now(),
          method,
          endpoint,
          traceId);
    } finally {
      MDC.clear();
    }
  }
}
