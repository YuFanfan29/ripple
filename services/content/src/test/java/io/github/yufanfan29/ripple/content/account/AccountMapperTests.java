package io.github.yufanfan29.ripple.content.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import io.github.yufanfan29.ripple.content.ContentServiceTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

/**
 * Runs every {@link AccountMapper} statement against a real MySQL. The tests share one database, so
 * each test uses its own IDs and usernames.
 */
@ContentServiceTest
class AccountMapperTests {

  private static final Instant CREATED_AT = Instant.parse("2026-11-29T08:30:00.123456Z");

  private final AccountMapper accounts;

  AccountMapperTests(AccountMapper accounts) {
    this.accounts = accounts;
  }

  @Test
  void insertedAccountCanBeFoundByUsername() {
    Account account = new Account(101, "mapper_alice", "{bcrypt}hash", CREATED_AT, CREATED_AT);

    accounts.insert(account);

    assertThat(accounts.findByUsername("mapper_alice")).contains(account);
  }

  @Test
  void unknownUsernameFindsNothing() {
    assertThat(accounts.findByUsername("mapper_nobody")).isEmpty();
  }

  @Test
  void secondAccountWithTheSameUsernameIsRejected() {
    accounts.insert(new Account(102, "mapper_bob", "{bcrypt}hash", CREATED_AT, CREATED_AT));

    assertThatExceptionOfType(DuplicateKeyException.class)
        .isThrownBy(
            () ->
                accounts.insert(
                    new Account(103, "mapper_bob", "{bcrypt}other", CREATED_AT, CREATED_AT)));
  }
}
