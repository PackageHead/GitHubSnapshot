package com.githuborgsnapshot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.OffsetDateTime; 

@Data
public class GithubRepoResponse {
    private String name;
    private String description;
    @JsonProperty("html_url")
    private String htmlUrl;
    private String language;
    @JsonProperty("stargazers_count")
    private Long stargazersCount;
    @JsonProperty("forks_count")
    private Long forksCount;
    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt; 
}
