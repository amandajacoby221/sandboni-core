package com.sandboni.core.scm.resolvers;

import com.sandboni.core.scm.GitRepository;
import com.sandboni.core.scm.exception.SourceControlException;
import com.sandboni.core.scm.revision.DiffConstants;
import com.sandboni.core.scm.revision.RevisionScope;
import com.sandboni.core.scm.utils.GitHelper;
import org.eclipse.jgit.lib.*;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RevisionResolverTest {
    private RevisionResolver revisionResolver;
    private Repository realRepository;

    @Before
    public void before() {
        realRepository = GitRepository.buildRepository(GitHelper.openCurrentFolder());
        revisionResolver = new RevisionResolver(realRepository);
    }

    // --- Existing tests ---

    @Test(expected = SourceControlException.class)
    public void testFromIsNull() throws SourceControlException {
        revisionResolver.resolve(null, DiffConstants.LOCAL_CHANGES_NOT_COMMITTED);
    }

    @Test(expected = SourceControlException.class)
    public void testToIsNull() throws SourceControlException {
        revisionResolver.resolve(DiffConstants.LATEST_COMMIT, null);
    }

    @Test(expected = SourceControlException.class)
    public void testInvalidCommit() throws SourceControlException {
        revisionResolver.resolve("AAAAAA", DiffConstants.LOCAL_CHANGES_NOT_COMMITTED);
    }

    @Test
    public void testLatestPushAndUncommitted() throws SourceControlException {
        RevisionScope<ObjectId> scope = revisionResolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LOCAL_CHANGES_NOT_COMMITTED);
        assertNotNull(scope);
        assertNotNull(scope.getFrom());
        assertNotEquals(ObjectId.zeroId(), scope.getFrom());
        assertNotNull(scope.getTo());
        assertEquals(ObjectId.zeroId(), scope.getTo());
    }

    @Test
    public void testCommitAndUncommitted() throws SourceControlException {
        RevisionScope<ObjectId> scope = revisionResolver.resolve("fc776fe5e50", DiffConstants.LOCAL_CHANGES_NOT_COMMITTED);
        assertNotNull(scope);
        assertNotNull(scope.getFrom());
        assertNotEquals(ObjectId.zeroId(), scope.getFrom());
        assertTrue(scope.getFrom().toString().contains("fc776fe5e50"));
        assertNotNull(scope.getTo());
        assertEquals(ObjectId.zeroId(), scope.getTo());
    }

    // --- LATEST_COMMIT resolution ---

    @Test
    public void testLatestCommitResolution() throws SourceControlException {
        RevisionScope<ObjectId> scope = revisionResolver.resolve(DiffConstants.LATEST_COMMIT, DiffConstants.LATEST_COMMIT);
        assertNotNull(scope);
        assertNotNull(scope.getFrom());
        assertNotEquals(ObjectId.zeroId(), scope.getFrom());
        assertNotNull(scope.getTo());
        assertEquals(scope.getFrom(), scope.getTo());
    }

    // --- Both null inputs ---

    @Test(expected = SourceControlException.class)
    public void testBothNull() throws SourceControlException {
        revisionResolver.resolve(null, null);
    }

    // --- Tag resolution (refs/ prefix) ---

    @Test(expected = SourceControlException.class)
    public void testTagRefNonExistent() throws SourceControlException {
        revisionResolver.resolve(Constants.R_REFS + "tags/nonexistent-tag-xyz", DiffConstants.LATEST_COMMIT);
    }

    // --- Validate: from resolves to null ---

    @Test(expected = SourceControlException.class)
    public void testResolveFromReturnsNull() throws Exception {
        Repository mockRepo = mock(Repository.class);
        when(mockRepo.resolve(anyString())).thenReturn(null);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve("nonexistent-ref", DiffConstants.LATEST_COMMIT);
    }

    // --- Validate: to resolves to null ---

    @Test(expected = SourceControlException.class)
    public void testResolveToReturnsNull() throws Exception {
        Repository mockRepo = mock(Repository.class);
        ObjectId validId = ObjectId.fromString("fc776fe5e50c0e84a31a82e0429f5c358ff1c31c");
        when(mockRepo.resolve("fc776fe5e50")).thenReturn(validId);
        when(mockRepo.resolve("nonexistent")).thenReturn(null);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve("fc776fe5e50", "nonexistent");
    }

    // --- Exception in resolve wraps as SourceControlException (catch block L48-49) ---

    @Test(expected = SourceControlException.class)
    public void testResolveWrapsIOException() throws Exception {
        Repository mockRepo = mock(Repository.class);
        when(mockRepo.resolve(anyString())).thenThrow(new IOException("simulated IO error"));
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve(DiffConstants.LATEST_COMMIT, DiffConstants.LATEST_COMMIT);
    }

    // --- Tag resolution via refs/ prefix using real repo with a lightweight tag ---

    @Test
    public void testTagResolutionSuccess() throws Exception {
        ObjectId headId = realRepository.resolve(Constants.HEAD);
        assertNotNull("HEAD must resolve for this test", headId);
        String tagName = "test-tag-for-resolver-" + System.nanoTime();
        String fullRef = Constants.R_TAGS + tagName;
        RefUpdate ru = realRepository.updateRef(fullRef);
        ru.setNewObjectId(headId);
        ru.setForceUpdate(true);
        ru.update();
        try {
            RevisionScope<ObjectId> scope = revisionResolver.resolve(fullRef, DiffConstants.LATEST_COMMIT);
            assertNotNull(scope);
            assertEquals(headId, scope.getFrom());
            assertEquals(headId, scope.getTo());
        } finally {
            RefUpdate cleanup = realRepository.updateRef(fullRef);
            cleanup.setForceUpdate(true);
            cleanup.delete();
        }
    }

    // --- getRemoteBranch: trackedBranch is null, tryResolveBranch succeeds ---

    @Test
    public void testLatestPushFallbackBranchResolvable() throws Exception {
        Repository mockRepo = mock(Repository.class);
        StoredConfig mockConfig = mock(StoredConfig.class);
        when(mockRepo.getBranch()).thenReturn("feature-branch");
        when(mockRepo.getConfig()).thenReturn(mockConfig);
        when(mockConfig.getString("branch", "feature-branch", "remote")).thenReturn(null);
        when(mockConfig.getString("branch", "feature-branch", "merge")).thenReturn(null);
        ObjectId branchId = ObjectId.fromString("fc776fe5e50c0e84a31a82e0429f5c358ff1c31c");
        when(mockRepo.resolve("feature-branch")).thenReturn(branchId);
        when(mockRepo.resolve(Constants.HEAD)).thenReturn(branchId);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        RevisionScope<ObjectId> scope = resolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LATEST_COMMIT);
        assertNotNull(scope);
        assertEquals(branchId, scope.getFrom());
    }

    // --- getRemoteBranch: trackedBranch is null, tryResolveBranch fails, fetch is null ---

    @Test(expected = SourceControlException.class)
    public void testLatestPushFallbackFetchNull() throws Exception {
        Repository mockRepo = mock(Repository.class);
        StoredConfig mockConfig = mock(StoredConfig.class);
        when(mockRepo.getBranch()).thenReturn("orphan-branch");
        when(mockRepo.getConfig()).thenReturn(mockConfig);
        when(mockConfig.getString("branch", "orphan-branch", "remote")).thenReturn(null);
        when(mockConfig.getString("branch", "orphan-branch", "merge")).thenReturn(null);
        when(mockRepo.resolve("orphan-branch")).thenReturn(null);
        when(mockConfig.getString("remote", Constants.DEFAULT_REMOTE_NAME, "fetch")).thenReturn(null);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LATEST_COMMIT);
    }

    // --- getRemoteBranch: trackedBranch is null, tryResolveBranch fails, fetch is empty ---

    @Test(expected = SourceControlException.class)
    public void testLatestPushFallbackFetchEmpty() throws Exception {
        Repository mockRepo = mock(Repository.class);
        StoredConfig mockConfig = mock(StoredConfig.class);
        when(mockRepo.getBranch()).thenReturn("orphan-branch");
        when(mockRepo.getConfig()).thenReturn(mockConfig);
        when(mockConfig.getString("branch", "orphan-branch", "remote")).thenReturn(null);
        when(mockConfig.getString("branch", "orphan-branch", "merge")).thenReturn(null);
        when(mockRepo.resolve("orphan-branch")).thenReturn(null);
        when(mockConfig.getString("remote", Constants.DEFAULT_REMOTE_NAME, "fetch")).thenReturn("");
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LATEST_COMMIT);
    }

    // --- tryGetRemoteOriginBranch: fetch present but no refs/remotes/origin/ match ---

    @Test(expected = SourceControlException.class)
    public void testLatestPushFallbackFetchNoRemoteOriginMatch() throws Exception {
        Repository mockRepo = mock(Repository.class);
        StoredConfig mockConfig = mock(StoredConfig.class);
        when(mockRepo.getBranch()).thenReturn("orphan-branch");
        when(mockRepo.getConfig()).thenReturn(mockConfig);
        when(mockConfig.getString("branch", "orphan-branch", "remote")).thenReturn(null);
        when(mockConfig.getString("branch", "orphan-branch", "merge")).thenReturn(null);
        when(mockRepo.resolve("orphan-branch")).thenReturn(null);
        when(mockConfig.getString("remote", Constants.DEFAULT_REMOTE_NAME, "fetch")).thenReturn("+refs/heads/*:refs/remotes/upstream/*");
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LATEST_COMMIT);
    }

    // --- tryGetRemoteOriginBranch: fetch with refs/remotes/origin/ match, with wildcard ---

    @Test
    public void testLatestPushFallbackFetchWithWildcard() throws Exception {
        Repository mockRepo = mock(Repository.class);
        StoredConfig mockConfig = mock(StoredConfig.class);
        when(mockRepo.getBranch()).thenReturn("main");
        when(mockRepo.getConfig()).thenReturn(mockConfig);
        when(mockConfig.getString("branch", "main", "remote")).thenReturn(null);
        when(mockConfig.getString("branch", "main", "merge")).thenReturn(null);
        when(mockRepo.resolve("main")).thenReturn(null);
        when(mockConfig.getString("remote", Constants.DEFAULT_REMOTE_NAME, "fetch")).thenReturn("+refs/heads/*:refs/remotes/origin/*");
        ObjectId resolvedId = ObjectId.fromString("fc776fe5e50c0e84a31a82e0429f5c358ff1c31c");
        when(mockRepo.resolve("refs/remotes/origin/main")).thenReturn(resolvedId);
        when(mockRepo.resolve(Constants.HEAD)).thenReturn(resolvedId);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        RevisionScope<ObjectId> scope = resolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LATEST_COMMIT);
        assertNotNull(scope);
        assertEquals(resolvedId, scope.getFrom());
    }

    // --- tryGetRemoteOriginBranch: fetch with refs/remotes/origin/ match, no wildcard ---

    @Test
    public void testLatestPushFallbackFetchWithoutWildcard() throws Exception {
        Repository mockRepo = mock(Repository.class);
        StoredConfig mockConfig = mock(StoredConfig.class);
        when(mockRepo.getBranch()).thenReturn("main");
        when(mockRepo.getConfig()).thenReturn(mockConfig);
        when(mockConfig.getString("branch", "main", "remote")).thenReturn(null);
        when(mockConfig.getString("branch", "main", "merge")).thenReturn(null);
        when(mockRepo.resolve("main")).thenReturn(null);
        when(mockConfig.getString("remote", Constants.DEFAULT_REMOTE_NAME, "fetch")).thenReturn("+refs/heads/main:refs/remotes/origin/main");
        ObjectId resolvedId = ObjectId.fromString("fc776fe5e50c0e84a31a82e0429f5c358ff1c31c");
        when(mockRepo.resolve("refs/remotes/origin/main")).thenReturn(resolvedId);
        when(mockRepo.resolve(Constants.HEAD)).thenReturn(resolvedId);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        RevisionScope<ObjectId> scope = resolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LATEST_COMMIT);
        assertNotNull(scope);
        assertEquals(resolvedId, scope.getFrom());
    }

    // --- Commit SHA to commit SHA (both valid) ---

    @Test
    public void testCommitToCommitResolution() throws SourceControlException {
        RevisionScope<ObjectId> scope = revisionResolver.resolve("fc776fe5e50", "e6f7c3d2954d6");
        assertNotNull(scope);
        assertNotNull(scope.getFrom());
        assertNotNull(scope.getTo());
        assertNotEquals(ObjectId.zeroId(), scope.getFrom());
        assertNotEquals(ObjectId.zeroId(), scope.getTo());
        assertNotEquals(scope.getFrom(), scope.getTo());
    }

    // --- getCommitOrTag: non-refs key resolves via repository.resolve ---

    @Test
    public void testCommitShaResolution() throws Exception {
        Repository mockRepo = mock(Repository.class);
        ObjectId commitId = ObjectId.fromString("fc776fe5e50c0e84a31a82e0429f5c358ff1c31c");
        ObjectId headId = ObjectId.fromString("e6f7c3d2954d6e7b138efb09e567e0c2b9a3d4f1");
        when(mockRepo.resolve("fc776fe5e50")).thenReturn(commitId);
        when(mockRepo.resolve(Constants.HEAD)).thenReturn(headId);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        RevisionScope<ObjectId> scope = resolver.resolve("fc776fe5e50", DiffConstants.LATEST_COMMIT);
        assertNotNull(scope);
        assertEquals(commitId, scope.getFrom());
        assertEquals(headId, scope.getTo());
    }

    // --- Validate: from equals zeroId ---

    @Test(expected = SourceControlException.class)
    public void testValidateFromIsZeroId() throws Exception {
        Repository mockRepo = mock(Repository.class);
        when(mockRepo.resolve(Constants.HEAD)).thenReturn(ObjectId.zeroId());
        ObjectId validTo = ObjectId.fromString("e6f7c3d2954d6e7b138efb09e567e0c2b9a3d4f1");
        when(mockRepo.resolve("some-ref")).thenReturn(validTo);
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve(DiffConstants.LATEST_COMMIT, "some-ref");
    }

    // --- Tag resolution with NullPointerException (exactRef returns null for nonexistent tag) ---

    @Test(expected = SourceControlException.class)
    public void testTagResolutionNullRef() throws Exception {
        revisionResolver.resolve(Constants.R_REFS + "tags/definitely-nonexistent-tag-" + System.nanoTime(), DiffConstants.LATEST_COMMIT);
    }

    // --- getBranch throws IOException (catch block L48-49) ---

    @Test(expected = SourceControlException.class)
    public void testLatestPushGetBranchThrowsIOException() throws Exception {
        Repository mockRepo = mock(Repository.class);
        when(mockRepo.getBranch()).thenThrow(new IOException("branch lookup failed"));
        RevisionResolver resolver = new RevisionResolver(mockRepo);
        resolver.resolve(DiffConstants.LATEST_PUSH, DiffConstants.LATEST_COMMIT);
    }
}
