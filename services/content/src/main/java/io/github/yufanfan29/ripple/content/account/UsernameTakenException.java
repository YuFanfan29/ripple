package io.github.yufanfan29.ripple.content.account;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/**
 * Another account already has the username. The API answers 409 Conflict with problem details,
 * because {@link ErrorResponseException} carries its own status.
 */
class UsernameTakenException extends ErrorResponseException {

  UsernameTakenException(String username) {
    super(HttpStatus.CONFLICT);
    setDetail("The username " + username + " is already taken.");
  }
}
