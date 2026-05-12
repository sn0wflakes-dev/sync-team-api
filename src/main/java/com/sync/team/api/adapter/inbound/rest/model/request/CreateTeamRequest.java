package com.sync.team.api.adapter.inbound.rest.model.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateTeamRequest {
    
    @NotBlank(message = "Team name is required")
    @Size(max = 100, message = "Team name must not exceed 100 characters")
    private String teamName;
    
    @NotBlank(message = "Team description is required")
    @Size(max = 1000, message = "Team description must not exceed 1000 characters")
    private String teamDescription;
    
    @Min(value = 2, message = "Team count must be at least 2")
    @Max(value = 20, message = "Team count must not exceed 20")
    private Integer teamCount;
    
    @NotBlank(message = "Requirements is required")
    @Size(max = 1000, message = "Requirements must not exceed 1000 characters")
    private String requirements;
    
    @NotBlank(message = "Tag is required")
    @Size(max = 200, message = "Tag must not exceed 200 characters")
    private String tag;
}