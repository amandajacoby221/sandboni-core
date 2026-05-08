package com.sandboni.core.scm.utils;

import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FileUtilTest {

    @Test
    public void testGetExtensionForJavaFile() {
        Optional<String> ext = FileUtil.getExtension("Foo.java");
        assertTrue(ext.isPresent());
        assertEquals(".java", ext.get());
    }

    @Test
    public void testGetExtensionForFileWithMultipleDots() {
        Optional<String> ext = FileUtil.getExtension("archive.tar.gz");
        assertTrue(ext.isPresent());
        assertEquals(".gz", ext.get());
    }

    @Test
    public void testGetExtensionForFileWithoutExtension() {
        Optional<String> ext = FileUtil.getExtension("README");
        assertFalse(ext.isPresent());
    }

    @Test
    public void testGetExtensionForNullFilename() {
        Optional<String> ext = FileUtil.getExtension(null);
        assertFalse(ext.isPresent());
    }

    @Test
    public void testGetExtensionForEmptyFilename() {
        Optional<String> ext = FileUtil.getExtension("");
        assertFalse(ext.isPresent());
    }

    @Test
    public void testGetExtensionForFilenameStartingWithDot() {
        Optional<String> ext = FileUtil.getExtension(".gitignore");
        assertTrue(ext.isPresent());
        assertEquals(".gitignore", ext.get());
    }

    @Test
    public void testGetExtensionForFullPath() {
        Optional<String> ext = FileUtil.getExtension("src/main/java/com/example/Foo.java");
        assertTrue(ext.isPresent());
        assertEquals(".java", ext.get());
    }
}
