package io.github.parimaladini.domain.tenant;

import java.util.Objects;
import java.util.UUID;

/**
 * Basically instead of storing as sample UUID, we are trying to store as a value object.
 * Why value object rather than UUID even though both internally uses UUID? Because an UserId can be passed
 * where TenantId is expected, nothing stops you from being assigned - using this value object approach
 * we are enforcing it in the compile time.
 */

public final class TenantId {

    private final UUID value;

    private TenantId(UUID value){
        this.value = Objects.requireNonNull(value, "TenantId value must not be null");
    }

    public static TenantId of(UUID value){
        return new TenantId(value);
    }

    public static TenantId generate() {
        return new TenantId(UUID.randomUUID());
    }

    public UUID getValue() { return this.value; }

    @Override
    public boolean equals(Object o) {
        if (this==o) return true;
        if (!(o instanceof TenantId)) return false;

        TenantId other = (TenantId) o;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.value);
    }

    @Override
    public String toString(){
        return this.value.toString();
    }

}
