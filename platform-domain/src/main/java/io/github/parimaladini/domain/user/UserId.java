package io.github.parimaladini.domain.user;

import java.util.Objects;
import java.util.UUID;

public final class UserId {

    private final UUID value;

    // Private Constructor
    private UserId(UUID value) {
        this.value = Objects.requireNonNull(value, "UserId must not be null");
    }

    public static UserId of(UUID value){
        return new UserId(value);
    }

    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }

    public UUID getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this==o) return true;
        if (!(o instanceof UserId)) return false;
        UserId other = (UserId) o;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.value);
    }

    @Override
    public String toString() {
        return this.value.toString();
    }
}
