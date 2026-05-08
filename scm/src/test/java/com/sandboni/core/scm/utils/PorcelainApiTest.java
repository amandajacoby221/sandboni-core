package com.sandboni.core.scm.utils;

import com.sandboni.core.scm.exception.SourceControlRuntimeException;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.Repository;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

public class PorcelainApiTest {

    @Test
    public void testCallReturnsActionResult() {
        Repository repository = mock(Repository.class);

        String result = PorcelainApi.call(repository, (ThrowingFunction<Git, String>) git -> "ok");

        assertEquals("ok", result);
    }

    @Test
    public void testCallPassesNonNullGitInstance() {
        Repository repository = mock(Repository.class);

        Git[] captured = new Git[1];
        PorcelainApi.call(repository, (ThrowingFunction<Git, Object>) git -> {
            captured[0] = git;
            return null;
        });

        assertNotNull(captured[0]);
    }

    @Test(expected = SourceControlRuntimeException.class)
    public void testCallWrapsCheckedExceptionInRuntimeException() {
        Repository repository = mock(Repository.class);

        PorcelainApi.call(repository, (ThrowingFunction<Git, Object>) git -> {
            throw new Exception("boom");
        });
    }

    @Test(expected = SourceControlRuntimeException.class)
    public void testCallWrapsRuntimeExceptionInSourceControlRuntimeException() {
        Repository repository = mock(Repository.class);

        PorcelainApi.call(repository, (ThrowingFunction<Git, Object>) git -> {
            throw new IllegalStateException("runtime boom");
        });
    }
}
