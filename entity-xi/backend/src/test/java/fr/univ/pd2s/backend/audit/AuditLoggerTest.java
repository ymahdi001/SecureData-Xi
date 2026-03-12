package fr.univ.pd2s.backend.audit;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

class AuditLoggerTest {

  private AuditLogger auditLogger;
  private ListAppender<ILoggingEvent> listAppender;
  private Logger auditLoggerLogger;

  @BeforeEach
  void setUp() {
    auditLogger = new AuditLogger();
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

  // logDeposit

  @Test
  void logDeposit_shouldEmitOneInfoEvent() {
    auditLogger.logDeposit("alice", "TAG_A", 5, 0, 100L);
    assertThat(listAppender.list).hasSize(1);
    assertThat(listAppender.list.get(0).getLevel()).isEqualTo(Level.INFO);
  }

  @Test
  void logDeposit_shouldContainAuditMarkerAndMetadata() {
    auditLogger.logDeposit("alice", "TAG_A", 3, 1, 250L);
    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]");
    assertThat(message).contains("who=alice");
    assertThat(message).contains("tag=TAG_A");
    assertThat(message).contains("validRecords=3");
    assertThat(message).contains("invalidRecords=1");
    assertThat(message).contains("durationMs=250");
  }

  @Test
  void logDeposit_shouldNeverContainPlainTextPayload() {
    auditLogger.logDeposit("alice", "TAG_A", 1, 0, 50L);
    String message = listAppender.list.get(0).getFormattedMessage();
    // Ensure no personal data leaks into the log line
    assertThat(message)
        .doesNotContain("firstname")
        .doesNotContain("lastname")
        .doesNotContain("email");
  }

  // logDeletion

  @Test
  void logDeletion_shouldEmitOneInfoEvent() {
    auditLogger.logDeletion("bob", "TAG_B", 10L);
    assertThat(listAppender.list).hasSize(1);
    assertThat(listAppender.list.get(0).getLevel()).isEqualTo(Level.INFO);
  }

  @Test
  void logDeletion_shouldContainAuditMarkerAndMetadata() {
    auditLogger.logDeletion("bob", "TAG_B", 10L);
    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]");
    assertThat(message).contains("who=bob");
    assertThat(message).contains("tag=TAG_B");
    assertThat(message).contains("deletedCount=10");
  }

  @Test
  void logDeletion_shouldWorkWithZeroDeletedCount() {
    auditLogger.logDeletion("bob", "TAG_MISSING", 0L);
    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]").contains("deletedCount=0");
  }

  // logFetch

  @Test
  void logFetch_shouldEmitOneInfoEvent() {
    auditLogger.logFetch("10.0.0.1", "/fetch", Map.of("fn_ln", "a1b2c3"));
    assertThat(listAppender.list).hasSize(1);
    assertThat(listAppender.list.get(0).getLevel()).isEqualTo(Level.INFO);
  }

  @Test
  void logFetch_shouldContainAuditMarkerAndHashedIndexes() {
    auditLogger.logFetch("10.0.0.1", "/fetch", Map.of("fn_ln", "a1b2c3d4"));
    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]");
    assertThat(message).contains("who=10.0.0.1");
    assertThat(message).contains("endpoint=/fetch");
    assertThat(message).contains("hashes=");
  }

  @Test
  void logFetch_shouldNeverContainPlainTextData() {
    // Hash values are passed in — ensure no plaintext personal data appears
    auditLogger.logFetch("10.0.0.1", "/fetch", Map.of("fn_ln", "a1b2c3d4"));
    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).doesNotContain("Alice").doesNotContain("Smith");
  }

  // --- logRequest ---

  @Test
  void logRequest_shouldEmitOneInfoEventWithMethodAndEndpoint() {
    auditLogger.logRequest("charlie", "POST", "/deposit");
    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message).contains("[AUDIT]").contains("method=POST").contains("endpoint=/deposit");
  }

  // --- logWithTrace ---

  @Test
  void logWithTrace_shouldIncludeTraceIdInFormattedMessage() {
    auditLogger.logWithTrace("admin", "DELETE", "/data/TAG_X", "trace-uuid-9999");
    String message = listAppender.list.get(0).getFormattedMessage();
    assertThat(message)
        .contains("[AUDIT]")
        .contains("traceId=trace-uuid-9999")
        .contains("who=admin");
  }

  @Test
  void logWithTrace_shouldClearMdcAfterLogging() {
    auditLogger.logWithTrace("admin", "DELETE", "/data/TAG_X", "trace-abc");
    assertThat(MDC.getCopyOfContextMap()).isNullOrEmpty();
  }
}
