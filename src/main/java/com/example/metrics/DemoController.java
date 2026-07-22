package com.example.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ThreadLocalRandom;

@RestController
public class DemoController {

    private final Counter helloCounter;
    private final Counter errorCounter;
    private final Timer slowTimer;
    private final Timer payloadLatencyTimer;
    private final AtomicInteger queueDepth;
    private final DistributionSummary payloadSizeHistogram;

    public DemoController(MeterRegistry registry) {
        this.helloCounter = Counter.builder("demo.hello.calls")
                .register(registry);
        this.errorCounter = Counter.builder("demo.errors.total")
            .description("Total number of demo errors")
            .register(registry);
        this.slowTimer = Timer.builder("demo.slow.request")
                .register(registry);
        this.payloadLatencyTimer = Timer.builder("demo.payload.request")
            .description("Latency timer for payload processing demo")
            .publishPercentileHistogram()
            .register(registry);
        this.queueDepth = new AtomicInteger(0);
        Gauge.builder("demo.queue.depth", queueDepth, AtomicInteger::get)
            .register(registry);
        this.payloadSizeHistogram = DistributionSummary.builder("demo.payload.size.bytes")
            .description("Histogram demo for payload sizes")
            .serviceLevelObjectives(100, 500, 1000, 5000)
            .publishPercentileHistogram()
            .register(registry);
    }

    @GetMapping("/api/hello")
    public String hello() {
        helloCounter.increment();
        return "ok";
    }

    @GetMapping("/api/error")
    public String error() {
        errorCounter.increment();
        throw new IllegalStateException("demo error");
    }

    @GetMapping("/api/slow")
    public String slow() throws Exception {
        return slowTimer.recordCallable(() -> {
            Thread.sleep(200);
            return "ok";
        });
    }

    @GetMapping("/api/gauge")
    public int gaugeValue() {
        return queueDepth.get();
    }

    @GetMapping("/api/gauge/increment")
    public int incrementGauge() {
        return queueDepth.incrementAndGet();
    }

    @GetMapping("/api/gauge/decrement")
    public int decrementGauge() {
        return queueDepth.updateAndGet(v -> Math.max(0, v - 1));
    }

    @GetMapping("/api/payload")
    public String recordPayload(@RequestParam(defaultValue = "500") int bytes) {
        int bounded = Math.max(1, bytes);
        payloadSizeHistogram.record(bounded);
        return "recorded payload bytes=" + bounded;
    }

    @GetMapping("/api/latency")
    public String recordLatency() throws Exception {
        int randomDelayMs = ThreadLocalRandom.current().nextInt(2000, 3001);

        return payloadLatencyTimer.recordCallable(() -> {
            Thread.sleep(randomDelayMs);
            return "recorded payload latencyMs=" + randomDelayMs;
        });
    }

}
