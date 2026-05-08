package com.sandboni.core.engine.render.file.csv;

import com.sandboni.core.engine.exception.RendererException;
import com.sandboni.core.engine.render.file.FileOptions;
import com.sandboni.core.engine.render.file.FileType;
import com.sandboni.core.engine.sta.graph.vertex.TestVertex;
import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CSVFileStrategyTest {

    private FileOptions fileOptions;
    private Set<TestVertex> tests;

    @Before
    public void setUp() {
        fileOptions = new FileOptions.FileOptionsBuilder()
                .with(fo -> {
                    fo.name = "out.csv";
                    fo.type = FileType.CSV;
                })
                .build();

        tests = new HashSet<>();
        tests.add(new TestVertex.Builder("com.example.MyTest", "shouldDoSomething", null).build());
    }

    @Test
    public void testRenderDelegatesToRenderer() throws RendererException {
        CSVFileStrategy<Set<TestVertex>> strategy = new CSVFileStrategy<>(tests, new RelatedTestsFileRenderer(), fileOptions);

        String rendered = strategy.render();

        assertNotNull(rendered);
        assertTrue(rendered.startsWith("type,package,class,method,connected?\n"));
    }

    @Test
    public void testRenderWithEmptyCollectionReturnsHeaderOnly() throws RendererException {
        CSVFileStrategy<Set<TestVertex>> strategy = new CSVFileStrategy<>(new HashSet<>(), new RelatedTestsFileRenderer(), fileOptions);

        String rendered = strategy.render();

        assertNotNull(rendered);
        assertTrue(rendered.equals("type,package,class,method,connected?\n"));
    }

    @Test
    public void testRenderIncludesTestData() throws RendererException {
        CSVFileStrategy<Set<TestVertex>> strategy = new CSVFileStrategy<>(tests, new RelatedTestsFileRenderer(), fileOptions);

        String rendered = strategy.render();

        assertTrue(rendered.contains("com.example"));
        assertTrue(rendered.contains("MyTest"));
        assertTrue(rendered.contains("shouldDoSomething"));
    }
}
