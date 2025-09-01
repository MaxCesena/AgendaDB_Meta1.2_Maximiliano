package org.example.agendadb;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 1000);
        primaryStage.setScene(scene);
        primaryStage.setTitle("AgendaDB");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
