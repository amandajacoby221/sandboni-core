package com.sandboni.core.scm.revision;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class RevisionScopeTest {

    @Test
    public void testRevisionScopeReturnsConstructorValues() {
        RevisionScope<String> scope = new SimpleRevisionScope<>("a", "b");

        assertEquals("a", scope.getFrom());
        assertEquals("b", scope.getTo());
    }

    @Test
    public void testRevisionScopeWithNullValues() {
        RevisionScope<String> scope = new SimpleRevisionScope<>(null, null);

        assertNull(scope.getFrom());
        assertNull(scope.getTo());
    }

    @Test
    public void testRevisionScopeWithIntegers() {
        RevisionScope<Integer> scope = new SimpleRevisionScope<>(1, 2);

        assertEquals(Integer.valueOf(1), scope.getFrom());
        assertEquals(Integer.valueOf(2), scope.getTo());
    }

    @Test
    public void testRevisionScopeWithSameFromAndTo() {
        RevisionScope<String> scope = new SimpleRevisionScope<>("same", "same");

        assertEquals(scope.getFrom(), scope.getTo());
    }

    private static class SimpleRevisionScope<T> implements RevisionScope<T> {
        private final T from;
        private final T to;

        SimpleRevisionScope(T from, T to) {
            this.from = from;
            this.to = to;
        }

        @Override
        public T getFrom() {
            return from;
        }

        @Override
        public T getTo() {
            return to;
        }
    }
}
