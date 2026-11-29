package io.github.yufanfan29.ripple.content.account;

import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;

/** Reads and writes the {@code accounts} table. The SQL is in {@code mapper/AccountMapper.xml}. */
@Mapper
interface AccountMapper {

  /**
   * Inserts a new account.
   *
   * @throws org.springframework.dao.DuplicateKeyException if another account has the username
   */
  void insert(Account account);

  Optional<Account> findByUsername(String username);
}
