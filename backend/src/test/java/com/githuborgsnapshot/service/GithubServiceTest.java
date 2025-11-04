package com.githuborgsnapshot.service;

import com.githuborgsnapshot.dto.GithubRepoResponse;
import com.githuborgsnapshot.dto.RepoDto;
import com.githuborgsnapshot.service.GithubService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

class GithubServiceTest {

    private GithubService githubService;

    @BeforeEach
    void setUp() {
        WebClient webClient = Mockito.mock(WebClient.class, RETURNS_DEEP_STUBS);
        githubService = new GithubService(webClient);
    }

    @Test
    void mapToDto_ShouldMapFieldsCorrectly() throws Exception {
        GithubRepoResponse repo = new GithubRepoResponse();
        repo.setName("test-repo");
        repo.setDescription("A test repo");
        repo.setHtmlUrl("https://github.com/test/test-repo");
        repo.setLanguage("Java");
        repo.setStargazersCount(42L);
        repo.setForksCount(5L);
        repo.setUpdatedAt(OffsetDateTime.now());

        var method = GithubService.class.getDeclaredMethod("mapToDto", GithubRepoResponse.class);
        method.setAccessible(true);
        RepoDto dto = (RepoDto) method.invoke(githubService, repo);

        assertEquals("test-repo", dto.getName());
        assertEquals("Java", dto.getLanguage());
        assertEquals(42L, dto.getStars());
    }

    @Test
    void getRepositories_ShouldReturnSortedListByStars() {
        GithubRepoResponse repo1 = new GithubRepoResponse();
        repo1.setName("a"); repo1.setStargazersCount(10L);
        GithubRepoResponse repo2 = new GithubRepoResponse();
        repo2.setName("b"); repo2.setStargazersCount(50L);

        GithubService service = spy(githubService);
        doReturn(List.of(repo1, repo2)).when(service).fetchFromGithub("org");

        List<RepoDto> result = service.getRepositories("org", 2, "stars");

        assertEquals(2, result.size());
        assertEquals("b", result.get(0).getName());
    }

    @Test
    void getRepositories_ShouldReturnEmpty_WhenOrgNotExist() {
        WebClient webClient = mock(WebClient.class, RETURNS_DEEP_STUBS);
        GithubService service = new GithubService(webClient);

        GithubService spyService = spy(service);
        doReturn(List.of()).when(spyService).fetchFromGithub("unknown-org");

        var result = spyService.getRepositories("unknown-org", 5, "stars");

        assertThat(result).isEmpty();
    }
}
