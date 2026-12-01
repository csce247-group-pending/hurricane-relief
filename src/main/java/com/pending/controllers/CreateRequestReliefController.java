package com.pending.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;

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

}
