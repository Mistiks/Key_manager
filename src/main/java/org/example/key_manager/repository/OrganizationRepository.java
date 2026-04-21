package org.example.key_manager.repository;

import org.example.key_manager.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    boolean existsByName(String name);

    Optional<Organization> findByName(String name);
}
