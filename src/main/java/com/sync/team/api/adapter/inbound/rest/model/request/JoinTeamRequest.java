package com.sync.team.api.adapter.inbound.rest.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JoinTeamRequest {
    
    @NotBlank(message = "Team ID is required")
    private String id;
    
    @NotBlank(message = "Username is required")
    private String username;
}