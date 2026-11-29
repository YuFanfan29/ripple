package io.github.yufanfan29.ripple.content;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

/**
 * Starts the whole content service on a random port, with MySQL in a container and test keys for
 * access tokens.
 *
 * <p>Spring reuses an application context for every test class with the same settings. Test classes
 * that all use this annotation share one context, so MySQL starts only once per test run.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import({TestcontainersConfiguration.class, TestTokenKeysConfiguration.class})
public @interface ContentServiceTest {}
