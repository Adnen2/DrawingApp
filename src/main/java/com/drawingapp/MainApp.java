package com.drawingapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Objects;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/drawingapp/main.fxml")
        );
        Scene scene = new Scene(loader.load(), 1000, 700);
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        getClass().getResource("/com/drawingapp/styles.css"),
                        "styles.css resource not found"
                ).toExternalForm()
        );
        primaryStage.setTitle("Drawing App – MASI S2 2025-2026");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}