package io.github.yufanfan29.ripple.content;

import java.nio.file.Path;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

/** Points the content service's token settings at the key files of {@link TestTokenKeys}. */
@TestConfiguration(proxyBeanMethods = false)
class TestTokenKeysConfiguration {

  @Bean
  DynamicPropertyRegistrar tokenKeyFiles() {
    return registry -> {
      registry.add(
          "content.tokens.private-key-path", () -> relative(TestTokenKeys.files().privateKey()));
      registry.add(
          "content.tokens.public-key-path", () -> relative(TestTokenKeys.files().publicKey()));
    };
  }

  /**
   * The path from the working directory to the file. The defaults in application.yaml are relative
   * too, such as {@code ../../.data/jwt/private.pem}, so the tests use relative paths in the same
   * way.
   */
  private static String relative(Path file) {
    return Path.of("").toAbsolutePath().relativize(file).toString();
  }
}
