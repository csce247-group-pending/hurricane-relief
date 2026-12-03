package com.pending.controllers.cards;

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
    private static final ArrayList<String> checkboxNames = new ArrayList<>(Arrays.asList(
            "Food",
            "Pet Shelter",
            "Water",
            "Evacuation",
            "Medical Care",
            "Transportation",
            "Shelter",
            "Other"
    ));
    private static final ArrayList<ReliefType> checkboxValues = new ArrayList<>(Arrays.asList(
            ReliefType.FOOD,
            ReliefType.PET_SHELTER,
            ReliefType.WATER,
            ReliefType.EVACUATION,
            ReliefType.MEDICAL_CARE,
            ReliefType.TRANSPORTATION,
            ReliefType.SHELTER,
            ReliefType.OTHER
    ));

    private TextField firstName;
    private TextField lastName;

    private GridPane checkboxGrid;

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
        header.getStyleClass().add()

        HBox name = new HBox();
        firstName = new TextField();
        lastName = new TextField();
        firstName.setPromptText("First Name");
        lastName.setPromptText("Last Name");
        firstName.getStyleClass().add("input-container");
        lastName.getStyleClass().add("input-container");
        name.getChildren().addAll(firstName, lastName);

        checkboxGrid = new GridPane();
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
                checkboxGrid.add(new CheckBox(checkboxNames.get(2 * j + i)), i, j);
            }
        }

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
        livingBeing.setReliefNeeds(new ArrayList<>());
        for (int i = 0; i < 8; i++) {
            CheckBox checkbox = (CheckBox) checkboxGrid.getChildren().get(i);
            if (checkbox.isSelected()) {
                livingBeing.getReliefNeeds().add(checkboxValues.get(i));
            }
        }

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
