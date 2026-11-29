package io.github.yufanfan29.ripple.content.account;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/** A unit test: real bcrypt, but no database. */
class PasswordCheckerTests {

  private static final Instant CREATED_AT = Instant.parse("2026-11-29T09:00:00Z");

  private final RecordingPasswordEncoder encoder = new RecordingPasswordEncoder();
  private final PasswordChecker checker = new PasswordChecker(encoder);
  private final Account alice =
      new Account(1, "alice", encoder.encode("right password"), CREATED_AT, CREATED_AT);

  @Test
  void rightPasswordMatches() {
    assertThat(checker.matches(Optional.of(alice), "right password")).isTrue();
  }

  @Test
  void wrongPasswordDoesNotMatch() {
    assertThat(checker.matches(Optional.of(alice), "wrong password")).isFalse();
  }

  @Test
  void noAccountNeverMatches() {
    assertThat(checker.matches(Optional.empty(), "right password")).isFalse();
  }

  @Test
  void noAccountStillCostsOneBcryptCheck() {
    encoder.checkedHashes.clear();

    checker.matches(Optional.empty(), "any password");

    assertThat(encoder.checkedHashes).singleElement().asString().startsWith("{bcrypt}");
  }

  /** The service's real encoder, which also records every hash it checks a password against. */
  private static final class RecordingPasswordEncoder implements PasswordEncoder {

    private final PasswordEncoder delegate =
        PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private final List<String> checkedHashes = new ArrayList<>();

    @Override
    public String encode(CharSequence rawPassword) {
      return delegate.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
      checkedHashes.add(encodedPassword);
      return delegate.matches(rawPassword, encodedPassword);
    }
  }
}
