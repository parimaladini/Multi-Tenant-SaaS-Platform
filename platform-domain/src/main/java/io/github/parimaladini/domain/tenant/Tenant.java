package io.github.parimaladini.domain.tenant;

import io.github.parimaladini.domain.common.DomainEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root for the Tenant bounded context.
 *
 * WHY aggregate root: Tenant is the consistency boundary. All changes
 * to tenant state go through this class - nothing mutates tenant data
 * by reaching around it. This guarantees business rules are always enforced.
 *
 * WHY no @Entity here: JPA annotations belong in the infrastructure
 * layer. The domain model is mapped to a JPA entity separately (TenantJpaEntity).
 * This keeps the domain testable without a database.
 */

public class Tenant {

    private final TenantId id;
    private String name;

    /**
     * Slug is the URL-safe tenant identifier used in JWT claims
     * and schema names. e.g. "acme-corp" -> schema "tenant_acme_corp".
     * WHY immutable: changing a slug would break existing JWTs,
     * schema references, and audit logs. It is set once at creation.
     */
    private final String slug;
    private Plan plan;
    private TenantStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    /**
     * WHY List<DomainEvent>: The aggregate collects events raised during
     * a business operation. The application layer drains this list after saving
     * that aggregate and publishes the events. This is the foundation of the
     * outbox pattern - events travel with the aggregate, not separately.
     */
    private List<DomainEvent> domainEvents = new ArrayList<>();

    // Private Constructor - force use of static factory methods
    private Tenant(TenantId id, String name, String slug, Plan plan) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.slug = Objects.requireNonNull(slug);
        this.plan = Objects.requireNonNull(plan);
        this.status = TenantStatus.PROVISIONING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Factory method for creating a brand new tenant.
     * WHY raise an event here: "TenantCreated" is a business fact.
     * Infrastructure (schema provisioner, email service) reacts to it.
     */
    public static Tenant create(String name, String slug, Plan plan) {
        TenantId id = TenantId.generate();
        Tenant tenant = new Tenant(id, name, slug, plan);
        tenant.raise(new TenantCreatedEvent(id, slug, Instant.now()));
        return tenant;
    }

    /**
     * Called by infrastructure after schema provisioning completes.
     * WHY a dedicated method: status transitions are business operations,
     * not just field setters. This method is the only place PROVISIONING -> ACTIVE
     * can happen, making the rule visible and enforceable.
     */
    public void activate() {
        if (this.status != TenantStatus.PROVISIONING) {
            throw new IllegalStateException(
                    "Only a PROVISIONING tenant can be activated. Current status: " + this.status
            );
        }
        this.status = TenantStatus.ACTIVE;
        this.updatedAt = Instant.now();
        raise(new TenantActivatedEvent(this.id, Instant.now()));
    }

    public void suspend() {
        if (this.status != TenantStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only an ACTIVE tenant can be suspended. Current status: " + this.status
            );
        }

        this.status = TenantStatus.SUSPENDED;
        this.updatedAt = Instant.now();
    }

    public void changePlan(Plan newPlan) {
        Objects.requireNonNull(newPlan, "New plan must not be null");
        this.plan = newPlan;
        this.updatedAt = Instant.now();
    }

    /**
     * WHY return unmodifiable list: callers can read events but
     * cannot add or remove them directly. All event production goes through
     * raise() inside this class.
     */
    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    /**
     * Called by the application layer after events have been processed.
     * WHY clear after draining: events are transient signals, not
     * permanent state. Once published they should not fire again.
     */
    public void clearDomainEvents() {
        domainEvents.clear();
    }

    private void raise(DomainEvent event) {
        domainEvents.add(event);
    }

    // Getters
    public TenantId getId() { return this.id; }
    public String getName() { return this.name; }
    public String getSlug() { return this.slug; }
    public Plan getPlan() { return this.plan; }
    public TenantStatus getStatus() { return this.status; }
    public Instant getCreatedAt() { return this.createdAt; }
    public Instant getUpdatedAt() { return this.updatedAt; }

    // Domain Events

    public record TenantCreatedEvent(
            TenantId tenantId,
            String slug,
            Instant occuredOn
    ) implements DomainEvent {
        @Override
        public Instant occurredOn() {
            return null;
        }
    }

    public record TenantActivatedEvent(
            TenantId tenantId,
            Instant occuredOn
    ) implements DomainEvent {
        @Override
        public Instant occurredOn() {
            return null;
        }
    }
}
