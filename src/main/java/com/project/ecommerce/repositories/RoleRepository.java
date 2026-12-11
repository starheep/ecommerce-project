
package com.project.ecommerce.repositories;

import com.project.ecommerce.model.AppRole;
import com.project.ecommerce.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByRoleName(AppRole roleName);
}
