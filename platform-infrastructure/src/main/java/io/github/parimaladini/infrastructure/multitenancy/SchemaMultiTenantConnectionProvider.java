package io.github.parimaladini.infrastructure.multitenancy;

import org.hibernate.cfg.AvailableSettings;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;


/**
 *  Routes the database connections to the correct tenant schema.
 *
 *  HOW IT WORKS:
 *  When Hibernate needs a connection for tenant "acme_corp", it calls
 *  getConnection("acme_corp"). We get a connection from the shared DataSource
 *  pool, then execute SET search_path = acme_corp on it.
 *  PostgreSQL then resolves all unqualified table names against that
 *  schema. Every query that follows hits the right tenant's tables.
 *
 *  WHY SET search_path and not separate DataSources: We share one
 *  connection pool (one DataSource) for all tenants. Switching schemas
 *  is a single SQL statement - cheap and fast. Creating one DataSource
 *  per tenant would mean N connection pools, N sets of idle connections,
 *  and N times the memory overhead.
 *
 *  WHY releaseConnection resets search_path: connections return to the
 *  pool after use. If we don't reset, the next request that picks up
 *  that connection from the pool inherits the previous tenant's
 *  search_path - a data leak equivalent to the ThreadLocal problem.
 */

@Component
public class SchemaMultiTenantConnectionProvider
        implements MultiTenantConnectionProvider<String>, HibernatePropertiesCustomizer {

    private final DataSource dataSource;

    public SchemaMultiTenantConnectionProvider(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        Connection connection = dataSource.getConnection();

        // Route this connection to the tenant's schema
        connection.createStatement()
                .execute("SET search_path TO " + tenantIdentifier);

        return connection;
    }

    @Override
    public void releaseConnection(String tenantIdentifier,
                                  Connection connection) throws SQLException {

        // Reset to public schema before returning to pool
        connection.createStatement()
                .execute("SET search_path TO public");
        connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        /**
         * WHY false: aggressive release means Hibernate returns the
         * connection to the pool between every statement. With schema
         * routing, that would require re-executing SET search_path
         * on every re-acquisition - inefficient and error-prone.
         */

        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        throw new UnsupportedOperationException (
                "Cannot unwrap as " + unwrapType.getName()
        );
    }

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(
                AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, this
        );
    }
}
