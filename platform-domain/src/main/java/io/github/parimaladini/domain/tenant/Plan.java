package io.github.parimaladini.domain.tenant;

import java.util.Objects;

/**
 * Value object representing the subscription plan for a tenant.
 *
 * WHY value object and not an entity: A plan has no independent identity.
 * Two tenants on "PROFESSIONAL" with the same limits are on the same plan
 * conceptually. We compare plans by their values, not by an ID.
 *
 * WHY embed limits here: The domain needs to enforce business rules like
 * "this tenant has exceeded their user limit". If limits live only in a
 * database table, the domain can't enforce them without an infrastructure dependency.
 * Embedding them in the value object keeps enforcement pure.
 */


public final class Plan {

    private final PlanType type;
    private final int maxUsers;
    private final int apiRateLimitPerMinute;

    private Plan(PlanType type, int maxUsers, int apiRateLimitPerMinute) {
        this.type = Objects.requireNonNull(type, "Plan type must not be null");
        this.maxUsers = maxUsers;
        this.apiRateLimitPerMinute = apiRateLimitPerMinute;
    }

    /** WHY static factory methods: Named constructors are more expressive
     * than new Plan(...) with three integers. Also lets us add validation
     * logic later without changing callers.
     */
    public static Plan starter() {
        return new Plan(PlanType.STARTER, 5, 100);
    }

    public static Plan professional() {
        return new Plan(PlanType.PROFESSIONAL, 25, 1000);
    }

    public static Plan enterprise() {
        return new Plan(PlanType.ENTERPRISE, Integer.MAX_VALUE, 10000);
    }

    public static Plan of(PlanType type, int maxUsers, int apiRateLimitPerMinute) {
        return new Plan(type, maxUsers, apiRateLimitPerMinute);
    }

    /**
     * Domain rule: can this plan accommodate one more user?
     * WHY here: business rule belongs in the domain, not in a service.
     */
    public boolean canAddUser(int currentUserCount) {
        return currentUserCount < maxUsers;
    }

    // Getters
    public PlanType getType() { return this.type; }
    public int getMaxUsers() { return this.maxUsers; }
    public int getApiRateLimitPerMinute() { return this.apiRateLimitPerMinute; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Plan)) return false;
        Plan other = (Plan) o;

        return maxUsers == other.maxUsers
                && apiRateLimitPerMinute == other.apiRateLimitPerMinute
                && type == other.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, maxUsers, apiRateLimitPerMinute);
    }


    public enum PlanType {
        STARTER, PROFESSIONAL, ENTERPRISE;
    }

}
