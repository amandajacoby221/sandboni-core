package com.sandboni.core.scm.utils;

import org.junit.Test;

import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class GitHelperTest {

    @Test
    public void testOpenCurrentFolderReturnsAbsolutePath() {
        String path = GitHelper.openCurrentFolder();
        assertNotNull(path);
        assertTrue(new File(path).isAbsolute());
    }

    @Test
    public void testOpenCurrentFolderMatchesUserDir() {
        String path = GitHelper.openCurrentFolder();
        File expected = new File(".").getAbsoluteFile();
        assertEquals(expected.getAbsolutePath(), path);
    }

    @Test
    public void testOpenCurrentFolderReferencesExistingDirectory() {
        String path = GitHelper.openCurrentFolder();
        File file = new File(path);
        assertTrue(file.exists());
    }
}
