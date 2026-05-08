package com.sandboni.core.scm.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class SourceControlExceptionTest {

    @Test
    public void testMessageOnlyConstructor() {
        SourceControlException ex = new SourceControlException("oops");
        assertEquals("oops", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor() {
        Exception cause = new Exception("root cause");
        SourceControlException ex = new SourceControlException("wrapped", cause);
        assertEquals("wrapped", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    public void testIsCheckedException() {
        SourceControlException ex = new SourceControlException("checked");
        assertTrue(ex instanceof Exception);
        assertTrue(!(RuntimeException.class.isInstance(ex)));
    }

    @Test
    public void testNullMessageIsAllowed() {
        SourceControlException ex = new SourceControlException(null);
        assertNull(ex.getMessage());
    }

    @Test
    public void testNullCauseIsAllowed() {
        SourceControlException ex = new SourceControlException("msg", null);
        assertEquals("msg", ex.getMessage());
        assertNull(ex.getCause());
    }
}
