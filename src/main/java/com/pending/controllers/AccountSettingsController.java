package com.pending.controllers;

import com.pending.hurricanerelief.App;
import com.pending.model.data.serializables.Contact;
import com.pending.model.data.serializables.User;
import com.pending.model.enums.ContactPreference;
import javafx.fxml.FXML;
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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initializes navigation button handlers from NavController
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
    }

    private void displayPrimaryContact(Contact contact) {
        if (contact == null) {
            emailLabel.setText("Email: Not provided");
            phoneLabel.setText("Phone number: Not provided");
            return;
        }

        emailLabel.setText("Email: " + contact.getEmail());
        phoneLabel.setText("Phone number: " + contact.getPhone());

        selectPreference(contact.getContactPreference(),
                contactEmailRadio, contactCallRadio, contactTextRadio);
    }

    private void displayEmergencyContact(Contact contact) {
        if (contact == null) {
            emergencyEmailLabel.setText("Email: Not provided");
            emergencyPhoneLabel.setText("Phone number: Not provided");
            return;
        }

        emergencyEmailLabel.setText("Email: " + contact.getEmail());
        emergencyPhoneLabel.setText("Phone number: " + contact.getPhone());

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
}