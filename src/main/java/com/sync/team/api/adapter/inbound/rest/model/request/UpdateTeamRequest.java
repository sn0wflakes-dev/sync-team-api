package com.sync.team.api.adapter.inbound.rest.model.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTeamRequest {
    
    @Size(max = 100, message = "Team name must not exceed 100 characters")
    private String teamName;
    
    @Size(max = 1000, message = "Team description must not exceed 1000 characters")
    private String teamDescription;
    
    @Size(max = 1000, message = "Requirements must not exceed 1000 characters")
    private String requirements;
    
    @Size(max = 200, message = "Tag must not exceed 200 characters")
    private String tag;
}