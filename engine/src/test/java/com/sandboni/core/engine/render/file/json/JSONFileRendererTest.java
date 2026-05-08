package com.sandboni.core.engine.render.file.json;

import com.sandboni.core.engine.exception.RendererException;
import com.sandboni.core.engine.render.file.FileOptions;
import com.sandboni.core.engine.render.file.FileType;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class JSONFileRendererTest {

    private FileOptions fileOptions;

    @Before
    public void setUp() {
        fileOptions = new FileOptions.FileOptionsBuilder()
                .with(fo -> {
                    fo.name = "out.json";
                    fo.type = FileType.JSON;
                })
                .build();
    }

    @Test
    public void testRenderBodyProducesJsonArrayForList() throws RendererException {
        JSONFileRenderer<List<String>> renderer = new JSONFileRenderer<>();

        String result = renderer.renderBody(Arrays.asList("a", "b", "c"), fileOptions);

        assertNotNull(result);
        assertEquals("[\"a\",\"b\",\"c\"]", result);
    }

    @Test
    public void testRenderBodyProducesEmptyJsonArrayForEmptyCollection() throws RendererException {
        JSONFileRenderer<List<String>> renderer = new JSONFileRenderer<>();

        String result = renderer.renderBody(Collections.emptyList(), fileOptions);

        assertEquals("[]", result);
    }

    @Test
    public void testRenderBodyProducesValidJsonForSingleElement() throws RendererException {
        JSONFileRenderer<List<Integer>> renderer = new JSONFileRenderer<>();

        String result = renderer.renderBody(Collections.singletonList(42), fileOptions);

        assertEquals("[42]", result);
    }

    @Test
    public void testRenderBodyHandlesMutableList() throws RendererException {
        JSONFileRenderer<List<String>> renderer = new JSONFileRenderer<>();
        List<String> data = new ArrayList<>();
        data.add("hello");
        data.add("world");

        String result = renderer.renderBody(data, fileOptions);

        assertTrue(result.contains("hello"));
        assertTrue(result.contains("world"));
    }
}
