package com.sandboni.core.scm.utils;

import com.sandboni.core.scm.exception.SourceControlRuntimeException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ThrowingFunctionTest {

    @Test
    public void testApplyReturnsValueWhenNoExceptionThrown() {
        ThrowingFunction<String, Integer> function = String::length;

        assertEquals(Integer.valueOf(5), function.apply("hello"));
    }

    @Test(expected = SourceControlRuntimeException.class)
    public void testApplyWrapsCheckedExceptionInSourceControlRuntimeException() {
        ThrowingFunction<String, String> function = s -> {
            throw new Exception("checked failure");
        };

        function.apply("input");
    }

    @Test
    public void testApplyPreservesOriginalCheckedException() {
        Exception original = new Exception("checked failure");
        ThrowingFunction<String, String> function = s -> {
            throw original;
        };

        try {
            function.apply("input");
        } catch (SourceControlRuntimeException ex) {
            assertNotNull(ex.getCause());
            assertEquals(original, ex.getCause());
        }
    }

    @Test(expected = SourceControlRuntimeException.class)
    public void testApplyWrapsRuntimeExceptionInSourceControlRuntimeException() {
        ThrowingFunction<String, String> function = s -> {
            throw new IllegalArgumentException("runtime failure");
        };

        function.apply("input");
    }
}
