package com.pestcontrol;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.ui.views.ScheduleView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {

@Override
//Create initial Scene
public void start(Stage stage) {
    ScheduleView root = new ScheduleView();
    Scene scene = new Scene(root, 1200, 800);
    NavigationController.setStage(stage);

    // Load CSS
    scene.getStylesheets().add(
        getClass().getResource("/com/pestcontrol/styles.css").toExternalForm()
    );

    stage.setTitle("Pest Control Management");
    stage.setScene(scene);
    stage.show();
}


    //Launch Program
    public static void main(String[] args) {
        launch();
    }

}