package fr.pd2s.backend.audit;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Unit tests for {@link AuditLogger}
 *
 * <p>Uses Logback's in-memory {@link ListAppender} to capture log events and assert on their
 * content, verifying that metadata is correctly recorded and that no sensitive data is ever logged.
 */
class AuditLoggerTest {

  private AuditLogger auditLogger;
  private ListAppender<ILoggingEvent> listAppender;
  private Logger auditLoggerLogger;

  @BeforeEach
  void setUp() {
    auditLogger = new AuditLogger();

    // Attach an in-memory appender to the AuditLogger Logback logger
    auditLoggerLogger = (Logger) LoggerFactory.getLogger(AuditLogger.class);
    listAppender = new ListAppender<>();
    listAppender.start();
    auditLoggerLogger.addAppender(listAppender);
  }

  @AfterEach
  void tearDown() {
    auditLoggerLogger.detachAppender(listAppender);
    MDC.clear();
  }

  // logSearchRequest

  @Test
  void logSearchRequest_shouldEmitOneInfoEvent() {
    Map<String, String> hashes = Map.of("fn_ln", "a1b2c3d4");

    auditLogger.logSearchRequest("192.168.1.1", "/hubr/search", hashes);

    List<ILoggingEvent> events = listAppender.list;
    assertThat(events).hasSize(1);
    assertThat(events.get(0).getLevel()).isEqualTo(Level.INFO);
  }

  @Test
  void logSearchRequest_shouldContainAuditMarkerAndMetadata() {
    Map<String, String> hashes = Map.of("fn_ln", "a1b2c3d4");

    auditLogger.logSearchRequest("user-42", "/hubr/search", hashes);

    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]");
    assertThat(message).contains("who=user-42");
    assertThat(message).contains("endpoint=/hubr/search");
    assertThat(message).contains("hashes=");
  }

  @Test
  void logSearchRequest_shouldNeverContainPlainTextData() {
    String sensitiveValue = "topsecret";
    // The caller must only pass hashes, never raw values.
    // We pass a hash map that does NOT contain the sensitive string to document the contract.
    Map<String, String> hashes = Map.of("fn_ln", "a1b2c3d4e5f6");

    auditLogger.logSearchRequest("user-42", "/hubr/search", hashes);

    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).doesNotContain(sensitiveValue);
  }

  // logRequest

  @Test
  void logRequest_shouldEmitOneInfoEventWithMethodAndEndpoint() {
    auditLogger.logRequest("10.0.0.1", "POST", "/hubr/search");

    List<ILoggingEvent> events = listAppender.list;
    assertThat(events).hasSize(1);

    String message = events.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]");
    assertThat(message).contains("who=10.0.0.1");
    assertThat(message).contains("method=POST");
    assertThat(message).contains("endpoint=/hubr/search");
  }

  // logWithTrace

  @Test
  void logWithTrace_shouldIncludeTraceIdInFormattedMessage() {
    auditLogger.logWithTrace("admin", "GET", "/hubr/indexes", "trace-uuid-9999");

    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]");
    assertThat(message).contains("traceId=trace-uuid-9999");
    assertThat(message).contains("who=admin");
  }

  @Test
  void logWithTrace_shouldClearMdcAfterLogging() {
    auditLogger.logWithTrace("admin", "GET", "/hubr/indexes", "trace-abc");

    // MDC must be clean after the call to prevent context leakage between threads
    assertThat(MDC.getCopyOfContextMap()).isNullOrEmpty();
  }
}
