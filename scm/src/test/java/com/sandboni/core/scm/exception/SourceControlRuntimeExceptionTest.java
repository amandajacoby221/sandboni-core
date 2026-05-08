package com.sandboni.core.scm.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class SourceControlRuntimeExceptionTest {

    @Test
    public void testMessageOnlyConstructor() {
        SourceControlRuntimeException ex = new SourceControlRuntimeException("oops");
        assertEquals("oops", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor() {
        Exception cause = new Exception("root cause");
        SourceControlRuntimeException ex = new SourceControlRuntimeException("wrapped", cause);
        assertEquals("wrapped", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    public void testCauseOnlyConstructor() {
        Exception cause = new IllegalStateException("inner");
        SourceControlRuntimeException ex = new SourceControlRuntimeException(cause);
        assertSame(cause, ex.getCause());
    }

    @Test
    public void testIsRuntimeException() {
        SourceControlRuntimeException ex = new SourceControlRuntimeException("runtime");
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void testNullMessageIsAllowed() {
        SourceControlRuntimeException ex = new SourceControlRuntimeException((String) null);
        assertNull(ex.getMessage());
    }
}
