package com.sandboni.core.engine.render.file.properties;

import com.sandboni.core.engine.render.file.FileOptions;
import com.sandboni.core.engine.render.file.FileType;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PropertiesFileRendererTest {

    private FileOptions fileOptions;

    @Before
    public void setUp() {
        fileOptions = new FileOptions.FileOptionsBuilder()
                .with(fo -> {
                    fo.name = "out.properties";
                    fo.type = FileType.PROPERTIES;
                })
                .build();
    }

    @Test
    public void testRenderBodyReturnsSameMapInstance() {
        PropertiesFileRenderer<Map<String, String>> renderer = new PropertiesFileRenderer<>();
        Map<String, String> map = new HashMap<>();
        map.put("k1", "v1");

        Map<String, String> result = renderer.renderBody(map, fileOptions);

        assertSame(map, result);
    }

    @Test
    public void testRenderBodyPreservesAllEntries() {
        PropertiesFileRenderer<Map<String, String>> renderer = new PropertiesFileRenderer<>();
        Map<String, String> map = new HashMap<>();
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");

        Map<String, String> result = renderer.renderBody(map, fileOptions);

        assertEquals(3, result.size());
        assertEquals("1", result.get("a"));
        assertEquals("2", result.get("b"));
        assertEquals("3", result.get("c"));
    }

    @Test
    public void testRenderBodyWithEmptyMap() {
        PropertiesFileRenderer<Map<String, String>> renderer = new PropertiesFileRenderer<>();
        Map<String, String> map = Collections.emptyMap();

        Map<String, String> result = renderer.renderBody(map, fileOptions);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testRenderBodyAllowsNullFileOptions() {
        PropertiesFileRenderer<Map<String, String>> renderer = new PropertiesFileRenderer<>();
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");

        Map<String, String> result = renderer.renderBody(map, null);

        assertEquals(1, result.size());
    }
}
