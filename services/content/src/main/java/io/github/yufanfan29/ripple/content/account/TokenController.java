package io.github.yufanfan29.ripple.content.account;

import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The tokens API: sign-in. See {@code openapi.yaml} for the contract. */
@RestController
@RequestMapping("/v1/tokens")
class TokenController {

  private final TokenService tokenService;

  TokenController(TokenService tokenService) {
    this.tokenService = tokenService;
  }

  /**
   * Signs in. A wrong username or password answers 401. The answer must never be cached, because it
   * holds a token that works like a password for the next hour.
   */
  @PostMapping
  ResponseEntity<TokenResponse> signIn(@Valid @RequestBody SignInRequest request) {
    TokenResponse token =
        TokenResponse.of(tokenService.signIn(request.username(), request.password()));
    return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(token);
  }
}
