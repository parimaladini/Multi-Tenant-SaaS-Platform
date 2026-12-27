package io.github.parimaladini.application.port.input;

import io.github.parimaladini.domain.tenant.TenantId;
import io.github.parimaladini.domain.user.Role;
import io.github.parimaladini.domain.user.User;
import io.github.parimaladini.domain.user.UserId;

/**
 * Input port defining all user-related operations.
 *
 * WHY separate from TenantUseCase: Single Responsibility - tenant
 * lifecycle and user management are distinct concerns. Keeping them
 * separate means each interface stays focused and small.
 */

public interface UserUseCase {

    /**
     * Register a new user within a tenant's context.
     * Password hashing happens inside the service - raw password
     * is accepted here, never stored.
     */
    User registerUser(TenantId tenantId, String email, String rawPassword, Role role);

    /**
     * Retrieve a user by their ID within a tenant.
     */
    User getUser(TenantId tenantId, UserId userId);

    /**
     * Change a user's role within their tenant.
     */
    User changeUserRole(TenantId tenantId, UserId userId, Role newRole);

    /**
     * Soft-delete a user - marks inactive, retains data.
     */
    void deactivateUser(TenantId tenantId, UserId userId);


}
