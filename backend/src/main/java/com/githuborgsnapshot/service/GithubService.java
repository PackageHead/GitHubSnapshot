package com.githuborgsnapshot.service;

import com.githuborgsnapshot.dto.GithubRepoResponse;
import com.githuborgsnapshot.dto.RepoDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j 
public class GithubService {

    private final WebClient githubWebClient;
 
    public List<RepoDto> getRepositories(String org, int limit, String sort) {
        
        log.info("Fetching new data from GitHub API for organization: {}", org);

        List<GithubRepoResponse> rawRepos = fetchFromGithub(org);

        if (rawRepos == null || rawRepos.isEmpty()) {
            log.info("No repositories found for organization: {}", org);
            return List.of();
        }

        Comparator<GithubRepoResponse> comparator;
        if ("updated".equalsIgnoreCase(sort)) {
            log.debug("Sorting by updated date.");
            comparator = Comparator.comparing(GithubRepoResponse::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        } else {
            log.debug("Sorting by stars (default).");
            comparator = Comparator.comparing(GithubRepoResponse::getStargazersCount, Comparator.nullsLast(Comparator.reverseOrder()));
        }

        List<RepoDto> result = rawRepos.stream()
            .filter(Objects::nonNull)
            .sorted(comparator)
            .limit(limit)
            .map(this::mapToDto)
            .toList();

        log.info("Successfully processed {} repositories for {} and returning {} results.", rawRepos.size(), org, result.size());
        return result;
    }
    
    private List<GithubRepoResponse> fetchFromGithub(String org) {
        return githubWebClient.get()
            .uri("/orgs/{org}/repos?per_page=100", org)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .onStatus(status -> status.is4xxClientError(), clientResponse -> {
                if (clientResponse.statusCode() == HttpStatus.NOT_FOUND) {
                    log.warn("GitHub Organization not found: {}", org);
                    return clientResponse.bodyToMono(String.class).flatMap(error ->
                            Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "GitHub Organization not found: " + org))
                    );
                }
                log.error("GitHub API returned error status: {}", clientResponse.statusCode());
                return clientResponse.bodyToMono(String.class).flatMap(error ->
                        Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "GitHub API error. Status: " + clientResponse.statusCode()))
                );
            })
            .bodyToFlux(GithubRepoResponse.class)
            .collectList()
            .block(); 
    }

    private RepoDto mapToDto(GithubRepoResponse githubRepo) {
        RepoDto dto = new RepoDto();
        dto.setName(githubRepo.getName());
        dto.setHtmlUrl(githubRepo.getHtmlUrl());
        dto.setStars(githubRepo.getStargazersCount() != null ? githubRepo.getStargazersCount() : 0L);
        dto.setForks(githubRepo.getForksCount() != null ? githubRepo.getForksCount() : 0L);
        dto.setLanguage(githubRepo.getLanguage());
        dto.setUpdatedAt(githubRepo.getUpdatedAt()); 
        dto.setDescription(githubRepo.getDescription());
        return dto;
    }
}
