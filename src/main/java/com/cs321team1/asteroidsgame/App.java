package com.cs321team1.asteroidsgame;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;


/**
 * Asteroids Game - Team 1, CS 321-02, FALL 2026
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        var label = new Label("Let there be light!");
        var scene = new Scene(new StackPane(label), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}