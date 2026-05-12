package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenerateOtpResponse {
    private String email;
    private String message;
    private int expirationMinutes;
}