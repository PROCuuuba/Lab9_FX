package com.example.lab9_fx.Client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class SantaClientFX extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        String fxmlPath = "/com/example/lab9_fx/scene.fxml";
        URL location = getClass().getResource(fxmlPath);

        FXMLLoader loader = new FXMLLoader(location);
        Scene scene = new Scene(loader.load());

        stage.setTitle("Secret Santa Client");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}