# 0005. Sign in with JWT access tokens

- Status: Accepted
- Date: 2026-11-29

## Context

After sign-in, every request has to show which account sent it. `content` needs to know who creates or deletes a post, and `feed` needs to know whose home timeline to return. [ADR 0002](0002-split-services-by-load-profile.md) wants the components to fail independently: when `content` is down, `feed` should still serve timelines.

The [charter](../charter.md#in-scope) keeps accounts simple. They are not a focus of the project.

## Decision

- Sign-in (`POST /v1/tokens`) checks a username and a password and returns an access token: a JSON Web Token (JWT) signed with RS256.
- A token holds `iss` (`ripple-content`), `sub` (the account ID, as a string), `iat`, and `exp`. It works for 1 hour.
- Clients send it as `Authorization: Bearer <token>`. Each service checks the signature and the expiry on its own, with the public key, and asks no other service.
- Only `content` holds the private key, so only `content` can create tokens. `content` and `feed` hold the public key, so they can check tokens but not create them.
- The keys are PEM files, and environment variables give their paths (`CONTENT_JWT_PRIVATE_KEY_PATH` and `CONTENT_JWT_PUBLIC_KEY_PATH`). `make keys` creates a pair for local development under `.data/jwt/`, which is not committed. Tests create their own pair. A service refuses to start when a key file is missing or the two keys do not belong together.
- There is no refresh token. To sign out, a client deletes its token.
- An unknown username and a wrong password get the same 401. For an unknown username, the service still checks the password against a dummy bcrypt hash, so both cases take about the same time and do not reveal which usernames exist.

## Alternatives considered

- **Opaque session tokens that Nginx checks with `auth_request`.** A session can end at once. But every request needs a call to `content`, and when `content` is down, `feed` cannot serve anyone, against ADR 0002.
- **Opaque session tokens that each service checks with `content`.** The same dependency on `content`, and every service needs the same checking code.
- **HS256 with a shared secret.** Simpler keys, but every service that can check tokens could also create them.
- **Refresh tokens next to short access tokens.** They would allow shorter access tokens and a sign-out that ends a session on the server. They are more moving parts than accounts need in this project, and a later ADR can add them.

## Consequences

- A token cannot be taken back before it expires. A leaked token works for up to 1 hour, and the short lifetime limits the damage.
- Checking a token needs no database and no network call, so it stays fast under load.
- Key rotation is not designed yet. Today a new key pair makes every token invalid at once, and everyone has to sign in again. Each token already names its key in the `kid` header, the key's RFC 7638 thumbprint, so a later ADR can accept two public keys while the keys change.
- `feed` needs the public key file once it checks tokens.
- Server clocks must stay close. Spring Security accepts a token for up to 60 seconds after its expiry by default, to allow for small clock differences.
