package io.github.yufanfan29.ripple.content.id;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** Checks the Spring wiring only, so it runs without MySQL. */
class IdConfigurationTests {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner().withUserConfiguration(IdConfiguration.class);

  @Test
  void generatorUsesTheConfiguredWorkerId() {
    contextRunner
        .withPropertyValues("content.worker-id=7")
        .run(
            context -> {
              assertThat(context).hasSingleBean(IdGenerator.class);
              long id = context.getBean(IdGenerator.class).nextId();
              assertThat((id >>> 12) & 1_023).isEqualTo(7);
            });
  }

  @Test
  void serviceFailsToStartWithAWorkerIdOutOfRange() {
    contextRunner
        .withPropertyValues("content.worker-id=1024")
        .run(context -> assertThat(context).hasFailed());
  }
}
