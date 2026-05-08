package com.sandboni.core.engine.render.file.csv;

import com.sandboni.core.engine.render.file.FileOptions;
import com.sandboni.core.engine.render.file.FileType;
import com.sandboni.core.engine.sta.graph.vertex.TestVertex;
import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RelatedTestsFileRendererTest {

    private FileOptions defaultOptions;

    @Before
    public void setUp() {
        defaultOptions = new FileOptions.FileOptionsBuilder()
                .with(fo -> {
                    fo.name = "tests.csv";
                    fo.type = FileType.CSV;
                })
                .build();
    }

    @Test
    public void testRenderHeaderHasExpectedColumns() {
        RelatedTestsFileRenderer renderer = new RelatedTestsFileRenderer();
        assertEquals("type,package,class,method,connected?\n", renderer.renderHeader());
    }

    @Test
    public void testRenderBodyForUnitTestVertexWithDottedActor() {
        RelatedTestsFileRenderer renderer = new RelatedTestsFileRenderer();
        Set<TestVertex> tests = new HashSet<>();
        tests.add(new TestVertex.Builder("com.example.MyTest", "shouldDoSomething", null).build());

        String result = renderer.renderBody(tests, defaultOptions);

        assertTrue(result.contains("UNIT,com.example,MyTest,shouldDoSomething,Y"));
    }

    @Test
    public void testRenderBodyForCucumberLikeIntegrationTest() {
        RelatedTestsFileRenderer renderer = new RelatedTestsFileRenderer();
        Set<TestVertex> tests = new HashSet<>();
        tests.add(new TestVertex.Builder("scenario without dots", "step", null).build());

        String result = renderer.renderBody(tests, defaultOptions);

        assertTrue(result.contains("INTEGRATION,scenario without dots,,,Y"));
    }

    @Test
    public void testRenderBodyMarksDisconnectedTests() {
        RelatedTestsFileRenderer renderer = new RelatedTestsFileRenderer();
        FileOptions options = new FileOptions.FileOptionsBuilder()
                .with(fo -> {
                    fo.name = "tests.csv";
                    fo.type = FileType.CSV;
                    fo.attributes = "{" + RelatedTestsFileRenderer.IS_DISCONNECTED_TESTS + ":true}";
                })
                .build();
        Set<TestVertex> tests = new HashSet<>();
        tests.add(new TestVertex.Builder("com.example.MyTest", "shouldDoSomething", null).build());

        String result = renderer.renderBody(tests, options);

        assertTrue(result.contains(",N"));
        assertFalse(result.contains(",Y"));
    }

    @Test
    public void testRenderBodySkipsIgnoredTests() {
        RelatedTestsFileRenderer renderer = new RelatedTestsFileRenderer();
        Set<TestVertex> tests = new HashSet<>();
        tests.add(new TestVertex.Builder("com.example.MyTest", "shouldDoSomething", null).withIgnore(true).build());

        String result = renderer.renderBody(tests, defaultOptions);

        // Header is present, but no test row should be rendered.
        assertEquals("type,package,class,method,connected?\n", result);
    }

    @Test
    public void testRenderBodyEmptySet() {
        RelatedTestsFileRenderer renderer = new RelatedTestsFileRenderer();
        Set<TestVertex> tests = new HashSet<>();

        String result = renderer.renderBody(tests, defaultOptions);

        assertEquals("type,package,class,method,connected?\n", result);
    }
}
