package com.aadhaarkyc.application.config;

import com.aadhaarkyc.application.model.Role;
import com.aadhaarkyc.application.repository.RoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleInitializer {

    private final RoleRepository roleRepository;

    @PostConstruct
    public void initRoles() {

        createRoleIfNotExists(
                Role.RoleName.ROLE_USER,
                "Default user role",
                true
        );

        createRoleIfNotExists(
                Role.RoleName.ROLE_ADMIN,
                "Administrator role",
                false
        );

        createRoleIfNotExists(
                Role.RoleName.ROLE_VERIFIER,
                "KYC Verifier role",
                false
        );

        createRoleIfNotExists(
                Role.RoleName.ROLE_AUDITOR,
                "KYC Auditor role",
                false
        );
    }

    private void createRoleIfNotExists(
            Role.RoleName roleName,
            String description,
            boolean isDefault
    ) {
        roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(roleName)
                                .description(description)
                                .isDefault(isDefault)
                                .build()
                ));
    }
}
