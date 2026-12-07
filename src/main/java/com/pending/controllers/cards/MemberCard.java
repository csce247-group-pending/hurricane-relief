package com.pending.controllers.cards;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.utils.StyleClasses;

import com.pending.controllers.utils.NeedsCheckboxGrid;
import com.pending.controllers.utils.ScreenText;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.enums.LivingBeingType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Label;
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

    /**
     * Creates a new MemberCard instance.
     */
    public MemberCard(int index) {
        this.index = index;
    }

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);

        setPrefWidth(UiStyleValues.MEMBER_CARD_WIDTH);
        setSpacing(UiStyleValues.CARD_SPACING);
        setPadding(new Insets(UiStyleValues.CARD_PADDING));
        getStyleClass().add(StyleClasses.REQUEST_CARD);

        Color navy = UiStyleValues.NAVY;

        Label header = new Label(ScreenText.MEMBER_PREFIX + index);
        header.getStyleClass().add(StyleClasses.REQUEST_CARD_HEADING);

        firstName = createInputField(ScreenText.FIRST_NAME);
        lastName = createInputField(ScreenText.LAST_NAME);
        HBox name = new HBox(10.0, firstName, lastName);

        Label needsLabel = createSectionLabel(ScreenText.NEEDS, navy);
        checkboxGrid = new NeedsCheckboxGrid();

        Label typeLabel = new Label(ScreenText.TYPE);
        typeLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_KEY);

        humanRadioButton = new RadioButton(ScreenText.HUMAN);
        humanRadioButton.setSelected(true);
        humanRadioButton.getStyleClass().add(StyleClasses.REQUEST_CARD_BODY);

        petRadioButton = new RadioButton(ScreenText.PET);
        petRadioButton.getStyleClass().add(StyleClasses.REQUEST_CARD_BODY);

        typeGroup = new ToggleGroup();
        humanRadioButton.setToggleGroup(typeGroup);
        petRadioButton.setToggleGroup(typeGroup);

        HBox type = new HBox(
                15.0, typeLabel, humanRadioButton, petRadioButton);
        type.setAlignment(Pos.CENTER_LEFT);

        Label dobLabel = createSectionLabel(ScreenText.DATE_OF_BIRTH, navy);
        mm = createInputField(ScreenText.MONTH);
        dd = createInputField(ScreenText.DAY);
        yyyy = createInputField(ScreenText.YEAR);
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

    /**
     * Creates input field.
     */
    private TextField createInputField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add(StyleClasses.INPUT_CONTAINER);
        HBox.setHgrow(field, Priority.ALWAYS);
        return field;
    }

    /**
     * Creates section label.
     */
    private Label createSectionLabel(String text, Color color) {
        Label label = new Label(text);
        label.getStyleClass().add(StyleClasses.REQUEST_CARD_KEY);
        label.setTextFill(color);
        label.setFont(Font.font(UiStyleValues.FONT_FAMILY, FontWeight.BOLD, 13.0));
        return label;
    }

    /**
     * Returns living being.
     */
    public LivingBeing getLivingBeing() {
        LivingBeing livingBeing = new LivingBeing();
        livingBeing.setFirstName(firstName.getText().strip());
        livingBeing.setLastName(lastName.getText().strip());
        livingBeing.setReliefNeeds(checkboxGrid.getNeeds());

        RadioButton selectedToggle =
                (RadioButton) typeGroup.getSelectedToggle();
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
