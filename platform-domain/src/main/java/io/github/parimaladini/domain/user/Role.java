package io.github.parimaladini.domain.user;

/**
 * Roles a user can hold within their tenant.
 *
 * WHY only two roles to start: YAGNI - You Aren't Gonna Need It.
 * Start with the minimum that models the real access boundary.
 * ADMIN manages the tenant (invite users, change plan, view audit logs).
 * MEMBER uses the platform within the tenant.
 *
 * WHY tenant-scoped and not platform-scoped: These roles are meaningful
 * only within a tenant's context. A platform superadmin is a separate
 * concept handled at the infrastructure level, not modelled here.
 */

public enum Role {

    /**
     * Full control within the tenant.
     * Can manage users, view billing, access audit logs.
     */
    ADMIN,

    /**
     * Standard tenant user.
     * Can use platform features but cannot manage the tenant itself.
     */
    MEMBER;
}
