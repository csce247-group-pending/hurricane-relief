package com.pending.controllers.cards;

import javafx.fxml.Initializable;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ResourceBundle;

public abstract class Card extends VBox implements Initializable {
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        getStyleClass().add("card");
    }
}
