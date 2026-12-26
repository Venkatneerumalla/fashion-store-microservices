package com.shop.inventory.outbox;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Reads the trace and span ids of the work that is running right now (null when there is none).
@Component
@RequiredArgsConstructor
public class CurrentTrace {

    private final Tracer tracer;

    public String traceId() {
        Span span = tracer.currentSpan();
        return span == null ? null : span.context().traceId();
    }

    public String spanId() {
        Span span = tracer.currentSpan();
        return span == null ? null : span.context().spanId();
    }
}