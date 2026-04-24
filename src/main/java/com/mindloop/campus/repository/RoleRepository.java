package com.mindloop.campus.repository;

import com.mindloop.campus.entity.Role;
import com.mindloop.campus.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
