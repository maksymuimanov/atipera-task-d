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
    private static final String GITHUB_USER_REPOS_URL = "/users/%s/repos";
    private static final String GITHUB_REPO_BRANCHES_URL = "/repos/%s/%s/branches";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @SneakyThrows
    static void stubRepos(WireMockServer wireMockServer, String username, List<GitHubRepo> repos) {
        stubGetUrl(wireMockServer, GITHUB_USER_REPOS_URL.formatted(username), okJson(OBJECT_MAPPER.writeValueAsString(repos)));
    }

    @SneakyThrows
    static void stubBranches(WireMockServer wireMockServer, String username, GitHubRepo repo, List<GitHubBranch> branches) {
        stubGetUrl(wireMockServer, GITHUB_REPO_BRANCHES_URL.formatted(username, repo.name()), okJson(OBJECT_MAPPER.writeValueAsString(branches)));
    }

    static void stubNotFoundRepos(WireMockServer wireMockServer, String username) {
        stubGetNotFoundUrl(wireMockServer, GITHUB_USER_REPOS_URL.formatted(username));
    }

    static void stubGetNotFoundUrl(WireMockServer wireMockServer, String urlPattern) {
        wireMockServer.stubFor(get(urlEqualTo(urlPattern))
                .willReturn(notFound()));
    }

    static void stubGetUrl(WireMockServer wireMockServer, String urlPattern, ResponseDefinitionBuilder response) {
        wireMockServer.stubFor(get(urlEqualTo(urlPattern))
                .willReturn(response.withFixedDelay(1000)));
    }

    static void verifyStubRequestsCount(int count) {
        verify(count, getRequestedFor(urlMatching(".*")));
    }
}
