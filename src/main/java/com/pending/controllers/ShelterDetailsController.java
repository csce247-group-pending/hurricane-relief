package com.pending.controllers;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.utils.StyleClasses;

import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.location.MapTools;
import com.pending.model.data.serializables.Contact;
import com.pending.model.data.serializables.Location;
import com.pending.model.data.serializables.Shelter;
import com.pending.model.enums.ShelterStatus;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Displays detailed information about the selected shelter and its route map.
 */
public class ShelterDetailsController extends NavController {

    @FXML
    private MapController shelterMapController;

    @FXML
    private Label label_name;

    @FXML
    private Label label_status;

    @FXML
    private Label label_eta;

    @FXML
    private Label label_capacity;

    @FXML
    private Label label_pets;

    @FXML
    private Label label_medical;

    @FXML
    private Label label_manager;

    @FXML
    private Label label_location;

    @FXML
    private Label label_phone;

    @FXML
    private Label label_email;

    @FXML
    private Label label_contact_pref;

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);

        Shelter shelter = App.getCurrentViewedShelter();
        if (shelter == null) {
            return;
        }

        // Embedded Map
        Location userLocation = application.getUserLocation();
        if (shelterMapController != null && shelter.getLocation() != null) {
            if (userLocation != null) {
                shelterMapController.showRouteOnMap(userLocation, shelter.getLocation());
            } else {
                shelterMapController.showAddressOnMap(shelter.getLocation());
            }
        }

        // Name & ETA
        label_name.setText(shelter.getName());
        label_name.getStyleClass().add(StyleClasses.REQUEST_CARD_HEADING);
        if (shelter.getTimeTo() >= 0) {
            label_eta.setText(formatEta(shelter.getTimeTo()));
        } else {
            loadEtaAsync(shelter, userLocation);
        }

        // Status
        updateStatusLabel(shelter.getStatus());

        // Capacity & Amenities
        int availableSpots = Math.max(0, shelter.getCapacity() - shelter.getNumOccupants());
        label_capacity.setText(String.format(
                ScreenText.CAPACITY_FORMAT,
                availableSpots,
                shelter.getCapacity()));

        label_pets.setText(shelter.isPetFriendly()
                ? ScreenText.PETS_WELCOME
                : ScreenText.NO_PETS);
        label_pets.setTextFill(shelter.isPetFriendly()
                ? UiStyleValues.SUCCESS_GREEN
                : UiStyleValues.NEUTRAL_GRAY);

        label_medical.setText(shelter.hasMedicalStaff()
                ? ScreenText.AVAILABLE
                : ScreenText.NOT_AVAILABLE_TEXT);

        label_manager.setText(shelter.getManager() != null
                ? shelter.getManager().getFullName()
                : ScreenText.UNASSIGNED);

        // Location
        label_location.setText(shelter.getLocation() != null
                ? shelter.getLocation().toString()
                : ScreenText.LOCATION_UNAVAILABLE);

        // Contact
        Contact contact = shelter.getContactInfo();
        if (contact != null) {
            label_phone.setText(ScreenText.PHONE_PREFIX + contact.getPhone());
            label_email.setText(ScreenText.EMAIL_PREFIX + contact.getEmail());
            label_contact_pref.setText(ScreenText.CONTACT_PREFERENCE_PREFIX
                    + contact.getContactPreference());
        } else {
            label_phone.setText(ScreenText.PHONE_PREFIX + ScreenText.NOT_PROVIDED);
            label_email.setText(ScreenText.EMAIL_PREFIX + ScreenText.NOT_PROVIDED);
            label_contact_pref.setText(ScreenText.CONTACT_PREFERENCE_PREFIX
                    + ScreenText.NOT_PROVIDED);
        }
    }

    /**
     * Loads eta async.
     */
    private void loadEtaAsync(Shelter shelter, Location userLocation) {
        if (userLocation == null || shelter.getLocation() == null) {
            label_eta.setText(ScreenText.NOT_AVAILABLE);
            return;
        }

        label_eta.setText(ScreenText.CALCULATING);

        Task<Double> etaTask = new Task<>() {
            /**
             * Computes the background result for this asynchronous task.
             */
            @Override
            protected Double call() throws Exception {
                return MapTools.getInstance().getDrivingTime(
                        userLocation,
                        shelter.getLocation()
                );
            }
        };

        etaTask.setOnSucceeded(event -> {
            double drivingTime = etaTask.getValue();
            shelter.setTimeTo(drivingTime);
            label_eta.setText(formatEta(drivingTime));
        });

        etaTask.setOnFailed(event -> {
            System.out.println("Could not calculate ETA for: " + shelter.getName());
            label_eta.setText(ScreenText.NOT_AVAILABLE);
        });

        Thread worker = new Thread(etaTask);
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Formats eta.
     */
    private String formatEta(double seconds) {
        return (int) Math.round(seconds / 60.0) + ScreenText.MINUTES_SUFFIX;
    }

    /**
     * Updates status label.
     */
    private void updateStatusLabel(ShelterStatus status) {
        if (status == null) {
            label_status.setText(ScreenText.UNKNOWN);
            label_status.setTextFill(UiStyleValues.MUTED_GRAY);
            return;
        }

        label_status.setText(status.name().replace("_", " "));
        label_status.setTextFill(status == ShelterStatus.OPEN
                ? UiStyleValues.SUCCESS_GREEN
                : UiStyleValues.ERROR_RED);
    }
}
