package com.example.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    private final Counter helloCounter;
    private final Timer slowTimer;

    public DemoController(MeterRegistry registry) {
        this.helloCounter = Counter.builder("demo.hello.calls")
                .register(registry);
        this.slowTimer = Timer.builder("demo.slow.request")
                .register(registry);
    }

    @GetMapping("/api/hello")
    public String hello() {
        helloCounter.increment();
        return "ok";
    }

    @GetMapping("/api/slow")
    public String slow() throws Exception {
        return slowTimer.recordCallable(() -> {
            Thread.sleep(200);
            return "ok";
        });
    }
}
