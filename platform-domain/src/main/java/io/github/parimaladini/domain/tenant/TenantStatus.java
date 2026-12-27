package io.github.parimaladini.domain.tenant;

public enum TenantStatus {

    /**
     * Tenant record created, schema provisioning in progress.
     * No API access allowed yet.
     */
    PROVISIONING,

    /**
     * Schema provisioned, tenant fully operational.
     */
    ACTIVE,

    /**
     * Temporarily disabled by platform admin (e.g. unpaid invoice)
     * Data retained, API access blocked
     */
    SUSPENDED,

    /**
     * Permanently deactivated. Data retained for legal/audit reasons
     * but tenant cannot be reactivated.
     */
    DEACTIVATED
}
