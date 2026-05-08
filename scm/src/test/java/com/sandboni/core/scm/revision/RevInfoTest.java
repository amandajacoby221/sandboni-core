package com.sandboni.core.scm.revision;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

public class RevInfoTest {

    @Test
    public void testGettersReturnConstructorValues() {
        Date date = new Date(1000L);
        RevInfo info = new RevInfo(date, "JIRA-1", "abcdef");

        assertEquals(date, info.getDate());
        assertEquals("JIRA-1", info.getJiraId());
        assertEquals("abcdef", info.getRevisionId());
    }

    @Test
    public void testDateIsDefensivelyCopiedOnConstruction() {
        Date date = new Date(2000L);
        RevInfo info = new RevInfo(date, "JIRA-2", "rev");

        date.setTime(9999L);

        assertEquals(2000L, info.getDate().getTime());
    }

    @Test
    public void testDateIsDefensivelyCopiedOnGetter() {
        Date date = new Date(3000L);
        RevInfo info = new RevInfo(date, "JIRA-3", "rev");

        Date returned = info.getDate();
        assertNotSame(date, returned);
        returned.setTime(7777L);

        assertEquals(3000L, info.getDate().getTime());
    }

    @Test
    public void testToStringContainsKeyFields() {
        RevInfo info = new RevInfo(new Date(0L), "JIRA-4", "deadbeef");
        String str = info.toString();
        assertNotNull(str);
        assertTrue(str.contains("JIRA-4"));
        assertTrue(str.contains("deadbeef"));
    }

    @Test
    public void testEqualsAndHashCodeForSameInstance() {
        Date date = new Date(4000L);
        RevInfo info = new RevInfo(date, "JIRA-5", "rev");

        assertEquals(info, info);
        assertEquals(info.hashCode(), info.hashCode());
    }

    @Test
    public void testNotEqualsForDifferentRevisionId() {
        Date date = new Date(5000L);
        RevInfo a = new RevInfo(date, "JIRA-6", "revA");
        RevInfo b = new RevInfo(date, "JIRA-6", "revB");

        assertNotEquals(a, b);
    }

    @Test
    public void testNotEqualsForDifferentJiraId() {
        Date date = new Date(6000L);
        RevInfo a = new RevInfo(date, "JIRA-A", "rev");
        RevInfo b = new RevInfo(date, "JIRA-B", "rev");

        assertNotEquals(a, b);
    }

    @Test
    public void testNotEqualsForNull() {
        RevInfo info = new RevInfo(new Date(7000L), "JIRA-7", "rev");
        assertNotEquals(info, null);
    }

    @Test
    public void testNotEqualsForDifferentClass() {
        RevInfo info = new RevInfo(new Date(8000L), "JIRA-8", "rev");
        assertNotEquals(info, "not a RevInfo");
    }
}
