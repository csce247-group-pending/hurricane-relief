package com.pending.controllers.cards;

import com.pending.controllers.utils.NeedsCheckboxGrid;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.enums.LivingBeingType;
import com.pending.model.enums.ReliefType;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ResourceBundle;

public class MemberCard extends Card {
    private int index;

    private TextField firstName;
    private TextField lastName;

    private NeedsCheckboxGrid checkboxGrid;

    private ToggleGroup typeGroup;
    private RadioButton humanRadioButton;
    private RadioButton petRadioButton;

    private TextField mm;
    private TextField dd;
    private TextField yyyy;

    public MemberCard(int index) {
        this.index = index;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        // getStyleClass().add("member-card");
        ObservableList<Node> children = getChildren();

        Label header = new Label("Member " + index);

        HBox name = new HBox();
        firstName = new TextField();
        lastName = new TextField();
        firstName.setPromptText("First Name");
        lastName.setPromptText("Last Name");
        firstName.getStyleClass().add("input-container");
        lastName.getStyleClass().add("input-container");
        name.getChildren().addAll(firstName, lastName);

        checkboxGrid = new NeedsCheckboxGrid();


        HBox type = new HBox();
        humanRadioButton = new RadioButton("Human");
        petRadioButton = new RadioButton("Pet");
        typeGroup = new ToggleGroup();
        humanRadioButton.setToggleGroup(typeGroup);
        petRadioButton.setToggleGroup(typeGroup);
        type.getChildren().addAll(
                new Label("Type:"),
                humanRadioButton,
                petRadioButton
        );

        HBox DOB = new HBox();
        mm = new TextField();
        mm.setPromptText("MM");
        dd = new TextField();
        mm.setPromptText("DD");
        yyyy = new TextField();
        mm.setPromptText("YYY");
        DOB.getChildren().addAll(mm, dd, yyyy);


        getChildren().addAll(
                header,
                name,
                new Label("Needs"),
                checkboxGrid,
                type,
                new Label("Date of Birth"),
                DOB
        );
    }

    public LivingBeing getLivingBeing() {
        LivingBeing livingBeing = new LivingBeing();
        livingBeing.setFirstName(firstName.getText().strip());
        livingBeing.setLastName(lastName.getText().strip());
        livingBeing.setReliefNeeds(checkboxGrid.getNeeds());

        RadioButton selectedToggle = (RadioButton) typeGroup.getSelectedToggle();
        if (selectedToggle == humanRadioButton) {
            livingBeing.setType(LivingBeingType.HUMAN);
        } else if (selectedToggle == petRadioButton) {
            livingBeing.setType(LivingBeingType.PET);
        }

        livingBeing.setDateOfBirth(LocalDate.of(
                Integer.parseInt(yyyy.getText().strip()),
                Integer.parseInt(mm.getText().strip()),
                Integer.parseInt(dd.getText().strip())
        ));
        return livingBeing;
    }
}
