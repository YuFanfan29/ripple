package io.github.yufanfan29.ripple.content.api;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;
import java.util.TimeZone;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** JSON settings that the API needs and Spring Boot does not set by default. */
@Configuration(proxyBeanMethods = false)
class JsonConfiguration {

  /**
   * Writes every {@link Instant} in UTC with exactly three fraction digits, such as {@code
   * 2026-11-25T09:30:00.120Z}, as the conventions require. By default, Jackson writes as many
   * digits as the instant has, so a time read from a {@code DATETIME(6)} column would show
   * microseconds.
   */
  @Bean
  JsonMapperBuilderCustomizer instantsWithMilliseconds() {
    JsonFormat.Value format =
        JsonFormat.Value.forPattern("uuuu-MM-dd'T'HH:mm:ss.SSSX")
            .withTimeZone(TimeZone.getTimeZone("UTC"));
    return builder ->
        builder.withConfigOverride(Instant.class, override -> override.setFormat(format));
  }
}
