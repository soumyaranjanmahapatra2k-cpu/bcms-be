package com.bcms.modules.user.repository;

import com.bcms.modules.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, String> {
    Optional<Role> findByRoleNameIgnoreCase(String name);
}
