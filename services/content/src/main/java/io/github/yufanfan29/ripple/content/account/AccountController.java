package io.github.yufanfan29.ripple.content.account;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The accounts API. See {@code openapi.yaml} for the contract. */
@RestController
@RequestMapping("/v1/accounts")
class AccountController {

  private final AccountService accountService;

  AccountController(AccountService accountService) {
    this.accountService = accountService;
  }

  /** Signs up. Invalid fields answer 400, and a taken username answers 409. */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  AccountResponse signUp(@Valid @RequestBody SignUpRequest request) {
    return AccountResponse.of(accountService.signUp(request.username(), request.password()));
  }
}
