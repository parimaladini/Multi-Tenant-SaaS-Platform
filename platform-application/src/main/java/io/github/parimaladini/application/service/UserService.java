package io.github.parimaladini.application.service;

import io.github.parimaladini.application.port.input.UserUseCase;
import io.github.parimaladini.application.port.output.TenantRepository;
import io.github.parimaladini.application.port.output.UserRepository;
import io.github.parimaladini.domain.tenant.Tenant;
import io.github.parimaladini.domain.tenant.TenantId;
import io.github.parimaladini.domain.user.Role;
import io.github.parimaladini.domain.user.User;
import io.github.parimaladini.domain.user.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service implementing user use cases.
 *
 * WHY UserService depends on TenantRepository: before registering
 * a user, we must validate weather the tenant exists or not and
 * also we should check weather that this particular plan allows another
 * user or not! Cross-aggregate coordination is the application
 * layer's job - not the domain's.
 *
 * WHY PasswordEncoder here and not in the domain: encoding is an infrastructure
 * concern (BCrypt, algorithm choice, cost factor). The domain only ever sees
 * the hash - never the raw password or the encoding mechanism.
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserUseCase {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User registerUser(TenantId tenantId, String email,
                             String rawPassword, Role role) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        // Plan-level enforcement - domain rule via value object
        int currentUserCount = userRepository.countActiveUsers(tenantId);
        if (!tenant.getPlan().canAddUser(currentUserCount)) {
            throw new IllegalStateException(
                    "Tenant '" + tenant.getSlug() + "' has reached the user limit for plan " + tenant.getPlan().getType()
            );
        }

        // Checking if the user already exists
        if (userRepository.existsByEmail(tenantId, email)) {
            throw new IllegalArgumentException("Email already registered in this tenant: " + email);
        }

        String passwordHash = passwordEncoder.encode(rawPassword);
        User user = User.register(tenantId, email, passwordHash, role);
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUser(TenantId tenantId, UserId userId) {
        return findOrThrow(tenantId, userId);
    }

    @Override
    @Transactional
    public User changeUserRole(TenantId tenantId, UserId userId, Role newRole) {
        User user = findOrThrow(tenantId, userId);
        user.changeRole(newRole);

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deactivateUser(TenantId tenantId, UserId userId) {
        User user = findOrThrow(tenantId, userId);
        user.deactivate();
        userRepository.save(user);
    }

    private User findOrThrow(TenantId tenantId, UserId userId) {
        return userRepository.findById(tenantId, userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }


}
