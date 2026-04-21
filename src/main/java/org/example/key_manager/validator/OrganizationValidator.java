package org.example.key_manager.validator;

import org.example.key_manager.service.OrganizationService;
import org.springframework.stereotype.Component;

@Component
public class OrganizationValidator {

    private final OrganizationService service;

    public OrganizationValidator(OrganizationService service) {
        this.service = service;
    }

    public void validate(String name, Long currentId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название не может быть пустым");
        }

        boolean exists = service.findAll().stream()
                .anyMatch(o ->
                        o.getName().equalsIgnoreCase(name)
                                && (!o.getId().equals(currentId))
                );

        if (exists) {
            throw new IllegalArgumentException("Организация с таким названием уже существует");
        }
    }
}
