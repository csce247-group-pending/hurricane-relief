package com.pending.hurricanerelief;

import java.io.IOException;

import com.pending.model.data.serializables.Shelter;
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
    private static Shelter currentViewedShelter;

    private static String currentScreen;
    private static String previousScreen;

    /**
     * Loads the welcome-screen layout and displays the application window.
     *
     * @param stage the primary JavaFX window
     * @throws IOException if the FXML layout file cannot be loaded
     */
    @Override
    public void start(Stage stage) {
        // fix height to 800, fix width to 380 - JoshW's BandAid Solution
        currentScreen = "login";
        scene = new Scene(loadFXML("login"), 380, 800);

        stage.setTitle("Running Application");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void navigateTo(String fxml) {
        previousScreen = currentScreen;
        setRoot(fxml);
    }

    public static void back() {
        String target = (previousScreen != null) ? previousScreen : "home";
        previousScreen = null;
        setRoot(target);
    }

    public static void setRoot(String fxml) {
        Parent root = loadFXML(fxml);
        if (root != null) {
            currentScreen = fxml;
            scene.setRoot(root);
        }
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

    public static Shelter getCurrentViewedShelter() {
        return currentViewedShelter;
    }

    public static void setCurrentViewedShelter(Shelter currentViewedShelter) {
        App.currentViewedShelter = currentViewedShelter;
    }
}