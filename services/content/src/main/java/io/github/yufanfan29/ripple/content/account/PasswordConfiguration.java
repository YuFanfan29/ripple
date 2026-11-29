package io.github.yufanfan29.ripple.content.account;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration(proxyBeanMethods = false)
class PasswordConfiguration {

  /**
   * Hashes new passwords with bcrypt. Each stored hash starts with the name of its algorithm, such
   * as {@code {bcrypt}}, so that the service can move to a stronger algorithm later and still check
   * the old hashes.
   */
  @Bean
  PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }
}
