package com.sandboni.core.scm.utils;

import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class ThrowingConsumerTest {

    @Test
    public void testAcceptDeliversValueToConsumer() throws IOException {
        AtomicReference<String> received = new AtomicReference<>();
        ThrowingConsumer<String, IOException> consumer = received::set;

        consumer.accept("value");

        assertEquals("value", received.get());
    }

    @Test
    public void testAcceptPropagatesCheckedException() {
        ThrowingConsumer<String, IOException> consumer = s -> {
            throw new IOException("io error");
        };

        try {
            consumer.accept("value");
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("io error", e.getMessage());
        }
    }

    @Test(expected = RuntimeException.class)
    public void testAcceptPropagatesRuntimeException() throws IOException {
        ThrowingConsumer<String, IOException> consumer = s -> {
            throw new RuntimeException("runtime error");
        };

        consumer.accept("value");
    }
}
