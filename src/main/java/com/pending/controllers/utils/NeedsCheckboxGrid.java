package com.pending.controllers.utils;

import com.pending.model.enums.ReliefType;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ResourceBundle;

/**
 * Provides a grid of check boxes for selecting relief needs.
 */
public class NeedsCheckboxGrid extends GridPane implements Initializable {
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

    private static final int GRID_WIDTH = 2;
    private static final int GRID_HEIGHT = 4;

    /**
     * Creates a new NeedsCheckboxGrid instance.
     */
    public NeedsCheckboxGrid() {
        super();
        initialize(null, null);
    }

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setHgap(10);
        setVgap(8);
        ColumnConstraints columnConstraints = new ColumnConstraints();
        columnConstraints.setPercentWidth(50);
        columnConstraints.setHgrow(Priority.ALWAYS);
        columnConstraints.setFillWidth(true);
        getColumnConstraints().addAll(columnConstraints, columnConstraints);
        for (int j = 0; j < GRID_HEIGHT; j++) {
            for (int i = 0; i < GRID_WIDTH; i++) {
                CheckBox checkBox = new CheckBox(checkboxNames.get(2 * j + i));
                checkBox.setMaxWidth(Double.MAX_VALUE);
                add(checkBox, i, j);
            }
        }
    }

    /**
     * Returns needs.
     */
    public ArrayList<ReliefType> getNeeds() {
        ArrayList<ReliefType> output = new ArrayList<>();
        for (int i = 0; i < GRID_WIDTH * GRID_HEIGHT; i++) {
            CheckBox checkbox = (CheckBox) getChildren().get(i);
            if (checkbox.isSelected()) {
                output.add(checkboxValues.get(i));
            }
        }
        return output;
    }
}
