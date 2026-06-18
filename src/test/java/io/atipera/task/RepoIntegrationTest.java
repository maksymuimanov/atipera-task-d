package io.atipera.task;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.StopWatch;
import org.springframework.web.context.WebApplicationContext;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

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
    private RestTestClient testClient;
    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp(WebApplicationContext webApplicationContext) {
        testClient = RestTestClient.bindToApplicationContext(webApplicationContext).build();
        this.wireMockServer.resetRequests();
    }

    @Test
    void getReposByUsername_shouldReturnExistingRepos_whenUserExists() {
        String username = "testOwner";
        GitHubRepo nonForkRepo = createRepo("nonFork", username, false);
        GitHubBranch nonForkRepoBranch1 = createBranch("nonFork1");
        GitHubBranch nonForkRepoBranch2 = createBranch("nonFork2");
        GitHubRepo forkRepo = createRepo("fork", username, true);
        GitHubBranch forkRepoBranch = createBranch("fork");

        StubUtils.stubRepos(wireMockServer, username, List.of(nonForkRepo, forkRepo));
        StubUtils.stubBranches(wireMockServer, username, nonForkRepo, List.of(nonForkRepoBranch1, nonForkRepoBranch2));
        StubUtils.stubBranches(wireMockServer, username, forkRepo, List.of(forkRepoBranch));

        StopWatch stopWatch = new StopWatch();
        TimerUtils.callWithTimer(stopWatch, () ->
                testClient.get()
                        .uri("/api/v1/repos/{username}", username)
                        .exchange())
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].repositoryName").isEqualTo(nonForkRepo.name())
                .jsonPath("$[0].ownerLogin").isEqualTo(username)
                .jsonPath("$[0].branches.size()").isEqualTo(2)
                .jsonPath("$[0].branches[0].name").isEqualTo(nonForkRepoBranch1.name())
                .jsonPath("$[0].branches[0].lastCommitSha").isEqualTo(nonForkRepoBranch1.commit().sha())
                .jsonPath("$[0].branches[1].name").isEqualTo(nonForkRepoBranch2.name())
                .jsonPath("$[0].branches[1].lastCommitSha").isEqualTo(nonForkRepoBranch2.commit().sha());
        Duration apiCallDuration = TimerUtils.fetchDuration(stopWatch);
        assertThat(apiCallDuration).isBetween(Duration.ofSeconds(2), Duration.ofSeconds(3));
        StubUtils.verifyStubRequestsCount(2);
    }

    @Test
    void getReposByUsername_shouldReturnNotFound_whenUserDoesNotExist() {
        String username = "testOwner";
        StubUtils.stubNotFoundRepos(wireMockServer, username);

        testClient.get()
                .uri("/api/v1/repos/{username}", username)
                .exchange()
                .expectStatus()
                .isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").exists();
        StubUtils.verifyStubRequestsCount(1);
    }

    private static GitHubRepo createRepo(String name, String username, boolean isFork) {
        return new GitHubRepo(name, new GitHubOwner(username), isFork);
    }

    private static GitHubBranch createBranch(String name) {
        return new GitHubBranch(name, new GitHubCommit("testSha"));
    }
}
