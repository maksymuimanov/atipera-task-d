package io.atipera.task;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface GitHubMapper {
    @Mapping(target = "repositoryName", source = "repo.name")
    @Mapping(target = "ownerLogin", source = "repo.owner.login")
    @Mapping(target = "branches", source = "branches")
    RepoResponse toRepoResponse(GitHubRepo repo, List<GitHubBranch> branches);

    @Mapping(target = "name", source = "branch.name")
    @Mapping(target = "lastCommitSha", source = "branch.commit.sha")
    BranchResponse toBranchResponse(GitHubBranch branch);
}
