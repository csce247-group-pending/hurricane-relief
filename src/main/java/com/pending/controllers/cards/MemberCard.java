package com.pending.controllers.cards;

import com.pending.controllers.utils.NeedsCheckboxGrid;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.enums.LivingBeingType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Collects the details and relief needs of one member in a relief request.
 */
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

        // Card container formatting
        setPrefWidth(323.0);
        setSpacing(10.0);
        setPadding(new Insets(15.0));
        getStyleClass().add("request-card");

        Color navy = Color.web("#0b2d5b");

        // Header
        Label header = new Label("Member " + index);
        header.getStyleClass().add("request-card-h1");
        header.setTextFill(navy);
        header.setFont(Font.font("System", FontWeight.BOLD, 16.0));

        // Name
        firstName = createInputField("First Name");
        lastName = createInputField("Last Name");
        HBox name = new HBox(10.0, firstName, lastName);

        // Needs
        Label needsLabel = createSectionLabel("Needs", navy);
        checkboxGrid = new NeedsCheckboxGrid();

        // Type
        Label typeLabel = new Label("Type:");
        typeLabel.getStyleClass().add("request-card-key");
        typeLabel.setTextFill(navy);

        humanRadioButton = new RadioButton("Human");
        humanRadioButton.setSelected(true);
        humanRadioButton.getStyleClass().add("request-card-body");

        petRadioButton = new RadioButton("Pet");
        petRadioButton.getStyleClass().add("request-card-body");

        typeGroup = new ToggleGroup();
        humanRadioButton.setToggleGroup(typeGroup);
        petRadioButton.setToggleGroup(typeGroup);

        HBox type = new HBox(15.0, typeLabel, humanRadioButton, petRadioButton);
        type.setAlignment(Pos.CENTER_LEFT);

        // Date of Birth
        Label dobLabel = createSectionLabel("Date of birth", navy);
        mm = createInputField("MM");
        dd = createInputField("DD");
        yyyy = createInputField("YYYY");
        HBox dob = new HBox(10.0, mm, dd, yyyy);

        getChildren().addAll(
                header,
                name,
                needsLabel,
                checkboxGrid,
                type,
                dobLabel,
                dob
        );
    }

    private TextField createInputField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("input-container");
        HBox.setHgrow(field, Priority.ALWAYS);
        return field;
    }

    private Label createSectionLabel(String text, Color color) {
        Label label = new Label(text);
        label.getStyleClass().add("request-card-key");
        label.setTextFill(color);
        label.setFont(Font.font("System", FontWeight.BOLD, 13.0));
        return label;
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