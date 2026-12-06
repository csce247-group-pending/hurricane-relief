package com.pending.controllers.cards;

import com.pending.model.Application;
import com.pending.hurricanerelief.App;
import com.pending.model.data.serializables.ReliefRequest;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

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
        this.getStyleClass().add("request-card");
        this.setFillWidth(true);
        HBox header = new HBox();

        // add styles to the header elements
        Label descriptionLabel = new Label("Description");
        descriptionLabel.getStyleClass().add("request-card-h1");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        String reliefStatusLabelString = reliefRequest.getStatus().name();
        reliefStatusLabelString = reliefStatusLabelString.substring(0, 1).toUpperCase() + reliefStatusLabelString.substring(1).toLowerCase();
        Label reliefStatusLabel = new Label(reliefStatusLabelString);
        reliefStatusLabel.getStyleClass().add("request-card-status");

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

        Label assignedLabel = new Label("Assigned to:");
        assignedLabel.getStyleClass().add("request-card-key");
        GridPane.setHgrow(assignedLabel, Priority.ALWAYS);


        String assignedTo = reliefRequest.getAssignedTo() == null? "Nobody" : reliefRequest.getAssignedTo().getFullName();
        Label assignedToValueLabel = new Label(assignedTo);
        assignedToValueLabel.getStyleClass().add("request-card-value");

        data.add(assignedLabel, 0, 0);
        data.add(assignedToValueLabel, 1, 0);

        Application application = Application.getInstance();

        Button details = new Button("View Details");
        details.setPrefHeight(45);
        details.setMaxWidth(Integer.MAX_VALUE);
        details.getStyleClass().add("btn-primary");
        details.setOnAction(event -> {
            App.setCurrentViewedReliefRequest(reliefRequest);
            application.openReliefRequest(reliefRequest);
            App.navigateTo("relief_request_details_resident");
        });
        this.getChildren().addAll(header, description, data, details);
    }
}
