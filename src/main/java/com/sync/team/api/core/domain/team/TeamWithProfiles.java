package com.sync.team.api.core.domain.team;

import java.util.List;

public record TeamWithProfiles(
    Team team,
    List<String> memberProfileUrls
) {
}