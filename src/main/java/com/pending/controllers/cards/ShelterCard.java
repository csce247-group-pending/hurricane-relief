package com.pending.controllers.cards;

import com.pending.model.data.serializables.Shelter;
import com.pending.model.enums.ShelterStatus;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Displays a summary card for a shelter and its availability.
 */
public class ShelterCard extends VBox {

    public ShelterCard(Shelter shelter) {
        getStyleClass().add("request-card");

        // Header: Shelter Name + ETA
        Label nameLabel = new Label(shelter.getName());
        nameLabel.getStyleClass().add("request-card-h1");
        nameLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label etaKeyLabel = new Label("ETA:");
        etaKeyLabel.getStyleClass().add("request-card-key");
        etaKeyLabel.setMinWidth(Region.USE_PREF_SIZE);

        String etaText = shelter.getTimeTo() >= 0
                ? (int) Math.round(shelter.getTimeTo() / 60.0) + " min"
                : "N/A";
        Label etaValueLabel = new Label(etaText);
        etaValueLabel.getStyleClass().add("request-card-value");
        etaValueLabel.setMinWidth(Region.USE_PREF_SIZE);

        HBox etaBox = new HBox(4.0, etaKeyLabel, etaValueLabel);
        etaBox.setAlignment(Pos.CENTER_RIGHT);

        HBox header = new HBox(8.0, nameLabel, spacer, etaBox);
        header.setAlignment(Pos.CENTER_LEFT);

        // Status (green if OPEN, red otherwise) + Spots available
        boolean isOpen = shelter.getStatus() == ShelterStatus.OPEN;
        Label statusLabel = new Label(String.valueOf(shelter.getStatus()));
        statusLabel.getStyleClass().add("request-card-status");
        statusLabel.setTextFill(isOpen ? Color.web("#2E7D32") : Color.web("#D62828"));
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, 13.0));

        int availableSpots = Math.max(0, shelter.getCapacity() - shelter.getNumOccupants());
        Label spotsLabel = new Label("â€¢ " + availableSpots + " / " + shelter.getCapacity() + " spots available");
        spotsLabel.getStyleClass().add("request-card-body");

        HBox availabilityRow = new HBox(6.0, statusLabel, spotsLabel);
        availabilityRow.setAlignment(Pos.CENTER_LEFT);

        // Address / Location
        String address = shelter.getLocation() != null ? shelter.getLocation().toString() : "Location unavailable";
        Label addressLabel = new Label(address);
        addressLabel.getStyleClass().add("request-card-body");
        addressLabel.setWrapText(true);

        // Pet-friendly indicator
        Label petLabel = new Label(shelter.isPetFriendly() ? "Pets welcome" : "No pets");
        petLabel.setTextFill(shelter.isPetFriendly() ? Color.web("#2E7D32") : Color.web("#777777"));
        petLabel.setFont(Font.font("System", FontWeight.BOLD, 13.0));

        // View Details button
        Button detailsButton = new Button("View Details");
        detailsButton.setMaxWidth(Double.MAX_VALUE);
        detailsButton.setPrefHeight(42.0);
        detailsButton.getStyleClass().add("btn-view-details");
        detailsButton.setOnAction(event -> {
            System.out.println("View details clicked for shelter: " + shelter.getName());
            // TODO: Wire up once shelter details screen is created:
            // App.setCurrentViewedShelter(shelter);
            // App.setRoot("shelter_details");
        });

        getChildren().addAll(
                header,
                availabilityRow,
                addressLabel,
                petLabel,
                detailsButton
        );
    }
}