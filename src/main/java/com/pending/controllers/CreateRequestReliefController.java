package com.pending.controllers;

import com.pending.controllers.utils.FxmlFiles;

import com.pending.controllers.cards.MemberCard;
import com.pending.controllers.cards.RequestCard;
import com.pending.controllers.utils.NeedsCheckboxGrid;
import com.pending.hurricanerelief.App;
import com.pending.model.Application;
import com.pending.model.data.serializables.Contact;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.data.serializables.User;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Coordinates the form used to create and submit a relief request.
 */
public class CreateRequestReliefController extends NavController {
    @FXML
    private RadioButton btn_pref_call;

    @FXML
    private RadioButton btn_pref_email;

    @FXML
    private RadioButton btn_pref_text;

    @FXML
    private CheckBox checkbox_evacuation;

    @FXML
    private CheckBox checkbox_food;

    @FXML
    private CheckBox checkbox_medical;

    @FXML
    private CheckBox checkbox_other;

    @FXML
    private CheckBox checkbox_pet;

    @FXML
    private CheckBox checkbox_shelter;

    @FXML
    private CheckBox checkbox_transportation;

    @FXML
    private GridPane checkbox_water;

    @FXML
    private TextArea field_description;

    @FXML
    private TextField field_email;

    @FXML
    private TextField field_phone;

    @FXML
    private ToggleGroup memberTypeGroup;

    @FXML
    private ToggleGroup preferenceGroup;

    @FXML
    private Button btn_add_member;

    @FXML
    private Button btn_submit;

    @FXML
    private VBox vbox_members;

    @FXML
    private VBox vbox_needs;

    @FXML
    private Label label_error;

    @FXML
    private TextField field_location;

    private NeedsCheckboxGrid needsCheckboxGrid;

    /**
     * Adds member.
     */
    @FXML
    private void addMember() {
        MemberCard memberCard = new MemberCard(vbox_members.getChildren().size() + 1);
        memberCard.initialize(null, null);
        vbox_members.getChildren().add(memberCard);
    }

    /**
     * Performs the submit operation for this component.
     */
    @FXML
    private void submit() {
        try {
            label_error.setVisible(false);

            // Validate description
            String description = field_description.getText();
            if (description == null || description.strip().isEmpty()) {
                label_error.setText("Please enter a description for your request.");
                label_error.setVisible(true);
                return;
            }

            // Set user needs and start group
            user.setReliefNeeds(needsCheckboxGrid.getNeeds());
            application.startNewReliefGroup();

            // Validate and add all members from MemberCards
            for (Node node : vbox_members.getChildren()) {
                if (node instanceof MemberCard card) {
                    LivingBeing member = card.getLivingBeing();
                    if (member == null) {
                        label_error.setText("Please fill out all required fields for each member.");
                        label_error.setVisible(true);
                        return;
                    }
                    application.addMemberToReliefGroup(member);
                }
            }

            // Submit the request
            if (application.submitGroupReliefRequest(description)) {
                System.out.println("Current amount of user relief requests: " + application.getReliefRequests().size());
                App.setRoot(FxmlFiles.HOME);
            } else {
                label_error.setText("Failed to create relief request. Please verify all fields.");
                label_error.setVisible(true);
            }
        } catch (Exception e) {
            e.printStackTrace(); // Logs the exact missing field or parsing error to console
            label_error.setText("Error creating request: " + e.getMessage());
            label_error.setVisible(true);
        }
    }

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        needsCheckboxGrid = new NeedsCheckboxGrid();
        vbox_needs.getChildren().add(needsCheckboxGrid);
        Contact contact = user.getUserContact();
        field_email.setText(contact.getEmail());
        field_phone.setText(contact.getPhone());
        switch (contact.getContactPreference()) {
            case CALL -> btn_pref_call.setSelected(true);
            case EMAIL -> btn_pref_email.setSelected(true);
            case TEXT -> btn_pref_text.setSelected(true);
        }
        field_location.setText(user.getLocation().toString());
        field_location.setDisable(true);
        System.out.println(needsCheckboxGrid.getMaxWidth());
        label_error.setVisible(false);
    }
}
