package com.renjian.liuyingpu.common;

import org.slf4j.MDC;

import java.util.UUID;

public final class TraceIds {
    public static final String TRACE_ID = "traceId";

    private TraceIds() {
    }

    public static String ensure() {
        String current = MDC.get(TRACE_ID);
        if (current == null || current.isBlank()) {
            current = UUID.randomUUID().toString().replace("-", "");
            MDC.put(TRACE_ID, current);
        }
        return current;
    }

    public static String current() {
        return ensure();
    }
}
