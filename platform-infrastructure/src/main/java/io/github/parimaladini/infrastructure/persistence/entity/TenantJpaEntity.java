package io.github.parimaladini.infrastructure.persistence.entity;

import io.github.parimaladini.domain.tenant.Tenant;
import io.github.parimaladini.domain.tenant.TenantStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity representing a Tenant row in the platform (public) schema.
 *
 * WHY separate from the domain Tenant class: JPA requires a mutable
 * class with a no-args constructor, getters/setters, and framework
 * annotations. The domain aggregrate has none of these - it is
 * immutable, framework-free, and enforces invariants through
 * controlled methods. Mixing the two would force the domain to
 * compromise its design for JPA's requirements.
 *
 * WHY @Table(schema = "public"): Tenant records are platform-level
 * data, not tenant-scoped. The live in the public schema and are always
 * accessible regardless of search_path. This is the one table that must
 * NOT move with the tenant routing.
 */

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "tenants", schema = "public")
public class TenantJpaEntity {

    @Id
    @Column(name="id", updatable=false, nullable=false)
    private UUID id;

    @Column(name = "name", nullable=false)
    private String name;

    /**
     * WHY unique = true on slug: slug is used as the schema name
     * and as the JWT claim. Two tenants with the same slug would
     * route to the same schema - a catastrophic data leak.
     * The unique constraint is a database-level guarantee on top
     * of the application-level check in TenantService.
     */
    @Column(name="slug", nullable=false, unique=true)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable=false)
    private TenantStatus status;
}
