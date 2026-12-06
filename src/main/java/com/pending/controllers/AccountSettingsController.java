package com.pending.controllers;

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
    }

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
                ? Color.web("#2E7D32")
                : Color.web("#D62828"));

        // Relief Types / Skills
        reliefTypesFlowPane.getChildren().clear();
        if (volunteer.getReliefTypes() == null
                || volunteer.getReliefTypes().isEmpty()) {
            reliefTypesFlowPane.getChildren().add(new Label(ScreenText.NONE));
        } else {
            for (ReliefType type : volunteer.getReliefTypes()) {
                Label skillLabel = new Label(type.toString());
                skillLabel.getStyleClass().add("skill");
                reliefTypesFlowPane.getChildren().add(skillLabel);
            }
        }
    }
}