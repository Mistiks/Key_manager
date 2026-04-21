package org.example.key_manager.config;

import org.example.key_manager.factory.ViewFactory;
import org.example.key_manager.service.AccessKeyService;
import org.example.key_manager.service.OrganizationService;
import org.example.key_manager.service.ReportService;
import org.example.key_manager.validator.AccessKeyValidator;
import org.example.key_manager.validator.OrganizationValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UiConfig {

    @Bean
    public ViewFactory viewFactory(OrganizationService organizationService, AccessKeyService accessKeyService,
                                   AccessKeyValidator accessKeyValidator, OrganizationValidator organizationValidator,
                                   ReportService reportService) {
        return new ViewFactory(organizationService, accessKeyService, accessKeyValidator, organizationValidator, reportService);
    }
}
