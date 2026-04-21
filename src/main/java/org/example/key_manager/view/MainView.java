package org.example.key_manager.view;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class MainView extends TabPane {

    public MainView(OrganizationView organizationView, AccessKeyView accessKeyView) {

        Tab orgTab = new Tab("Организации", organizationView);
        orgTab.setClosable(false);

        Tab keyTab = new Tab("Ключи", accessKeyView);
        keyTab.setClosable(false);

        getTabs().addAll(orgTab, keyTab);
    }
}
