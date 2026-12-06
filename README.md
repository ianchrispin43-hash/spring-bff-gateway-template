# spring-bff-gateway-template

A Backend-for-Frontend gateway I use in front of my APIs. It handles the Keycloak login so the React app never touches tokens.

## How it works

```
React app  ──cookie──>  BFF gateway (:9000)  ──Bearer token──>  API (:8081)
                              │
                          Keycloak
```

1. The browser goes to the gateway. If it's not logged in, Spring Security redirects to Keycloak (authorization code flow).
2. After login the gateway keeps the tokens in a session (stored in Redis) and gives the browser a session cookie.
3. Calls to `/api/**` are forwarded to the backend with the access token attached by the `TokenRelay` filter.
4. CSRF token is sent in a readable cookie so React can send it back in a header.

Static files (`/`, `*.html`, `*.js`, `*.css`) are public so the app can load before login.

## Stack

Java 21, Spring Boot 4.1, Spring Cloud Gateway (WebFlux), Spring Security OAuth2 Client, Redis.

## Running it

You need Keycloak, Redis and a backend API running. Set:

| Variable | Default | What it is |
|---|---|---|
| `KEYCLOAK_URL` | `http://localhost:8080` | Keycloak base URL (realm `core-realm`) |
| `KEYCLOAK_SECRET` | none | Client secret for `bff-gateway-client` |
| `REDIS_HOST` | `localhost` | Session store |
| `API_URL` | `http://localhost:8081` | Backend the gateway forwards to |

```bash
export KEYCLOAK_SECRET=...
./gradlew bootRun
```

In Keycloak, create a confidential client called `bff-gateway-client` with redirect URI `http://localhost:9000/login/oauth2/code/keycloak-client`.
