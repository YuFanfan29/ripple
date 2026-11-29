package io.github.yufanfan29.ripple.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

/**
 * Checks the connection between the content service and MySQL. Surefire runs the tests in the
 * Asia/Tokyo time zone, so these tests fail if any time conversion uses the JVM's time zone instead
 * of UTC.
 */
@ContentServiceTest
class DatabaseTests {

  private final DatabaseCheckMapper mapper;

  DatabaseTests(DatabaseCheckMapper mapper) {
    this.mapper = mapper;
  }

  @Test
  void flywayRunsAtStartup() {
    assertThat(mapper.tableExists("flyway_schema_history")).isTrue();
  }

  @Test
  void sessionTimeZoneIsUtc() {
    assertThat(mapper.sessionTimeZone()).isEqualTo("+00:00");
  }

  @Test
  void instantsAreWrittenAsUtc() {
    Instant instant = Instant.parse("2026-11-25T09:30:00.123456Z");

    assertThat(mapper.formatAsDatetime(instant)).isEqualTo("2026-11-25 09:30:00.123456");
  }

  @Test
  void datetimesAreReadAsUtc() {
    assertThat(mapper.parseDatetime("2026-11-25 09:30:00.123456"))
        .isEqualTo(Instant.parse("2026-11-25T09:30:00.123456Z"));
  }
}
