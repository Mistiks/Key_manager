package org.example.key_manager.service;

import org.example.key_manager.entity.Organization;
import org.example.key_manager.repository.OrganizationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public List<Organization> findAll() {
        return organizationRepository.findAll();
    }

    public void save(Organization organization) {
        organizationRepository.save(organization);
    }

    public boolean existsByName(String name) {
        return organizationRepository.existsByName(name);
    }

    public Organization findByName(String name) {
        return organizationRepository.findByName(name).orElseThrow(() -> new IllegalArgumentException("Организация не найдена"));
    }

    public void delete(Long id) {
        organizationRepository.deleteById(id);
    }
}
