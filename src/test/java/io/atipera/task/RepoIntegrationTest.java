package io.atipera.task;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.Duration;
import java.util.List;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(
        name = RepoIntegrationTest.GITHUB,
        baseUrlProperties = RepoIntegrationTest.GITHUB_BASE_URL_PROPERTY
))
class RepoIntegrationTest {
    static final String GITHUB = "github";
    static final String GITHUB_BASE_URL_PROPERTY = "github.base-url";
    @InjectWireMock(GITHUB)
    private WireMockServer wireMockServer;
    @Autowired
    private RestTestClient testClient;

    @BeforeEach
    void setUp() {
        this.wireMockServer.resetRequests();
    }

    @Test
    void getReposByUsername_shouldReturnExistingRepos_whenUserExists() {
        final var nonForkRepo = createRepo("nonFork", false);
        final var nonForkRepoBranch1 = createBranch("nonFork1");
        final var nonForkRepoBranch2 = createBranch("nonFork2");
        final var forkRepo = createRepo("fork", true);
        final var forkRepoBranch = createBranch("fork");

        StubUtils.stubRepos(wireMockServer, List.of(nonForkRepo, forkRepo));
        StubUtils.stubBranches(wireMockServer, nonForkRepo, List.of(nonForkRepoBranch1, nonForkRepoBranch2));
        StubUtils.stubBranches(wireMockServer, forkRepo, List.of(forkRepoBranch));

        TimerUtils.assertThatApiCallDurationBetween(this::callGetReposByUsername,
                        Duration.ofSeconds(2), Duration.ofSeconds(3))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].repositoryName").isEqualTo(nonForkRepo.name())
                .jsonPath("$[0].ownerLogin").isEqualTo("testOwner")
                .jsonPath("$[0].branches.size()").isEqualTo(2)
                .jsonPath("$[0].branches[0].name").isEqualTo(nonForkRepoBranch1.name())
                .jsonPath("$[0].branches[0].lastCommitSha").isEqualTo(nonForkRepoBranch1.commit().sha())
                .jsonPath("$[0].branches[1].name").isEqualTo(nonForkRepoBranch2.name())
                .jsonPath("$[0].branches[1].lastCommitSha").isEqualTo(nonForkRepoBranch2.commit().sha());
        StubUtils.verifyStubRequestsCount(2);
    }

    @Test
    void getReposByUsername_shouldReturnEmptyList_whenUserHasNoRepos() {
        StubUtils.stubRepos(wireMockServer, List.of());

        callGetReposByUsername()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.size()").isEqualTo(0);
        StubUtils.verifyStubRequestsCount(1);
    }

    @Test
    void getReposByUsername_shouldReturnNotFound_whenUserDoesNotExist() {
        StubUtils.stubNotFoundRepos(wireMockServer);

        callGetReposByUsername()
                .expectStatus()
                .isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").exists();
        StubUtils.verifyStubRequestsCount(1);
    }

    private RestTestClient.ResponseSpec callGetReposByUsername() {
        return testClient.get()
                .uri("/api/v1/repos/testOwner")
                .exchange();
    }

    private static GitHubRepo createRepo(final String name, final boolean isFork) {
        return new GitHubRepo(name, new GitHubOwner("testOwner"), isFork);
    }

    private static GitHubBranch createBranch(final String name) {
        final var gitHubCommit = new GitHubCommit("testSha");
        return new GitHubBranch(name, gitHubCommit);
    }
}
