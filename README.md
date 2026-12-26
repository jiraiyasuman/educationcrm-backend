# EducationCRM Compose repair (Windows / Docker Desktop)

Copy all the supplied files into the project root (replace existing files, keep
your original .env and certificate). Back up/rename docker-compose.yml to avoid
conflicting default files; always use -f compose.yaml. No credentials are included.

## STS mode (default)
Stop any old Docker app container first (if running). Keep Spring Boot hosted on
Windows on port 8081 and management port 9091. In .env use:
- SERVER_PORT=8081
- MANAGEMENT_PORT=9091
- OTLP_TRACING_ENDPOINT=http://127.0.0.1:4318/v1/traces
- PROMETHEUS_CONFIG=prometheus.yml (or omit; this is the default)
- REDIS_HOST=127.0.0.1, REDIS_PORT=6379, REDIS_SSL=false if using Docker Redis.
  If your backend already uses a working external Redis, retain its configuration
  and omit redis from the start command. Switching Redis stores can lose security
  revocation/rate limiter state; wait for existing tokens to expire or revoke them.
- METRICS_PASSWORD, GRAFANA_ADMIN_USER, GRAFANA_ADMIN_PASSWORD, REDIS_PASSWORD:
  use your own rotated real values. Never put placeholders in a live .env.
  METRICS_PASSWORD must be 32-72 unquoted URL-safe characters.
  The existing Grafana volume retains its login; changing the environment does
  not change an existing password. Use Grafana to change it.

Ensure the application.properties imports .env in STS mode. The management
listener must be reachable from Docker Desktop (not bound only to loopback);
restrict 9091 in Windows Firewall to trusted local/Docker connections.
Run in Windows CMD:
    powershell -NoProfile -ExecutionPolicy Bypass -File scripts\prepare-monitoring.ps1
    docker compose -f compose.yaml config -q
    docker compose -f compose.yaml pull otel-collector
    docker compose -f compose.yaml pull prometheus
    docker compose -f compose.yaml pull grafana
    docker compose -f compose.yaml up -d --force-recreate redis blackbox tempo otel-collector prometheus grafana
    docker compose -f compose.yaml ps -a
If external Redis, omit redis. Tempo-init runs automatically and exits 0.
Do not use down -v; existing named volumes are preserved.

Verify:
    curl.exe -f http://127.0.0.1:9090/-/ready
    curl.exe -f http://127.0.0.1:3000/api/health
    curl.exe -f http://127.0.0.1:13133/
    curl.exe -u monitor http://127.0.0.1:9091/actuator/prometheus
    docker compose -f compose.yaml logs --tail=80 prometheus grafana otel-collector tempo
For the last curl use METRICS_PASSWORD, not Grafana credentials.
Prometheus targets: http://localhost:9090/targets
Grafana: http://localhost:3000
The Prometheus target may remain down until the STS backend starts, but its UI
should be reachable independently. Readiness probe_success should be 1.

## Optional: run the backend inside Docker instead
Stop STS first. Add DOCKER_DB_URL using your existing real JDBC URL, changing
only sslrootcert to /run/secrets/postgres_ca.crt (keep sslmode=verify-full).
Verify certificate/prod-ca-2021.crt exists. Set:
    PROMETHEUS_CONFIG=prometheus-container.yml
The selected Prometheus config now targets app:9091, not the Windows host.
Run the password sync script above and:
    docker compose -f compose.yaml --profile docker-app config -q
    docker compose -f compose.yaml --profile docker-app up -d --build
    docker compose -f compose.yaml --profile docker-app ps -a
The management port is internal for container mode. For subsequent commands
use the same profile. Stop app before returning to STS and restore PROMETHEUS_CONFIG.
If using the old optional compose.local-db.yaml, enable the docker-app profile
and configure LOCAL_DB_PASSWORD; that overlay overrides the JDBC URL.

## Verification notes
- Collector artifacts for 0.129.0 were issued under 0.129.1:
  https://github.com/open-telemetry/opentelemetry-collector/issues/13298
- This package selects contrib for the health-check extension; the command
  and container mount use /etc/otelcol-contrib/config.yaml consistently.
- YAML/JSON and relative mount/config references checked statically.
  Docker Engine unavailable here: run the local commands to verify image pulls,
  startup, readiness, scrape authentication and Grafana provisioning.
- Existing compatible pinned versions retained, not a production security scan.
