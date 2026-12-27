package io.github.parimaladini.application.port.input;

import io.github.parimaladini.domain.tenant.Plan;
import io.github.parimaladini.domain.tenant.Tenant;
import io.github.parimaladini.domain.tenant.TenantId;

/**
 * Input port defining all tenant-related operations the application
 * exposes to the outside world.
 *
 * WHY an interface: the controller depends on this interface, not on
 * TenantService directly. This means you can swap implementations,
 * mock this in controller tests, and keep the web layer decoupled
 * from the application layer.
 */
public interface TenantUseCase {

    /**
     * Provision a brand new tenant - creates the domain object,
     * persists it, and triggers schema creation.
     */
    Tenant provisionTenant(String name, String slug, Plan.PlanType planType);

    /**
     * Mark a tenant as fully operational after schema provisioning completes.
     */
    Tenant activateTenant(TenantId tenantId);

    /**
     * Temporarily block a tenant's API access.
     */
    Tenant suspendTenant(TenantId tenantId);

    /**
     * Retrieve a tenant by ID - used by admin endpoints and internal services.
     */
    Tenant getTenant(TenantId tenantId);
}
