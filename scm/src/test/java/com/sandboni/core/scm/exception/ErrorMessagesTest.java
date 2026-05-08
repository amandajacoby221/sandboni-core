package com.sandboni.core.scm.exception;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ErrorMessagesTest {

    @Test
    public void testUnableToFindRepositoryIsNonEmpty() {
        assertNotNull(ErrorMessages.UNABLE_TO_FIND_REPOSITORY);
        assertFalse(ErrorMessages.UNABLE_TO_FIND_REPOSITORY.isEmpty());
    }

    @Test
    public void testUnableToResolveRevisionsIsNonEmpty() {
        assertNotNull(ErrorMessages.UNABLE_TO_RESOLVE_REVISIONS);
        assertFalse(ErrorMessages.UNABLE_TO_RESOLVE_REVISIONS.isEmpty());
    }

    @Test
    public void testUnableToFindRemoteBranchIsNonEmpty() {
        assertNotNull(ErrorMessages.UNABLE_TO_FIND_REMOTE_BRANCH);
        assertFalse(ErrorMessages.UNABLE_TO_FIND_REMOTE_BRANCH.isEmpty());
    }

    @Test
    public void testFromCannotBeNullIsNonEmpty() {
        assertNotNull(ErrorMessages.FROM_CANNOT_BE_NULL);
        assertFalse(ErrorMessages.FROM_CANNOT_BE_NULL.isEmpty());
    }

    @Test
    public void testToCannotBeNullIsNonEmpty() {
        assertNotNull(ErrorMessages.TO_CANNOT_BE_NULL);
        assertFalse(ErrorMessages.TO_CANNOT_BE_NULL.isEmpty());
    }

    @Test
    public void testScanRevisionsExceptionIsNonEmpty() {
        assertNotNull(ErrorMessages.SCAN_REVISIONS_EXCEPTION);
        assertFalse(ErrorMessages.SCAN_REVISIONS_EXCEPTION.isEmpty());
    }

    @Test
    public void testBlameExceptionIsNonEmpty() {
        assertNotNull(ErrorMessages.BLAME_EXCEPTION);
        assertFalse(ErrorMessages.BLAME_EXCEPTION.isEmpty());
    }

    @Test
    public void testAllConstantsAreStaticFinalStrings() throws IllegalAccessException {
        for (Field field : ErrorMessages.class.getDeclaredFields()) {
            if (field.isSynthetic()) continue;
            int modifiers = field.getModifiers();
            assertTrue("Field " + field.getName() + " should be public", Modifier.isPublic(modifiers));
            assertTrue("Field " + field.getName() + " should be static", Modifier.isStatic(modifiers));
            assertTrue("Field " + field.getName() + " should be final", Modifier.isFinal(modifiers));
            assertNotNull(field.get(null));
        }
    }

    @Test
    public void testConstructorIsPrivate() throws Exception {
        Constructor<ErrorMessages> constructor = ErrorMessages.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        try {
            constructor.newInstance();
        } catch (Exception e) {
            fail("Should not throw on instantiation: " + e.getMessage());
        }
    }
}
