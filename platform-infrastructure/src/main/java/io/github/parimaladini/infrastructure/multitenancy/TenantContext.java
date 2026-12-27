package io.github.parimaladini.infrastructure.multitenancy;

/**
 * Holds current tenant identifier for the duration of a request.
 *
 * WHY ThreadLocal: each incoming HTTP request is handled by one thread
 * from Tomcat's thread pool. ThreadLocal gives each thread its own
 * isolated slot - Thread A's tenant value is invisible to Thread B.
 * This is how we carry tenant context through the call stack without
 * passing it as a method parameter everywhere.
 *
 * WHY static methods: TenantContext is not a Spring bean. It is a
 * pure static utility - any class anywhere can call it without needing
 * it injected. Think of it as request scoped global.
 *
 * THE CRITICAL RULE: whoever sets the context MUST clear it.
 * If a thread returns to the pool with a tenant still set,
 * the next request picked up by that thread inherits the wrong tenant.
 * This is a data leak. The JWT filter clears it in a finally block - we
 * will enforce that when we build the filter
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT =
            new ThreadLocal<>();

    // Utility Class - no instances
    private TenantContext() {}

    public static void setTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static String getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
