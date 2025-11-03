package com.githuborgsnapshot.dto;

import lombok.Data;

import java.time.OffsetDateTime;

@Data 
public class RepoDto {
    private String name;
    private String description;
    private String htmlUrl;
    private String language;
    private Long stars;
    private Long forks;

    private OffsetDateTime updatedAt; 
}
