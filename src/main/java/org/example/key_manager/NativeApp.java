package org.example.key_manager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.key_manager.factory.ViewFactory;
import org.example.key_manager.view.MainView;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class NativeApp extends Application {

    private ConfigurableApplicationContext context;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() {
        context = new SpringApplicationBuilder(KeyManagerApplication.class)
                .headless(false)
                .web(WebApplicationType.NONE)
                .run();
    }

    @Override
    public void start(Stage stage) {
        ViewFactory factory = context.getBean(ViewFactory.class);
        MainView view = factory.createMainView();

        stage.setScene(new Scene(view, 900, 600));
        stage.setTitle("Менеджер ключей");
        stage.show();
    }

    @Override
    public void stop() {
        context.close();
    }
}
