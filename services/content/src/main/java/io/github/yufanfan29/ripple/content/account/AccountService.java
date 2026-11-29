package io.github.yufanfan29.ripple.content.account;

import io.github.yufanfan29.ripple.content.id.IdGenerator;
import java.time.Instant;
import java.time.InstantSource;
import java.time.temporal.ChronoUnit;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class AccountService {

  private final AccountMapper accounts;
  private final IdGenerator ids;
  private final PasswordEncoder passwordEncoder;
  private final InstantSource clock;

  AccountService(
      AccountMapper accounts,
      IdGenerator ids,
      PasswordEncoder passwordEncoder,
      InstantSource clock) {
    this.accounts = accounts;
    this.ids = ids;
    this.passwordEncoder = passwordEncoder;
    this.clock = clock;
  }

  /**
   * Creates an account and returns it.
   *
   * <p>The service does not check first whether the username is free. Two sign-ups could both see
   * it as free and both insert. Instead, the unique index on {@code username} decides: one insert
   * wins, and the other fails with a duplicate key.
   *
   * @throws UsernameTakenException if another account already has the username
   */
  Account signUp(String username, String password) {
    // DATETIME(6) keeps microseconds, so the returned account matches the stored row.
    Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
    Account account =
        new Account(ids.nextId(), username, passwordEncoder.encode(password), now, now);
    try {
      accounts.insert(account);
    } catch (DuplicateKeyException e) {
      throw new UsernameTakenException(username);
    }
    return account;
  }
}
