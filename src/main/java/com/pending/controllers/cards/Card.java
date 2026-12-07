package com.pending.controllers.cards;

import com.pending.controllers.utils.StyleClasses;

import javafx.fxml.Initializable;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Defines the base type for reusable JavaFX card components.
 */
public abstract class Card extends VBox implements Initializable {
    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        getStyleClass().add(StyleClasses.CARD);
    }
}
