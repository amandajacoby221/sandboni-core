package com.sandboni.core.engine.render.file.json;

import com.sandboni.core.engine.exception.RendererException;
import com.sandboni.core.engine.render.file.FileOptions;
import com.sandboni.core.engine.render.file.FileType;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class JSONFileStrategyTest {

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
    public void testRenderDelegatesToRenderer() throws RendererException {
        JSONFileStrategy<List<String>> strategy =
                new JSONFileStrategy<>(Arrays.asList("a", "b"), new JSONFileRenderer<>(), fileOptions);

        String rendered = strategy.render();

        assertNotNull(rendered);
        assertEquals("[\"a\",\"b\"]", rendered);
    }

    @Test
    public void testRenderWithEmptyCollection() throws RendererException {
        JSONFileStrategy<List<String>> strategy =
                new JSONFileStrategy<>(Collections.emptyList(), new JSONFileRenderer<>(), fileOptions);

        String rendered = strategy.render();

        assertEquals("[]", rendered);
    }

    @Test
    public void testRenderProducesNonNullForSingletonCollection() throws RendererException {
        JSONFileStrategy<List<Integer>> strategy =
                new JSONFileStrategy<>(Collections.singletonList(7), new JSONFileRenderer<>(), fileOptions);

        String rendered = strategy.render();

        assertEquals("[7]", rendered);
    }
}
