package io.github.parimaladini.application.port.output;

import io.github.parimaladini.domain.tenant.Tenant;
import io.github.parimaladini.domain.tenant.TenantId;

import java.util.Optional;

/**
 * Output port for tenant persistence.
 *
 * WHY Optional and not null: forces callers to explicitly handle
 * "not found" case at compile time. A method returning null can be
 * called carelessly - Optional cannot.
 *
 * WHY this interface lives in application and not infrastructure:
 * The application layer defines what it needs. Infrastructure fulfils it.
 * If the interface lives in infrastructure, application would depend  on the
 * infrastructure - inverting the dependency arrow and collapsing the
 * architectural boundary.
 */
public interface TenantRepository {

    Tenant save(Tenant tenant);

    Optional<Tenant> findById(TenantId tenantId);

    Optional<Tenant> findBySlug(String slug);

    boolean existsBySlug(String slug);

}
