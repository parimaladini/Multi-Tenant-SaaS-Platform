package io.github.parimaladini.application.service;

import io.github.parimaladini.application.port.input.TenantUseCase;
import io.github.parimaladini.application.port.output.SchemaProvisioner;
import io.github.parimaladini.application.port.output.TenantRepository;
import io.github.parimaladini.domain.tenant.Plan;
import io.github.parimaladini.domain.tenant.Tenant;
import io.github.parimaladini.domain.tenant.TenantId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service implementing tenant use cases.
 *
 * WHY @Transactional at the service layer and not repository layer:
 * A use case often involves multiple repository calls that must
 * succeed or fail together. The transaction boundary belongs at
 * the use case level - not inside individual repository methods.
 */
@Service
@RequiredArgsConstructor
public class TenantService implements TenantUseCase {

    private final TenantRepository tenantRepository;
    private final SchemaProvisioner schemaProvisioner;

    @Override
    @Transactional
    public Tenant provisionTenant(String name, String slug, Plan.PlanType planType) {
        if (tenantRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException(
                    "Tenant with slug '" + slug + "' already exists"
            );
        }

        // Map plan type to plan value object with its limits
        Plan plan = switch (planType) {
            case STARTER -> Plan.starter();
            case PROFESSIONAL -> Plan.professional();
            case ENTERPRISE -> Plan.enterprise();
        };

        // Domain object creation - raises TenantCreatedEvent internally
        Tenant tenant = Tenant.create(name, slug, plan);

        // Persist first - if schema provisioning fails we want
        // the tenant record to exist so we can retry provisioning
        Tenant saved = tenantRepository.save(tenant);

        // Provision the PostgreSQL schema for this tenant
        schemaProvisioner.provisionSchema(saved);

        return saved;
    }

    @Override
    @Transactional
    public Tenant activateTenant(TenantId tenantId) {
        Tenant tenant = findOrThrow(tenantId);
        tenant.activate();
        return tenantRepository.save(tenant);
    }

    @Override
    @Transactional
    public Tenant suspendTenant(TenantId tenantId) {
        Tenant tenant = findOrThrow(tenantId);
        tenant.suspend();
        return tenantRepository.save(tenant);
    }

    @Override
    @Transactional(readOnly = true)
    public Tenant getTenant(TenantId tenantId) {
        return findOrThrow(tenantId);
    }

    private Tenant findOrThrow(TenantId tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId).orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        return tenant;
    }
}
