package io.github.parimaladini.domain.common;

import java.time.Instant;

/**
 * Marker interface for all domain events in the platform.
 *
 * WHY: Domain events capture "something significant happened" in business
 * terms. They decouple the action (tenant provisioned) from the reaction
 * (send welcome email, create default user). The aggregate raises events;
 * the application layer decides what to do with them.
 */

public interface DomainEvent {
    Instant occurredOn();
}
