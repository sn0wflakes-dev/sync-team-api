package com.sync.team.api.application.outbound.event;

import com.sync.team.api.core.domain.event.DomainEvent;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
}