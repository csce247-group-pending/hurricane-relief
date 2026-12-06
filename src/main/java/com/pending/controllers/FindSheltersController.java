package com.pending.controllers;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.cards.ShelterCard;
import com.pending.controllers.utils.ScreenText;
import com.pending.location.MapTools;
import com.pending.model.data.serializables.Location;
import com.pending.model.data.serializables.Shelter;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Displays, filters, and sorts shelters available to the current user.
 */
public class FindSheltersController extends NavController {

    @FXML
    private CheckBox check_pet_friendly;

    @FXML
    private TextField field_min_availability;

    @FXML
    private VBox vbox_shelters;

    @FXML
    private MapController shelterMapController;

    private ArrayList<Shelter> shelters;
    private boolean isCalculatingEtas = false;

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);

        shelters = application.getShelterObjects();

        check_pet_friendly.selectedProperty()
                .addListener((obs, oldVal, newVal) -> refreshShelters());
        field_min_availability.textProperty()
                .addListener((obs, oldVal, newVal) -> refreshShelters());

        loadDrivingTimesAsync();
        refreshShelters();

        if (shelterMapController != null) {
            shelterMapController.showSheltersOnMapWithCurrLocation();
        }
    }

    /**
     * Loads driving times async.
     */
    private void loadDrivingTimesAsync() {
        if (shelters == null || shelters.isEmpty()
                || user == null || user.getLocation() == null) {
            return;
        }

        isCalculatingEtas = true;
        Location userLocation = user.getLocation();

        Task<Void> timeTask = new Task<>() {
            /**
             * Computes the background result for this asynchronous task.
             */
            @Override
            protected Void call() {
                MapTools mapTools = MapTools.getInstance();

                for (Shelter shelter : shelters) {
                    if (shelter.getLocation() == null) {
                        continue;
                    }

                    try {
                        double drivingTime = mapTools.getDrivingTime(
                                userLocation,
                                shelter.getLocation()
                        );
                        shelter.setTimeTo(drivingTime);
                    } catch (Exception e) {
                        System.out.println(
                                "Could not calculate driving time for: "
                                        + shelter.getName());
                        shelter.setTimeTo(-1);
                    }
                }
                return null;
            }
        };

        timeTask.setOnSucceeded(event -> {
            isCalculatingEtas = false;
            refreshShelters();
        });

        timeTask.setOnFailed(event -> {
            isCalculatingEtas = false;
            refreshShelters();
        });

        Thread worker = new Thread(timeTask);
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Refreshes shelters.
     */
    private void refreshShelters() {
        vbox_shelters.getChildren().clear();

        if (shelters == null || shelters.isEmpty()) {
            showEmptyMessage(ScreenText.NO_SHELTERS_AVAILABLE);
            return;
        }

        boolean requirePets = check_pet_friendly.isSelected();
        int minSpots = parseMinSpots(field_min_availability.getText());

        List<Shelter> filtered = shelters.stream()
                .filter(s -> !requirePets || s.isPetFriendly())
                .filter(s -> minSpots <= 0 || s.hasCapacity(minSpots))
                .sorted(Comparator.comparingDouble(
                        s -> s.getTimeTo() >= 0
                                ? s.getTimeTo()
                                : Double.MAX_VALUE
                ))
                .toList();

        if (filtered.isEmpty()) {
            showEmptyMessage(ScreenText.NO_SHELTERS_MATCH_FILTERS);
            return;
        }

        for (Shelter shelter : filtered) {
            vbox_shelters.getChildren().add(new ShelterCard(shelter, isCalculatingEtas));
        }
    }

    /**
     * Parses min spots.
     */
    private int parseMinSpots(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }

        try {
            return Math.max(0, Integer.parseInt(text.strip()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Displays empty message.
     */
    private void showEmptyMessage(String message) {
        Label emptyLabel = new Label(message);
        emptyLabel.setTextFill(UiStyleValues.MUTED_GRAY);
        vbox_shelters.getChildren().add(emptyLabel);
    }
}
