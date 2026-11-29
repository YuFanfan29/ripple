package io.github.yufanfan29.ripple.content.account;

import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Checks a password against an account's hash, and takes about as long when there is no account.
 *
 * <p>bcrypt is slow on purpose. If an unknown username skipped it, the answer would come much
 * sooner than for a wrong password, and anyone could time the answers to find out which usernames
 * exist. So for an unknown username, the checker compares the password with a dummy hash instead.
 */
final class PasswordChecker {

  private final PasswordEncoder encoder;
  private final String dummyHash;

  PasswordChecker(PasswordEncoder encoder) {
    this.encoder = encoder;
    // A real hash of a random password, so checking it costs as much as a real check.
    this.dummyHash = encoder.encode(UUID.randomUUID().toString());
  }

  boolean matches(Optional<Account> account, String password) {
    String hash = account.map(Account::passwordHash).orElse(dummyHash);
    boolean matches = encoder.matches(password, hash);
    return account.isPresent() && matches;
  }
}
