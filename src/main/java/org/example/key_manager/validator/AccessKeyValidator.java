package org.example.key_manager.validator;

import org.example.key_manager.service.OrganizationService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class AccessKeyValidator {

    private final OrganizationService organizationService;

    public AccessKeyValidator(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    public void validate(String key, String startDate, String endDate, String organizationName, Boolean blocked) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate start;
        LocalDate end;

        try {
            UUID.fromString(key);
        } catch (Exception e) {
            throw new IllegalArgumentException("Ключ должен быть UUID");
        }

        try {
            start = LocalDate.parse(startDate, formatter);
            end = LocalDate.parse(endDate, formatter);
        } catch (Exception e) {
            throw new IllegalArgumentException("Неверный формат дат (дд.мм.гггг)");
        }

        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Дата окончания раньше даты начала");
        }

        if (!organizationService.existsByName(organizationName)) {
            throw new IllegalArgumentException("Организация не найдена");
        }

        if (blocked == null) {
            throw new IllegalArgumentException("Cтатус блокировки не выбран");
        }
    }
}
