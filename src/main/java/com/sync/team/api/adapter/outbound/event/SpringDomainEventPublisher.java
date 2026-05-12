package com.sync.team.api.adapter.outbound.event;

import com.sync.team.api.application.outbound.event.DomainEventPublisher;
import com.sync.team.api.core.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpringDomainEventPublisher implements DomainEventPublisher {
    
    private final ApplicationEventPublisher eventPublisher;
    
    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: {}", event.getClass().getSimpleName());
        eventPublisher.publishEvent(event);
        log.debug("Domain event published successfully: {}", event.getClass().getSimpleName());
    }
}