# Integrations

## Implemented
- Internal REST integration: frontend -> Spring Boot `/api/*`.
- Backend -> AI service (`app.ai.base-url`) via `RestClient` with graceful fallback.
- WebSocket/STOMP broker (`/ws`, `/topic/tenant/{tenantId}/events`).

## Not implemented
- Real lighting consoles (DMX/Art-Net/sACN), audio consoles, ticketing/CRM, SSO/SAML providers, cloud object storage adapters (configurable extension points only).
