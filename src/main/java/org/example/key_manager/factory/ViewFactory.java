package org.example.key_manager.factory;

import org.example.key_manager.service.AccessKeyService;
import org.example.key_manager.service.OrganizationService;
import org.example.key_manager.service.ReportService;
import org.example.key_manager.validator.AccessKeyValidator;
import org.example.key_manager.validator.OrganizationValidator;
import org.example.key_manager.view.AccessKeyView;
import org.example.key_manager.view.MainView;
import org.example.key_manager.view.OrganizationView;

public class ViewFactory {

    private final OrganizationService organizationService;
    private final AccessKeyService accessKeyService;
    private final AccessKeyValidator accessKeyValidator;
    private final OrganizationValidator organizationValidator;
    private final ReportService reportService;

    public ViewFactory(OrganizationService organizationService,
                       AccessKeyService accessKeyService,
                       AccessKeyValidator accessKeyValidator,
                       OrganizationValidator organizationValidator,
                       ReportService reportService) {
        this.organizationService = organizationService;
        this.accessKeyService = accessKeyService;
        this.accessKeyValidator = accessKeyValidator;
        this.organizationValidator = organizationValidator;
        this.reportService = reportService;
    }

    public MainView createMainView() {
        OrganizationView organizationView = new OrganizationView(organizationService, organizationValidator, reportService);
        AccessKeyView keyView = new AccessKeyView(accessKeyService, organizationService, accessKeyValidator, reportService);

        return new MainView(organizationView, keyView);
    }
}
