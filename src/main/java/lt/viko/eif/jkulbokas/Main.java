package lt.viko.eif.jkulbokas;


import javafx.application.Application;
import javafx.stage.Stage;
import lt.viko.eif.jkulbokas.View.SceneManager;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
       stage.setTitle("WhatWhenToDo");

        SceneManager.showLogin(stage);

       System.out.println("App started");
    }

    public static void main(String[] args) {
        launch();
    }
}
