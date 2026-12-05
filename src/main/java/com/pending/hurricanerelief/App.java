package com.pending.hurricanerelief;

import java.io.IOException;

import com.pending.model.data.serializables.ReliefRequest;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Creates and displays the default Hurricane Relief JavaFX window.
 */
public class App extends Application {

    private static Scene scene;

    private static ReliefRequest currentViewedReliefRequest;

    /**
     * Loads the welcome-screen layout and displays the application window.
     *
     * @param stage the primary JavaFX window
     * @throws IOException if the FXML layout file cannot be loaded
     */
    @Override
    public void start(Stage stage) {
        // fix height to 800, fix width to 380 - JoshW's BandAid Solution
        scene = new Scene(loadFXML("login"), 380, 800);

        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void setRoot(String fxml) {
        Parent root = loadFXML(fxml);
        if (root != null) scene.setRoot(root);
    }

    private static Parent loadFXML(String fxml) {
        try {
            System.out.println("Path check: " + App.class.getResource(fxml + ".fxml"));
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
            return fxmlLoader.load();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Scene getScene() {
        return scene;
    }

    public static ReliefRequest getCurrentViewedReliefRequest() {
        return currentViewedReliefRequest;
    }

    public static void setCurrentViewedReliefRequest(ReliefRequest currentViewedReliefRequest) {
        App.currentViewedReliefRequest = currentViewedReliefRequest;
    }
}