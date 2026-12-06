package com.pending.controllers;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.utils.StyleClasses;

import com.pending.controllers.utils.ScreenText;
import com.pending.model.data.serializables.Contact;
import com.pending.model.data.serializables.User;
import com.pending.model.enums.ContactPreference;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.enums.ReliefType;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Controls the account settings screen and displays the current user's profile information.
 */
public class AccountSettingsController extends NavController {

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private Label dateOfBirthLabel;

    @FXML
    private Label emergencyEmailLabel;

    @FXML
    private Label emergencyPhoneLabel;

    @FXML
    private RadioButton contactEmailRadio;

    @FXML
    private RadioButton contactCallRadio;

    @FXML
    private RadioButton contactTextRadio;

    @FXML
    private RadioButton emergencyEmailRadio;

    @FXML
    private RadioButton emergencyCallRadio;

    @FXML
    private RadioButton emergencyTextRadio;

    @FXML
    private VBox volunteerSection;

    @FXML
    private Label availabilityLabel;

    @FXML
    private FlowPane reliefTypesFlowPane;

    @FXML
    private Button editLocationButton;

    @FXML
    private VBox locationEditBox;

    @FXML
    private TextField streetField;

    @FXML
    private TextField cityField;

    @FXML
    private TextField stateField;

    @FXML
    private TextField zipField;

    @FXML
    private Label locationErrorLabel;

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);

        User currentUser = application.getCurrentUser();

        if (currentUser == null) {
            return;
        }

        nameLabel.setText(currentUser.getFullName());

        if (currentUser.getLocation() != null) {
            locationLabel.setText(currentUser.getLocation().toString());
        }

        if (currentUser.getDateOfBirth() != null) {
            dateOfBirthLabel.setText(
                    currentUser.getDateOfBirth().format(
                            DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        }

        displayPrimaryContact(currentUser.getUserContact());
        displayEmergencyContact(currentUser.getEmergencyContact());
        displayVolunteerDetails(currentUser);

        // disable radio buttons
        contactEmailRadio.setDisable(true);
        contactCallRadio.setDisable(true);
        contactTextRadio.setDisable(true);

        emergencyEmailRadio.setDisable(true);
        emergencyCallRadio.setDisable(true);
        emergencyTextRadio.setDisable(true);
    }

    /**
     * Displays primary contact.
     */
    private void displayPrimaryContact(Contact contact) {
        if (contact == null) {
            emailLabel.setText(ScreenText.EMAIL_PREFIX
                    + ScreenText.NOT_PROVIDED);
            phoneLabel.setText(ScreenText.PHONE_NUMBER_PREFIX
                    + ScreenText.NOT_PROVIDED);
            return;
        }

        emailLabel.setText(ScreenText.EMAIL_PREFIX + contact.getEmail());
        phoneLabel.setText(ScreenText.PHONE_NUMBER_PREFIX + contact.getPhone());

        selectPreference(contact.getContactPreference(),
                contactEmailRadio, contactCallRadio, contactTextRadio);
    }

    /**
     * Displays emergency contact.
     */
    private void displayEmergencyContact(Contact contact) {
        if (contact == null) {
            emergencyEmailLabel.setText(ScreenText.EMAIL_PREFIX
                    + ScreenText.NOT_PROVIDED);
            emergencyPhoneLabel.setText(ScreenText.PHONE_NUMBER_PREFIX
                    + ScreenText.NOT_PROVIDED);
            return;
        }

        emergencyEmailLabel.setText(ScreenText.EMAIL_PREFIX
                + contact.getEmail());
        emergencyPhoneLabel.setText(ScreenText.PHONE_NUMBER_PREFIX
                + contact.getPhone());

        selectPreference(contact.getContactPreference(),
                emergencyEmailRadio, emergencyCallRadio,
                emergencyTextRadio);
    }

    /**
     * Performs the select preference operation for this component.
     */
    private void selectPreference(ContactPreference preference,
            RadioButton emailRadio, RadioButton callRadio,
            RadioButton textRadio) {

        if (preference == ContactPreference.EMAIL) {
            emailRadio.setSelected(true);
        } else if (preference == ContactPreference.CALL) {
            callRadio.setSelected(true);
        } else if (preference == ContactPreference.TEXT) {
            textRadio.setSelected(true);
        }
    }

    /**
     * Displays volunteer details.
     */
    private void displayVolunteerDetails(User currentUser) {
        if (!(currentUser instanceof Volunteer volunteer)) {
            if (volunteerSection != null
                    && volunteerSection.getParent() instanceof VBox parent) {
                parent.getChildren().remove(volunteerSection);
            }
            return;
        }

        // Availability
        boolean available = volunteer.isAvailable();
        availabilityLabel.setText(available
                ? ScreenText.AVAILABLE
                : ScreenText.UNAVAILABLE);
        availabilityLabel.setTextFill(available
                ? UiStyleValues.SUCCESS_GREEN
                : UiStyleValues.ERROR_RED);

        // Relief Types / Skills
        reliefTypesFlowPane.getChildren().clear();
        if (volunteer.getReliefTypes() == null
                || volunteer.getReliefTypes().isEmpty()) {
            reliefTypesFlowPane.getChildren().add(new Label(ScreenText.NONE));
        } else {
            for (ReliefType type : volunteer.getReliefTypes()) {
                Label skillLabel = new Label(type.toString());
                skillLabel.getStyleClass().add(StyleClasses.SKILL);
                reliefTypesFlowPane.getChildren().add(skillLabel);
            }
        }
    }

    /**
     * Toggles edit location.
     */
    @FXML
    private void toggleEditLocation() {
        boolean editing = !locationEditBox.isVisible();
        setLocationEditMode(editing);
    }

    /**
     * Saves location.
     */
    @FXML
    private void saveLocation() {
        boolean updated = application.updateCurrentUserLocation(
                streetField.getText(),
                cityField.getText(),
                stateField.getText(),
                zipField.getText()
        );

        if (!updated) {
            locationErrorLabel.setVisible(true);
            locationErrorLabel.setManaged(true);
            return;
        }

        locationLabel.setText(application.getUserLocation().toString());
        setLocationEditMode(false);
    }

    /**
     * Cancels edit location.
     */
    @FXML
    private void cancelEditLocation() {
        setLocationEditMode(false);
    }

    /**
     * Sets location edit mode.
     */
    private void setLocationEditMode(boolean editing) {
        locationEditBox.setVisible(editing);
        locationEditBox.setManaged(editing);

        locationLabel.setVisible(!editing);
        locationLabel.setManaged(!editing);

        editLocationButton.setVisible(!editing);
        editLocationButton.setManaged(!editing);

        locationErrorLabel.setVisible(false);
        locationErrorLabel.setManaged(false);

        if (editing) {
            streetField.clear();
            cityField.clear();
            stateField.clear();
            zipField.clear();
        }
    }
}
