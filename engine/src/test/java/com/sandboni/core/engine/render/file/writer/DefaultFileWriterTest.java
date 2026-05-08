package com.sandboni.core.engine.render.file.writer;

import com.sandboni.core.engine.exception.RendererException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DefaultFileWriterTest {

    private Path tempFile;

    @Before
    public void setUp() throws IOException {
        tempFile = Files.createTempFile("default-file-writer-test", ".txt");
        Files.deleteIfExists(tempFile);
    }

    @After
    public void tearDown() throws IOException {
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    public void testWriteCreatesFileWithExpectedContent() throws RendererException, IOException {
        DefaultFileWriter writer = new DefaultFileWriter();

        writer.write(tempFile, "hello world");

        assertTrue(Files.exists(tempFile));
        assertEquals("hello world", new String(Files.readAllBytes(tempFile), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteOverwritesExistingFile() throws RendererException, IOException {
        DefaultFileWriter writer = new DefaultFileWriter();
        Files.write(tempFile, "old content".getBytes(StandardCharsets.UTF_8));

        writer.write(tempFile, "new content");

        assertEquals("new content", new String(Files.readAllBytes(tempFile), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteEmptyContentCreatesEmptyFile() throws RendererException, IOException {
        DefaultFileWriter writer = new DefaultFileWriter();

        writer.write(tempFile, "");

        assertTrue(Files.exists(tempFile));
        assertEquals(0L, Files.size(tempFile));
    }

    @Test(expected = RendererException.class)
    public void testWriteThrowsRendererExceptionOnNullContent() throws RendererException {
        DefaultFileWriter writer = new DefaultFileWriter();

        writer.write(tempFile, null);
    }

    @Test(expected = RendererException.class)
    public void testWriteThrowsRendererExceptionForInvalidPath() throws RendererException {
        DefaultFileWriter writer = new DefaultFileWriter();

        writer.write(Paths.get("/this/path/does/not/exist/and/cannot/be/created/file.txt"), "content");
    }

    @Test
    public void testWriteMultilineContent() throws RendererException, IOException {
        DefaultFileWriter writer = new DefaultFileWriter();

        writer.write(tempFile, "line1\nline2\nline3");

        long lineCount;
        try (Stream<String> lines = Files.lines(tempFile)) {
            lineCount = lines.count();
        }
        assertEquals(3L, lineCount);
    }
}
