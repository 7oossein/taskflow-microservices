package com.taskflow.authservice.client;

import com.taskflow.authservice.service.JwtService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TaskServiceClient {

    private final RestClient restClient;
    private final JwtService jwtService;

    public TaskServiceClient(
            RestClient.Builder builder,
            JwtService jwtService
    ) {
        this.restClient = builder
                .baseUrl("http://task-service")
                .build();

        this.jwtService = jwtService;
    }

    public void supprimerToutesLesTaches(String username) {

        String token = jwtService.genererTokenService();

        restClient.delete()
                .uri("/taches/utilisateur/{username}", username)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .retrieve()
                .toBodilessEntity();
    }
    public void modifierUsername(
            String ancienUsername,
            String nouveauUsername
    ) {
        String token = jwtService.genererTokenService();

        restClient.patch()
                .uri("/taches/utilisateur/{username}/username", ancienUsername)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.TEXT_PLAIN)
                .body(nouveauUsername)
                .retrieve()
                .toBodilessEntity();
    }
}