# Get Started

This guide helps you run the project, generate traffic, inspect metrics, and view them in Grafana.

## 1. Start the Spring Boot app

From the project root:

```bash
./mvnw spring-boot:run
```

If `mvnw` is not available, use:

```bash
mvn spring-boot:run
```

The app runs on port `8080`.

## 2. Start Prometheus and Grafana

In another terminal, from the project root:

```bash
docker compose up -d
```

Services:
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3001`

Grafana default login:
- user: `admin`
- password: `admin`

## 3. Verify metrics endpoints

Open or curl these:

```bash
curl -s http://localhost:8080/actuator/health
curl -s http://localhost:8080/actuator/metrics
curl -s http://localhost:8080/actuator/prometheus | head -n 30
```

Prometheus scrape interval is `15s`, so new values can take a few seconds to appear.

## 4. Generate sample traffic

Run these requests a few times:

```bash
curl -s http://localhost:8080/api/hello
curl -i http://localhost:8080/api/error
curl -s http://localhost:8080/api/slow
curl -s http://localhost:8080/api/gauge/increment
curl -s http://localhost:8080/api/gauge
curl -s "http://localhost:8080/api/payload?bytes=120"
curl -s "http://localhost:8080/api/payload?bytes=900"
curl -s "http://localhost:8080/api/payload?bytes=4200"
curl -s "http://localhost:8080/api/latency"
```

Or generate multiple calls:

```bash
for i in {1..20}; do curl -s http://localhost:8080/api/hello > /dev/null; done
for i in {1..3}; do curl -s http://localhost:8080/api/error > /dev/null; done
for i in {1..10}; do curl -s http://localhost:8080/api/slow > /dev/null; done
for i in {1..5}; do curl -s http://localhost:8080/api/gauge/increment > /dev/null; done
for s in 80 120 300 700 900 1500 3200 4500; do curl -s "http://localhost:8080/api/payload?bytes=$s" > /dev/null; done
for i in {1..5}; do curl -s http://localhost:8080/api/latency > /dev/null; done
curl -s http://localhost:8080/api/gauge
```

## 5. What metrics are collected

### Custom application metrics from DemoController
- `demo_hello_calls_total`
  - Type: Counter
  - Meaning: total number of `/api/hello` calls.

- `demo_errors_total`
  - Type: Counter
  - Meaning: total number of demo error calls.

- `demo_slow_request_seconds_count`
  - Type: Timer count
  - Meaning: number of timed `/api/slow` calls.

- `demo_slow_request_seconds_sum`
  - Type: Timer sum
  - Meaning: total latency seconds for `/api/slow` calls.

- `demo_slow_request_seconds_max`
  - Type: Windowed max
  - Meaning: max latency observed in recent window.

- `demo_queue_depth`
  - Type: Gauge
  - Meaning: current queue depth demo value (up/down over time).

- `demo_payload_size_bytes_bucket`
  - Type: Histogram bucket series
  - Meaning: cumulative counts of payload observations within bucket boundaries.

- `demo_payload_size_bytes_sum`
  - Type: Histogram sum
  - Meaning: total observed payload bytes.

- `demo_payload_size_bytes_count`
  - Type: Histogram count
  - Meaning: total number of payload observations.

- `demo_payload_request_seconds_count`
  - Type: Timer count
  - Meaning: number of calls to payload latency endpoint.

- `demo_payload_request_seconds_sum`
  - Type: Timer sum
  - Meaning: total recorded latency seconds for payload latency calls.

- `demo_payload_request_seconds_max`
  - Type: Timer max (windowed)
  - Meaning: max observed payload latency in recent window.

### Spring MVC / HTTP metrics
- `http_server_requests_seconds_count`
- `http_server_requests_seconds_sum`
- `http_server_requests_seconds_bucket`

These include labels like method, uri, and status.

### JVM and process metrics (auto-collected)
Examples:
- `jvm_memory_used_bytes`
- `jvm_gc_pause_seconds_count`
- `jvm_threads_live_threads`
- `process_cpu_usage`
- `process_uptime_seconds`

## 6. Check metrics in Prometheus first

Go to `http://localhost:9090`, then use these queries:

```promql
demo_hello_calls_total
```

```promql
rate(demo_hello_calls_total[1m])
```

```promql
demo_errors_total
```

```promql
rate(demo_errors_total[5m])
```

```promql
demo_slow_request_seconds_max
```

```promql
rate(http_server_requests_seconds_count[1m])
```

```promql
histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))
```

```promql
demo_payload_size_bytes_bucket
```

```promql
histogram_quantile(0.90, sum by (le) (rate(demo_payload_size_bytes_bucket[5m])))
```

```promql
rate(demo_payload_size_bytes_count[1m])
```

```promql
histogram_quantile(0.95, sum by (le) (rate(demo_payload_request_seconds_bucket[5m])))
```

```promql
rate(demo_payload_request_seconds_count[1m])
```

Histogram example (how to read buckets):
- If you call `/api/payload` with sizes `120`, `900`, and `4200`, then each bucket shows cumulative counts.
- A bucket with `le="1000"` includes values `<= 1000` (here: `120` and `900`, so count 2).
- A bucket with `le="5000"` includes all three values, so count 3.

Latency timer example:
- Call `/api/latency` a few times; each request sleeps for a random time between 2 and 3 seconds.
- The timer records how long each request took.
- Use `histogram_quantile(...)` on `demo_payload_request_seconds_bucket` to estimate p95 latency.

## 7. Check metrics in Grafana

1. Open `http://localhost:3001`.
2. Login with `admin/admin`.
3. Click Explore.
4. Select datasource `Prometheus`.
5. Run the same PromQL queries from section 6.
6. Switch visualization between Time series and Stat as needed.

Suggested first panels:
- Requests per second: `rate(http_server_requests_seconds_count[1m])`
- P95 latency: `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))`
- Custom hello counter: `demo_hello_calls_total`
- Error counter: `demo_errors_total`
- Slow endpoint max latency: `demo_slow_request_seconds_max`
- Payload size p90: `histogram_quantile(0.90, sum by (le) (rate(demo_payload_size_bytes_bucket[5m])))`
- Payload processing p95 latency: `histogram_quantile(0.95, sum by (le) (rate(demo_payload_request_seconds_bucket[5m])))`

## 8. Useful troubleshooting

- No data in Prometheus:
  - Ensure app is running on `8080`.
  - Check Prometheus targets at `http://localhost:9090/targets`.

- No data in Grafana:
  - Confirm datasource is `Prometheus` and healthy.
  - Run the query in Prometheus UI first.

- Metrics do not change:
  - Generate traffic with `/api/hello` and `/api/slow` again.
  - Wait at least one scrape cycle (15s).

## Project references
- App metrics config: `src/main/resources/application.yml`
- Prometheus scrape config: `prometheus/prometheus.yml`
- Grafana datasource provisioning: `grafana/provisioning/datasources/datasource.yml`
- Custom metrics code: `src/main/java/com/example/metrics/DemoController.java`
