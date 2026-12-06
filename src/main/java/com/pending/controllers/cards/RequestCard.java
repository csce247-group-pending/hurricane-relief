package com.pending.controllers.cards;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.utils.StyleClasses;

import com.pending.controllers.utils.FxmlFiles;

import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.model.Application;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.enums.ReliefStatus;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Displays a summary card for a resident's relief request.
 */
public class RequestCard extends Card {
    private final ReliefRequest reliefRequest;

    /**
     * Creates a new RequestCard instance.
     */
    public RequestCard(ReliefRequest reliefRequest) {
        super();
        this.reliefRequest = reliefRequest;
        initialize(null, null);
    }

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        getStyleClass().add(StyleClasses.REQUEST_CARD);
        setFillWidth(true);

        HBox header = new HBox();

        Label descriptionLabel = new Label(ScreenText.DESCRIPTION);
        descriptionLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_HEADING);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        ReliefStatus status = reliefRequest.getStatus();
        String raw = status.name().replace("_", " ");
        String formatted = raw.substring(0, 1).toUpperCase() + raw.substring(1).toLowerCase();
        Label reliefStatusLabel = new Label(formatted);

        switch (status) {
            case CANCELED -> {
                reliefStatusLabel.setTextFill(UiStyleValues.ERROR_RED); // Red
            }
            case REQUESTED -> {
                reliefStatusLabel.setTextFill(UiStyleValues.WARNING_AMBER); // yellow
            }
            default -> {
                // Assigned / Completed
                reliefStatusLabel.setTextFill(UiStyleValues.SUCCESS_GREEN); // Green
            }
        }

        reliefStatusLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_STATUS_NO_COLOR);

        header.getChildren().addAll(
                descriptionLabel,
                headerSpacer,
                reliefStatusLabel
        );

        Label description = new Label(reliefRequest.getDescription());
        description.setWrapText(true);
        description.setMinHeight(Region.USE_PREF_SIZE);
        description.getStyleClass().add(StyleClasses.REQUEST_CARD_BODY);

        GridPane data = new GridPane();
        data.setMaxWidth(Integer.MAX_VALUE);

        Label assignedLabel = new Label(ScreenText.ASSIGNED_TO);
        assignedLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_KEY);
        GridPane.setHgrow(assignedLabel, Priority.ALWAYS);

        String assignedTo = reliefRequest.getAssignedTo() == null
                ? ScreenText.NOBODY
                : reliefRequest.getAssignedTo().getFullName();
        Label assignedToValueLabel = new Label(assignedTo);
        assignedToValueLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_VALUE);

        data.add(assignedLabel, 0, 0);
        data.add(assignedToValueLabel, 1, 0);

        Application application = Application.getInstance();

        Button details = new Button(ScreenText.VIEW_DETAILS);
        details.setPrefHeight(UiStyleValues.REQUEST_BUTTON_HEIGHT);
        details.setMaxWidth(Integer.MAX_VALUE);
        details.getStyleClass().add(StyleClasses.BUTTON_PRIMARY);
        details.setOnAction(event -> {
            App.setCurrentViewedReliefRequest(reliefRequest);
            application.openReliefRequest(reliefRequest);
            App.navigateTo(FxmlFiles.RELIEF_REQUEST_DETAILS_RESIDENT);
        });

        getChildren().addAll(header, description, data, details);
    }
}
