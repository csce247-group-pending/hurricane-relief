package com.pending.controllers;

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

    @FXML
    private void addMember() {
        MemberCard memberCard = new MemberCard(vbox_members.getChildren().size() + 1);
        memberCard.initialize(null, null);
        vbox_members.getChildren().add(memberCard);
    }

    @FXML
    private void submit() {
        try{
            user.setReliefNeeds(needsCheckboxGrid.getNeeds());
            application.startNewReliefGroup();
            List<LivingBeing> members = new ArrayList<>();
            for (Node node : vbox_members.getChildren()) {
                if (node instanceof MemberCard card) {
                    members.add(card.getLivingBeing());
                }
            }
            if (application.submitGroupReliefRequest(field_description.getText())) {
                System.out.println("Current amount of user relief requests: " + application.getReliefRequests().size());
                App.setRoot("home");
            } else {
                label_error.setVisible(true);
            }
        } catch (Exception e) {
            label_error.setVisible(true);
        }
    }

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
