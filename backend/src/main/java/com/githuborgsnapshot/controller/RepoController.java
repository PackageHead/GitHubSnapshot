package com.githuborgsnapshot.controller;

import com.githuborgsnapshot.dto.RepoDto;
import com.githuborgsnapshot.service.GithubService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j 
public class RepoController {

  private final GithubService githubService; 
 
  @GetMapping("/health")
  public Status getHealth() {
        log.info("API Health check successful."); 
    return new Status("OK");
  }

  @GetMapping("/org/{org}/repos")
  public List<RepoDto> getOrganizationRepos( 
           @PathVariable String org,
           @RequestParam(defaultValue = "5") @Min(1) @Max(20) int limit,
           @RequestParam(defaultValue = "stars") String sort) {

        log.info("Received request for organization: {}, limit: {}, sort: {}", org, limit, sort);

    if (!"stars".equalsIgnoreCase(sort) && !"updated".equalsIgnoreCase(sort)) {
            log.warn("Invalid sort parameter provided: {}", sort); 
           throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort parameter. Must be 'stars' or 'updated'.");
    }

    return githubService.getRepositories(org, limit, sort);
  }

  @Data
  private static class Status {
    private final String status;
  }
}
