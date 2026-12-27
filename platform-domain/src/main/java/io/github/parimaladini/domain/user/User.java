package io.github.parimaladini.domain.user;

import io.github.parimaladini.domain.common.DomainEvent;
import io.github.parimaladini.domain.tenant.TenantId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class User {

    private final UserId id;
    private final TenantId tenantId;
    private String email;

    /**
     * WHY store password hash here and not the raw password:
     * The domain model never handles plaintext passwords. Hashing
     * happens in the infrastructure layer (BCrypt via Spring Security)
     * before the User aggregate is constructed.
     */
    private String passwordHash;
    private Role role;
    private boolean active;
    private final Instant createdAt;
    private Instant updatedAt;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private User(UserId userId, TenantId tenantId, String email, String passwordHash, Role role) {
        this.id = Objects.requireNonNull(userId);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.role = Objects.requireNonNull(role);
        this.email = Objects.requireNonNull(email);
        this.active = true;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Factory method for registering a new user within a tenant.
     *
     * WHY static factory and not a constructor: the name "register"
     * communicates business intent. "new User(..)" tells you nothing
     * about why the user is being created.
     */
    public static User register(TenantId tenantId, String email, String passwordHash, Role role) {
        UserId id = UserId.generate();
        User user = new User(id, tenantId, email, passwordHash, role);
        user.raise(new UserRegisteredEvent(id, tenantId, email, Instant.now()));
        return user;
    }

    /**
     * Deactivates a user - soft delete.
     *
     * WHY soft delete: audit logs, historical records, and foreign keys
     * all reference this user. Hard deleting would break referential
     * integrity and lose audit history. Mark inactive instead.
     */
    public void deactivate() {
        if (!this.active) {
            throw new IllegalStateException(
                    "User is already inactive. UserId: " + this.id
            );
        }

        this.active = false;
        this.updatedAt = Instant.now();
    }

    /**
     * Promote a MEMBER to ADMIN or demote an ADMIN to MEMBER.
     *
     * WHY a dedicated method and not a setRole(): "changeRole" is a business
     * operation with a name. "setRole" is a data mutation with no business
     * meaning. Future logic (e.g. "last admin cannot be demoted") goes here,
     * not scattered across service classes.
     */
    public void changeRole(Role newRole) {
        Objects.requireNonNull(newRole, "New role must not be null");
        this.role = newRole;
        this.updatedAt = Instant.now();
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(this.domainEvents);
    }
    
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
    
    private void raise(DomainEvent event){
        domainEvents.add(event);
    }
    
    // Getters
    public UserId getId() { return this.id; }
    public TenantId getTenantId() { return this.tenantId; }
    public String getEmail() { return this.email; }
    public String getPasswordHash() { return this.passwordHash; }
    public Role getRole() { return this.role; }
    public boolean isActive() { return this.active; }
    public Instant getCreatedAt() { return this.createdAt; }
    public Instant getUpdatedAt() { return this.updatedAt; }

    // Domain Events
    public record UserRegisteredEvent(
            UserId userId,
            TenantId tenantId,
            String email,
            Instant occuredOn
    ) implements DomainEvent {

        @Override
        public Instant occurredOn() {
            return null;
        }
    }




}
