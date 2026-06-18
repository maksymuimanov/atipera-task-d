package io.atipera.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@UtilityClass
class StubUtils {
    private static final String GITHUB_USER_REPOS_URL = "/users/testOwner/repos";
    private static final String GITHUB_REPO_BRANCHES_URL = "/repos/testOwner/%s/branches";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @SneakyThrows
    static void stubRepos(
            final WireMockServer wireMockServer,
            final List<GitHubRepo> repos
    ) {
        stubGetUrl(wireMockServer, GITHUB_USER_REPOS_URL, okJson(OBJECT_MAPPER.writeValueAsString(repos)));
    }

    @SneakyThrows
    static void stubBranches(
            final WireMockServer wireMockServer,
            final GitHubRepo repo,
            final List<GitHubBranch> branches
    ) {
        stubGetUrl(wireMockServer, GITHUB_REPO_BRANCHES_URL.formatted(repo.name()), okJson(OBJECT_MAPPER.writeValueAsString(branches)));
    }

    static void stubNotFoundRepos(final WireMockServer wireMockServer) {
        wireMockServer.stubFor(get(urlEqualTo(StubUtils.GITHUB_USER_REPOS_URL))
                .willReturn(notFound()));
    }

    static void stubGetUrl(
            final WireMockServer wireMockServer,
            final String urlPattern,
            final ResponseDefinitionBuilder response
    ) {
        final var oneSecond = 1000;
        wireMockServer.stubFor(get(urlEqualTo(urlPattern))
                .willReturn(response.withFixedDelay(oneSecond)));
    }

    static void verifyStubRequestsCount(final int count) {
        verify(count, getRequestedFor(urlMatching(".*")));
    }
}
