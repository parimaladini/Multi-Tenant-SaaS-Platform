package io.github.parimaladini.infrastructure.multitenancy;

import org.hibernate.cfg.AvailableSettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Tells Hibernate which tenant schema to use for the current operation.
 *
 * WHY this interface: Hibernate's multi-tenant support calls
 * resolveCurrentTenantIdentifier() every time it needs to know
 * which schema to route a query to. We simply read from TenantContext
 * - the JWT filter already populated it.
 *
 * WHY implements HibernatePropertiesCustomizer: This is how we
 * register the resolver with Hibernate in Spring Boot 3.x without
 * writing a full HibernateConfig class. Spring Boot calls
 * customize() during JPA autoconfiguration and we inject ourselves
 * into the Hibernate properties map.
 *
 * WHY DEFAULT_TENANT for null context: Some operations run outside
 * a request context (e.g. startup, scheduled jobs). Returning a
 * safe default prevents NullPointerException in Hibernate internals.
 * We will make sure no actual tenant data is in DEFAULT_TENANT schema.
 */
@Component
public class TenantIdentifierResolver implements
        CurrentTenantIdentifierResolver<String>,
        HibernatePropertiesCustomizer {

    private static final String DEFAULT_TENANT = "public";

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getTenantId();
        return (tenantId != null) ? tenantId : DEFAULT_TENANT;
    }

    /**
     * WHY true: tells Hibernate to validate that the resolved tenant
     * identifier matches the one used to open the current session.
     * Catches accidental cross-tenant session reuse early.
     */
    @Override
    public boolean validateExistingCurrentSessions() { return true; }

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(
                AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, this
        );
    }

}
