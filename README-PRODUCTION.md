# EducationCRM Global — production deployment overlay

## Scope
Merge this folder into the existing educationcrm-global(4) project root (where pom.xml is).
The archive is a source overlay, not a standalone application. Back up or commit your project first.
The AI editor reference archive was unavailable. This overlay is based on the actual uploaded CRM
Java source, not a claim of exact equivalence to the sample backend. No real secrets are included.

Included: application.properties with environment-only configuration; Hikari, Flyway, Redis, JWT,
Gmail API, CORS, private Actuator, Micrometer/OpenTelemetry and ECS JSON logs; PostgreSQL migrations;
targeted corrections to entity mappings and service audit columns; an opt-in first-admin bootstrap;
Docker deployment; Prometheus, blackbox readiness probe, Grafana, OTLP collector and Tempo.
Existing JWT and auth logic and cache jitter/SWR stay in place. The 900-second lifetime and 10/60s
rate limit live in Java. Added bounded-label cache and rate limiter metrics.

## 1. Database
For a new environment use PostgreSQL 16+ (or compatible managed PostgreSQL). Use a dedicated
schema crm and do not expose it via Supabase's Data API. Use direct/session-mode JDBC,
sslmode=verify-full, and the provider's CA; use the host name on its certificate.
Avoid transaction poolers for Flyway; tune runtime pools to the provider's quota.
Set DB_SCHEMA and JDBC currentSchema together if you change the schema name.

Use a migration account with ownership/DDL permissions and a runtime account with DML only.
Example privileges (replace role names, create both roles securely first):

    CREATE SCHEMA crm AUTHORIZATION crm_migrator;
    GRANT CONNECT ON DATABASE postgres TO crm_runtime;
    GRANT USAGE ON SCHEMA crm TO crm_runtime;
    ALTER DEFAULT PRIVILEGES FOR ROLE crm_migrator IN SCHEMA crm
      GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO crm_runtime;

Grant DML to existing tables as appropriate. Flyway starts under migration role; Hibernate validates.
For stronger separation, run Flyway in a release job using separate credentials, then start app
with SPRING_FLYWAY_ENABLED=false and no migration credentials in runtime. Ensure release job succeeds.

Existing databases: V1 is a clean-install migration. Do not run on a populated unmanaged schema or
enable baseline-on-migrate to suppress errors. Back up and reconcile column names, ordinal feedback
enums, password hashes, duplicate records, unique constraints and separate audit tables; create and
test a bespoke data-preserving migration, then baseline only once the schema really matches.
Monetary values remain varchar to match current entity model. Migrate to BigDecimal/numeric separately.

## 2. Environment
Copy .env.example to .env; replace all placeholders. Generate distinct secrets:
    openssl rand -base64 32
    openssl rand -hex 32

Use the first command for JWT, the second separately for Redis, monitoring and Grafana.
Append .gitignore.production to existing .gitignore. Do not commit .env or secrets.
For production use a managed secret store. For Compose create secrets/ and save provider CA as
secrets/postgres_ca.crt; save the exact METRICS_PASSWORD as secrets/metrics_password (no newline).
Ensure the file is readable by the Prometheus container user but restrict host directory access.
Windows PowerShell Set-Content -NoNewline with ASCII or UTF-8-no-BOM works.
Gmail OAuth2 credentials must authorize the sender with gmail.send scope; reset frontend must process
the URL fragment. No SMTP is used.

## 3. Deployment

    docker compose config --quiet
    docker compose up -d --build
    docker compose ps
    docker compose logs -f app

Single-host template: managed PostgreSQL by default, private Redis. For local integrations ONLY,
add LOCAL_DB_PASSWORD to .env and create an empty secrets/postgres_ca.crt file for the unused mount.
Run docker compose -f compose.yaml -f compose.local-db.yaml up -d --build.
Use actual CA for remote DB. Local CORS can use http://localhost:5500 and reset page
http://localhost:5500/reset-password.html.

API on host loopback 8081 and Grafana on loopback 3000. Management, DB, Redis, Prometheus, Tempo,
collector ports are not published. Deploy a trusted HTTPS ingress or reverse proxy for public
/api and /uploads routes.
IMPORTANT: IP rate limiting uses request.getRemoteAddr(). Behind proxy, configure
FORWARD_HEADERS_STRATEGY=native and TRUSTED_PROXY_REGEX to match ONLY the actual immediate proxy
addresses (Tomcat Java regex; escape dots). Proxy must strip incoming forwarded headers, then
set its own X-Forwarded-For/Proto. Firewall direct access. Verify distinct client IPs and forged headers.
Use Grafana through a VPN/SSH tunnel. Internal management Basic auth requires TLS/mTLS if traffic
leaves the trusted host/network.

Redis uses password, AOF appendfsync always, bounded memory and noeviction: revoked JWTs must not
be evicted. Single instance is not HA; after uncertain Redis restore rotate JWT signing key to force
login. Monitor capacity, backup and recovery; prefer dedicated durable HA security Redis for scale
(the current code shares one connection). Managed Redis should enable TLS with REDIS_SSL=true.
Uploads volume needs backup; use shared/object storage before multiple app replicas.

## 4. First admin
Public admin registration is disabled. In isolated first deployment set BOOTSTRAP_ADMIN_ENABLED=true
and BOOTSTRAP_ADMIN_NAME, BOOTSTRAP_ADMIN_EMAIL, BOOTSTRAP_ADMIN_PASSWORD (12+ characters, max 72
UTF-8 bytes), BOOTSTRAP_ADMIN_PHONE (10 digits), BOOTSTRAP_ADMIN_CITY in a secure env or secrets
injection. Start one instance. It calls existing validated AuthService and refuses if an admin exists.
Stop, remove credentials, set BOOTSTRAP_ADMIN_ENABLED=false, recreate app. Keep ingress unavailable
during bootstrap. No account is overwritten.

## 5. Monitoring
- Grafana http://127.0.0.1:3000; configured login; Education CRM folder.
- Private health/liveness and health/readiness endpoints (no details); readiness includes DB/Redis.
- Private /actuator/prometheus requires user monitor + dedicated password, not application JWT.
- Dashboard shows HTTP throughput, latency, errors, JVM, Hikari, cache, rate-limit and service timings.
- Grafana Explore > Tempo shows sampled traces. ECS JSON logs include trace context when available;
  infrastructure must collect stdout (Tempo stores traces, not logs). TRACE_SAMPLE_RATE=0.1 is 10%.
- crm_cache_lookup_total counts actual fresh/stale/miss/fallback outcomes (not all bypasses).
  crm_auth_rate_limit_total counts allowed/rejected decisions; no IDs, IP, token, cache key or email tags.
- Existing cache constants: catalog fresh 180 +/- 30 sec plus stale 300 sec;
  sales fresh 60 +/- 15 sec plus stale 120 sec. Existing async revalidation and after-commit sync retained.
- Prometheus alert rules evaluate locally; email/SMS notification requires an Alertmanager receiver.
- DB server-native metrics require provider exporter; included Hikari and DB/Redis readiness cover app.

## 6. Verification checklist
Run Java 17 + Maven in the complete project:

    mvn clean verify
    docker compose config --quiet
    docker compose up -d --build
    docker compose exec app curl -fsS http://localhost:9091/actuator/health/readiness

Expect 200/UP, metrics without credentials 401, authenticated Prometheus scrape UP. Generate test
traffic, verify dashboard. Test Flyway V1/V2 + Hibernate validate; three role flows, password reset,
ban, upload, JWT expiry 900s, logout rejects reused bearer token, 11th request in 60 seconds returns
429 (valid authenticated logout exempt). Test forwarded headers, cache write/invalidation and Redis
outage. Verify backup restores and scan dependencies/container images; pin approved digests.
No Maven/Java compiler, Docker or live DB integration was available for build/deploy verification.
The YAML, JSON and XML have been parsed locally. Image tags have not been pulled.
