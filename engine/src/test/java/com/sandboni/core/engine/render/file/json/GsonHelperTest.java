package com.sandboni.core.engine.render.file.json;

import com.sandboni.core.engine.exception.RendererException;
import com.sandboni.core.engine.render.file.json.util.GsonHelper;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class GsonHelperTest {

    @Test
    public void testMarshalString() throws RendererException {
        GsonHelper helper = new GsonHelper();

        String result = helper.marshal("hello");

        assertEquals("\"hello\"", result);
    }

    @Test
    public void testMarshalIntegerList() throws RendererException {
        GsonHelper helper = new GsonHelper();
        List<Integer> values = Arrays.asList(1, 2, 3);

        String result = helper.marshal(values);

        assertEquals("[1,2,3]", result);
    }

    @Test
    public void testMarshalEmptyList() throws RendererException {
        GsonHelper helper = new GsonHelper();

        String result = helper.marshal(Collections.emptyList());

        assertEquals("[]", result);
    }

    @Test
    public void testMarshalMap() throws RendererException {
        GsonHelper helper = new GsonHelper();
        Map<String, String> map = new HashMap<>();
        map.put("key1", "val1");

        String result = helper.marshal(map);

        assertNotNull(result);
        assertTrue(result.contains("key1"));
        assertTrue(result.contains("val1"));
    }

    @Test
    public void testMarshalNullReturnsJsonNull() throws RendererException {
        GsonHelper helper = new GsonHelper();

        String result = helper.marshal(null);

        assertEquals("null", result);
    }
}
