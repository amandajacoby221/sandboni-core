package com.sandboni.core.scm.utils;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RawUtilTest {

    @Test
    public void testGetIntRangeReturnsAllValuesInRange() {
        Set<Integer> range = RawUtil.getIntRange(1, 5);
        assertEquals(4, range.size());
        assertTrue(range.contains(1));
        assertTrue(range.contains(2));
        assertTrue(range.contains(3));
        assertTrue(range.contains(4));
    }

    @Test
    public void testGetIntRangeWithEmptyRange() {
        Set<Integer> range = RawUtil.getIntRange(5, 5);
        assertTrue(range.isEmpty());
    }

    @Test
    public void testGetIntRangeWithSingleValue() {
        Set<Integer> range = RawUtil.getIntRange(3, 4);
        assertEquals(1, range.size());
        assertTrue(range.contains(3));
    }

    @Test
    public void testGrepKeysExtractsKeysFromChangedLines() {
        String text = "key1=value1\nkey2=value2\nkey3=value3";
        Set<Integer> changedLines = new HashSet<>();
        changedLines.add(1);
        changedLines.add(3);

        Set<String> keys = RawUtil.grepKeys(text, changedLines);

        assertEquals(2, keys.size());
        assertTrue(keys.contains("key1"));
        assertTrue(keys.contains("key3"));
    }

    @Test
    public void testGrepKeysSkipsCommentedLines() {
        String text = "#commented=value1\nkey2=value2\n!alsoComment=value3";
        Set<Integer> changedLines = new HashSet<>();
        changedLines.add(1);
        changedLines.add(2);
        changedLines.add(3);

        Set<String> keys = RawUtil.grepKeys(text, changedLines);

        assertEquals(1, keys.size());
        assertTrue(keys.contains("key2"));
    }

    @Test
    public void testGrepKeysIgnoresOutOfRangeLineNumbers() {
        String text = "key1=value1\nkey2=value2";
        Set<Integer> changedLines = new HashSet<>();
        changedLines.add(1);
        changedLines.add(99);

        Set<String> keys = RawUtil.grepKeys(text, changedLines);

        assertEquals(1, keys.size());
        assertTrue(keys.contains("key1"));
    }

    @Test
    public void testGrepKeysIgnoresLinesWithoutEqualsSign() {
        String text = "noEqualsSign\nkey2=value2";
        Set<Integer> changedLines = new HashSet<>();
        changedLines.add(1);
        changedLines.add(2);

        Set<String> keys = RawUtil.grepKeys(text, changedLines);

        assertEquals(1, keys.size());
        assertTrue(keys.contains("key2"));
    }

    @Test
    public void testGrepKeysWithEmptyChangedLines() {
        String text = "key1=value1\nkey2=value2";
        Set<Integer> changedLines = new HashSet<>();

        Set<String> keys = RawUtil.grepKeys(text, changedLines);

        assertTrue(keys.isEmpty());
    }

    @Test
    public void testGetFullClassPathWithNullContent() {
        String result = RawUtil.getFullClassPath(null, "src/main/java/com/example/Foo.java");
        assertEquals("com/example/Foo.java", result);
    }

    @Test
    public void testGetFullClassPathWithoutPackageDeclaration() {
        String content = "public class Foo {}";
        String result = RawUtil.getFullClassPath(content, "src/main/java/com/example/Foo.java");
        assertEquals("com/example/Foo.java", result);
    }

    @Test
    public void testGetFullClassPathWithPackageDeclaration() {
        String content = "package com.example;\npublic class Foo {}";
        String result = RawUtil.getFullClassPath(content, "some/prefix/com/example/Foo.java");
        assertEquals("com/example/Foo.java", result);
    }

    @Test
    public void testGetFullClassPathWhenPackageNotInPath() {
        String content = "package com.other;\npublic class Foo {}";
        String result = RawUtil.getFullClassPath(content, "weird/path/Foo.java");
        // When the derived package path is not a substring of the original
        // path, the implementation appends the Java extension to the
        // reconstructed package name.
        assertEquals("com/other/Foo.java.java", result);
    }

    @Test
    public void testGetFullClassPathWithTestPath() {
        String result = RawUtil.getFullClassPath(null, "src/test/java/com/example/FooTest.java");
        assertEquals("com/example/FooTest.java", result);
    }
}
