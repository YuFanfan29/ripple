package io.github.yufanfan29.ripple.content.account;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/**
 * Sign-in failed. The API answers 401 with the same message whether the username is unknown or the
 * password is wrong, so that it does not reveal which usernames exist.
 */
class WrongCredentialsException extends ErrorResponseException {

  WrongCredentialsException() {
    super(HttpStatus.UNAUTHORIZED);
    setDetail("The username or password is wrong.");
  }
}
