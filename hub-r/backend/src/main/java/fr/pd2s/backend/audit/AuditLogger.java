package fr.pd2s.backend.audit;

import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * Centralized audit logger for security traceability.
 *
 * <p>Logs only request metadata (who, when, which endpoint, which hashes).
 */
@Slf4j
@Component
public class AuditLogger {

  private static final String AUDIT_MARKER = "[AUDIT]";

  /**
   * Logs an audit entry for a search request.
   *
   * @param who identifier of the requester (IP address, username, …)
   * @param endpoint the HTTP endpoint that was called
   * @param indexHashes the composite hased indexes sent to Xi nodes – never plain-text values
   */
  public void logSearchRequest(String who, String endpoint, Object indexHashes) {
    log.info(
        "{} search | who={} | when={} | endpoint={} | hashes={}",
        AUDIT_MARKER,
        who,
        Instant.now(),
        endpoint,
        indexHashes);
  }

  /**
   * Logs a generic incoming request (method + endpoint).
   *
   * @param who identifier of the requester
   * @param method HTTP method (GET, POST, …)
   * @param endpoint the requested URI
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
   * Logs a request enriched with a unique trace identifier using MDC.
   *
   * <p>MDC context is always cleared in the {@code finally} block to prevent leakage across
   * threads.
   *
   * @param who identifier of the requester
   * @param method HTTP method
   * @param endpoint the requested URI
   * @param traceId unique identifier for the request (e.g. a UUID)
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
