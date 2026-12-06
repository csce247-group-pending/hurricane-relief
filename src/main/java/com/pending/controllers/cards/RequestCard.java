package com.pending.controllers.cards;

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

    public RequestCard(ReliefRequest reliefRequest) {
        super();
        this.reliefRequest = reliefRequest;
        initialize(null, null);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        getStyleClass().add("request-card");
        setFillWidth(true);

        HBox header = new HBox();

        Label descriptionLabel = new Label(ScreenText.DESCRIPTION);
        descriptionLabel.getStyleClass().add("request-card-h1");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        ReliefStatus status = reliefRequest.getStatus();
        String raw = status.name().replace("_", " ");
        String formatted = raw.substring(0, 1).toUpperCase() + raw.substring(1).toLowerCase();
        Label reliefStatusLabel = new Label(formatted);

        switch (status) {
            case CANCELED -> {
                reliefStatusLabel.setTextFill(Color.web("#D62828")); // Red
            }
            case REQUESTED -> {
                reliefStatusLabel.setTextFill(Color.web("#D4A017")); // yellow
            }
            default -> {
                // Assigned / Completed
                reliefStatusLabel.setTextFill(Color.web("#2E7D32")); // Green
            }
        }

        reliefStatusLabel.getStyleClass().add("request-card-status-no-color");

        header.getChildren().addAll(
                descriptionLabel,
                headerSpacer,
                reliefStatusLabel
        );

        Label description = new Label(reliefRequest.getDescription());
        description.setWrapText(true);
        description.setMinHeight(Region.USE_PREF_SIZE);
        description.getStyleClass().add("request-card-body");

        GridPane data = new GridPane();
        data.setMaxWidth(Integer.MAX_VALUE);

        Label assignedLabel = new Label(ScreenText.ASSIGNED_TO);
        assignedLabel.getStyleClass().add("request-card-key");
        GridPane.setHgrow(assignedLabel, Priority.ALWAYS);

        String assignedTo = reliefRequest.getAssignedTo() == null
                ? ScreenText.NOBODY
                : reliefRequest.getAssignedTo().getFullName();
        Label assignedToValueLabel = new Label(assignedTo);
        assignedToValueLabel.getStyleClass().add("request-card-value");

        data.add(assignedLabel, 0, 0);
        data.add(assignedToValueLabel, 1, 0);

        Application application = Application.getInstance();

        Button details = new Button(ScreenText.VIEW_DETAILS);
        details.setPrefHeight(45);
        details.setMaxWidth(Integer.MAX_VALUE);
        details.getStyleClass().add("btn-primary");
        details.setOnAction(event -> {
            App.setCurrentViewedReliefRequest(reliefRequest);
            application.openReliefRequest(reliefRequest);
            App.navigateTo("relief_request_details_resident");
        });

        getChildren().addAll(header, description, data, details);
    }
}