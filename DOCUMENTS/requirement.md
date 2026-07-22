# Metrics Learning Requirements

## Purpose
Build this project for learning observability basics in Java Spring with Prometheus and Grafana.

## Learning Goals
1. Understand common application and JVM metrics.
2. Learn metric types and when to use each type.
3. Expose metrics from Spring Boot Actuator.
4. Visualize metrics in Prometheus and Grafana.
5. Practice creating simple dashboards and alerts.

## Scope
- Spring Boot application exposes metrics at `/actuator/prometheus`.
- Prometheus scrapes metrics every 15 seconds.
- Grafana is used for dashboards.
- Focus is local development and learning, not production hardening.

## Metric Types To Learn

### Counter
- Definition: Monotonic increasing value.
- Use cases:
  - Total HTTP requests
  - Total errors
  - Total processed jobs
- Example names:
  - `http_server_requests_seconds_count`
  - `app_errors_total`

### Gauge
- Definition: Value that can go up and down.
- Use cases:
  - Active threads
  - Queue depth
  - Memory currently used
- Example names:
  - `jvm_threads_live_threads`
  - `jvm_memory_used_bytes`

### Histogram
- Definition: Distribution of observed values in buckets.
- Use cases:
  - Request latency distribution
  - Payload size distribution
- Example names:
  - `http_server_requests_seconds_bucket`
  - `http_server_requests_seconds_sum`
  - `http_server_requests_seconds_count`

### Summary
- Definition: Tracks count/sum and often quantiles at the client side.
- Use cases:
  - Service-level latency summary when client-side quantiles are acceptable.
- Notes:
  - In many Prometheus setups, histogram is preferred for aggregation across instances.

## Common Metrics To Collect

### Application Metrics
- HTTP request count by endpoint, method, and status.
- HTTP request latency percentiles and histogram.
- Error count (4xx, 5xx, and custom business errors).
- Active sessions or active users (if available).

### JVM Metrics
- Heap and non-heap memory usage.
- Garbage collection count and pause time.
- Thread count (live, daemon, peak).
- CPU usage and process uptime.

### System Metrics
- CPU usage.
- File descriptor usage.
- Disk and network metrics (if exposed in environment).

## Labels/Tags To Use
- `application`
- `instance`
- `job`
- `method`
- `uri`
- `status`
- `exception`

## Dashboards To Build
1. Application Overview
2. HTTP Latency and Throughput
3. Error Rate Overview
4. JVM Health

## Optional Next Step
- Add Datadog export path later for comparison with Prometheus/Grafana views.
