package com.githuborgsnapshot.controller;

import com.githuborgsnapshot.dto.RepoDto;
import com.githuborgsnapshot.service.GithubService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RepoController.class)
class RepoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GithubService githubService;

    @Test
    void healthEndpoint_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"));
    }

    @Test
    void getOrganizationRepos_ShouldReturnList() throws Exception {
        RepoDto repo = new RepoDto();
        repo.setName("demo");
        Mockito.when(githubService.getRepositories(anyString(), anyInt(), anyString()))
                .thenReturn(List.of(repo));

        mockMvc.perform(get("/api/org/testorg/repos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("demo"));
    }

    @Test
    void getOrganizationRepos_InvalidSort_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/org/testorg/repos?sort=invalid"))
                .andExpect(status().isBadRequest());
    }
}
