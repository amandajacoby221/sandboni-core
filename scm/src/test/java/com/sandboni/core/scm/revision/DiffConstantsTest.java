package com.sandboni.core.scm.revision;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DiffConstantsTest {

    @Test
    public void testLatestPushIsDefined() {
        assertNotNull(DiffConstants.LATEST_PUSH);
        assertEquals("LATEST_PUSH", DiffConstants.LATEST_PUSH);
    }

    @Test
    public void testLatestCommitIsDefined() {
        assertNotNull(DiffConstants.LATEST_COMMIT);
        assertEquals("LATEST_COMMIT", DiffConstants.LATEST_COMMIT);
    }

    @Test
    public void testLocalChangesNotCommittedIsDefined() {
        assertNotNull(DiffConstants.LOCAL_CHANGES_NOT_COMMITTED);
        assertEquals("LOCAL_CHANGES_NOT_COMMITTED", DiffConstants.LOCAL_CHANGES_NOT_COMMITTED);
    }

    @Test
    public void testAllFieldsArePublicStaticFinal() {
        for (Field field : DiffConstants.class.getDeclaredFields()) {
            if (field.isSynthetic()) continue;
            int modifiers = field.getModifiers();
            assertTrue("Field " + field.getName() + " should be public", Modifier.isPublic(modifiers));
            assertTrue("Field " + field.getName() + " should be static", Modifier.isStatic(modifiers));
            assertTrue("Field " + field.getName() + " should be final", Modifier.isFinal(modifiers));
        }
    }

    @Test
    public void testConstantsAreUnique() {
        assertFalse(DiffConstants.LATEST_PUSH.equals(DiffConstants.LATEST_COMMIT));
        assertFalse(DiffConstants.LATEST_PUSH.equals(DiffConstants.LOCAL_CHANGES_NOT_COMMITTED));
        assertFalse(DiffConstants.LATEST_COMMIT.equals(DiffConstants.LOCAL_CHANGES_NOT_COMMITTED));
    }

    @Test
    public void testConstructorIsPrivate() throws Exception {
        Constructor<DiffConstants> constructor = DiffConstants.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        constructor.newInstance();
    }
}
