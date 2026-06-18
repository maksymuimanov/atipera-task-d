package io.atipera.task;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/{version}/repos", version = "1")
@RequiredArgsConstructor
public class RepoController {
    private final GitHubService gitHubService;

    @GetMapping("/{username}")
    public List<RepoResponse> getReposByUsername(@PathVariable String username) {
        return gitHubService.fetchReposByUsername(username);
    }
}
