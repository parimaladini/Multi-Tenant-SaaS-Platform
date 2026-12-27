package io.github.parimaladini.application.port.output;


import io.github.parimaladini.domain.tenant.Tenant;

/**
 * Output port for tenant schema provisioning.
 *
 * WHY a dedicated port and not part of TenantRepository:
 * Schema provisioning is an infrastructure operation (DDL execution,
 * Flyway migration) that is conceptually separate from data persistence.
 * Keeping it isolated means you can stub it in application-layer tests
 * without simulating database schema creation.
 */
public interface SchemaProvisioner {

    /**
     * Create and migrate the schema for a newly provisioned tenant.
     * Implementations will: create the PostgreSQL schema, run Flyway
     * migrations against it, then return.
     *
     * WHY takes the full Tenant and not just slug: implementations may
     * need plan details or other tenant attributes to configure the
     * schema (e.g. partitioning strategy based on plan tier).
     */
    void provisionSchema(Tenant tenant);
}
