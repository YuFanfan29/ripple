package io.github.yufanfan29.ripple.content;

import java.time.InstantSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The clock that the service reads the current time from. Classes take an {@link InstantSource}
 * instead of calling {@code Instant.now()}, so that a test can give them a clock it controls.
 */
@Configuration(proxyBeanMethods = false)
class ClockConfiguration {

  @Bean
  InstantSource clock() {
    return InstantSource.system();
  }
}
