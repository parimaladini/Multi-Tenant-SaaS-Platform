package io.github.parimaladini.application.port.output;

import io.github.parimaladini.domain.tenant.TenantId;
import io.github.parimaladini.domain.user.User;
import io.github.parimaladini.domain.user.UserId;

import java.util.Optional;


/**
 * Output port for the user persistence.
 *
 * WHY every method takes TenantId: User queries are always scoped
 * to a tenant. This makes it structurally impossible to accidentally
 * fetch other tenants data. This makes the application layer to apply
 * the required isolation to the users before even routing in
 * the database.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(TenantId tenantId, UserId userId);

    Optional<User> findByEmail(TenantId tenantId, String email);

    boolean existsByEmail(TenantId tenantId, String email);

    int countActiveUsers(TenantId tenantId);

}
