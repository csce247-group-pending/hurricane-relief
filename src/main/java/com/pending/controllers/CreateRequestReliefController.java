package com.pending.controllers;

import com.pending.controllers.cards.MemberCard;
import com.pending.model.data.serializables.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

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
    private void addMember() {
        MemberCard memberCard = new MemberCard(vbox_members.getChildren().size() + 1);
        memberCard.initialize(null, null);
        vbox_members.getChildren().add(memberCard);
        System.out.println(vbox_members.getChildren().get(vbox_members.getChildren().size() - 1) instanceof VBox);
    }

    @FXML
    private void submit() {
        User user = application.getCurrentUser();
        application.startNewReliefGroup();
        //for (RequestCard requestCard:)
    }
}
