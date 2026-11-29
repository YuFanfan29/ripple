package io.github.yufanfan29.ripple.content;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

/** Runs MySQL in a container and points the content service's data source at it. */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

  @Bean
  @ServiceConnection
  MySQLContainer mysql() {
    // The same image as deploy/compose.yaml.
    return new MySQLContainer("mysql:8.4");
  }
}
