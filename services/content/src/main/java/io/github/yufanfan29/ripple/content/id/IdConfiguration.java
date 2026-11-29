package io.github.yufanfan29.ripple.content.id;

import java.time.InstantSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Creates the service's one {@link IdGenerator}. The generator itself is plain Java, so its tests
 * need no Spring.
 */
@Configuration(proxyBeanMethods = false)
class IdConfiguration {

  @Bean
  IdGenerator idGenerator(@Value("${content.worker-id}") long workerId) {
    return new IdGenerator(workerId, InstantSource.system());
  }
}
