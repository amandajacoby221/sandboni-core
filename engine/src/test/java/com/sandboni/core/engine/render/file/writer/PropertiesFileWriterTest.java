package com.sandboni.core.engine.render.file.writer;

import com.sandboni.core.engine.exception.RendererException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PropertiesFileWriterTest {

    private Path tempFile;

    @Before
    public void setUp() throws IOException {
        tempFile = Files.createTempFile("properties-file-writer-test", ".properties");
        Files.deleteIfExists(tempFile);
    }

    @After
    public void tearDown() throws IOException {
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    public void testWritePersistsPropertiesToFile() throws RendererException, IOException {
        PropertiesFileWriter writer = new PropertiesFileWriter();
        Map<String, String> map = new HashMap<>();
        map.put("key1", "val1");
        map.put("key2", "val2");

        writer.write(tempFile, map);

        assertTrue(Files.exists(tempFile));
        try (InputStream input = new FileInputStream(tempFile.toString())) {
            Properties prop = new Properties();
            prop.load(input);
            assertEquals(2, prop.size());
            assertEquals("val1", prop.getProperty("key1"));
            assertEquals("val2", prop.getProperty("key2"));
        }
    }

    @Test
    public void testWriteEmptyMapProducesEmptyPropertiesFile() throws RendererException, IOException {
        PropertiesFileWriter writer = new PropertiesFileWriter();

        writer.write(tempFile, new HashMap<>());

        assertTrue(Files.exists(tempFile));
        try (InputStream input = new FileInputStream(tempFile.toString())) {
            Properties prop = new Properties();
            prop.load(input);
            assertEquals(0, prop.size());
        }
    }

    @Test
    public void testWriteOverwritesExistingFile() throws RendererException, IOException {
        PropertiesFileWriter writer = new PropertiesFileWriter();
        Map<String, String> initial = new HashMap<>();
        initial.put("orig", "value");
        writer.write(tempFile, initial);

        Map<String, String> replacement = new HashMap<>();
        replacement.put("new", "value");
        writer.write(tempFile, replacement);

        try (InputStream input = new FileInputStream(tempFile.toString())) {
            Properties prop = new Properties();
            prop.load(input);
            assertEquals(1, prop.size());
            assertTrue(prop.containsKey("new"));
            assertTrue(!prop.containsKey("orig"));
        }
    }

    @Test(expected = RendererException.class)
    public void testWriteThrowsRendererExceptionOnNullContent() throws RendererException {
        PropertiesFileWriter writer = new PropertiesFileWriter();

        writer.write(tempFile, null);
    }
}
