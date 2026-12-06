package com.pending.controllers.cards;

import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.model.Application;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.enums.LivingBeingType;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * Displays a request summary for volunteers to review and accept.
 */
public class VolunteerRequestCard extends Card {
    private final ReliefRequest reliefRequest;

    public VolunteerRequestCard(ReliefRequest reliefRequest) {
        super();
        this.reliefRequest = reliefRequest;
        initialize(null, null);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        getStyleClass().add("request-card");
        setFillWidth(true);
        setMinHeight(Region.USE_PREF_SIZE);

        ImageView userIcon = new ImageView(new Image(
                Objects.requireNonNull(
                        App.class.getResource("images/user.png"))
                        .toExternalForm()
        ));
        userIcon.setFitHeight(22.0);
        userIcon.setFitWidth(22.0);
        userIcon.setPreserveRatio(true);

        Label nameLabel = new Label(getRequesterName());
        nameLabel.getStyleClass().add("request-card-h1");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label etaLabel = new Label(ScreenText.ETA_NOT_AVAILABLE);
        etaLabel.getStyleClass().add("request-card-key");

        HBox header = new HBox(8.0, userIcon, nameLabel, spacer, etaLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        Label description = new Label(reliefRequest.getDescription());
        description.setWrapText(true);
        description.setMinHeight(Region.USE_PREF_SIZE);
        description.getStyleClass().add("request-card-body");

        String addressText = reliefRequest.getLocation() != null
                ? reliefRequest.getLocation().toString()
                : ScreenText.LOCATION_UNAVAILABLE;
        Label locationLabel = new Label(addressText);
        locationLabel.setWrapText(true);
        locationLabel.setMinHeight(Region.USE_PREF_SIZE);
        locationLabel.getStyleClass().add("request-card-body");

        Label membersLabel = new Label(formatMemberSummary());
        membersLabel.getStyleClass().add("request-card-key");

        Application application = Application.getInstance();
        Button details = new Button(ScreenText.VIEW_DETAILS);
        details.setPrefHeight(42.0);
        details.setMaxWidth(Double.MAX_VALUE);
        details.getStyleClass().add("btn-view-details");
        details.setOnAction(event -> {
            App.setCurrentViewedReliefRequest(reliefRequest);
            application.openReliefRequest(reliefRequest);
            App.navigateTo("relief_request_details_resident");
        });

        getChildren().addAll(
                header,
                description,
                locationLabel,
                membersLabel,
                details
        );
    }

    private String getRequesterName() {
        List<LivingBeing> members = reliefRequest.getLivingBeings();
        if (members != null && !members.isEmpty()) {
            LivingBeing primary = members.get(0);
            return primary.getFirstName() + " " + primary.getLastName();
        }

        return ScreenText.RESIDENT;
    }

    private String formatMemberSummary() {
        List<LivingBeing> members = reliefRequest.getLivingBeings();
        if (members == null || members.isEmpty()) {
            return ScreenText.ZERO_TOTAL_MEMBERS;
        }

        int humans = 0;
        int pets = 0;

        for (LivingBeing member : members) {
            if (member.getType() == LivingBeingType.HUMAN) {
                humans++;
            } else if (member.getType() == LivingBeingType.PET) {
                pets++;
            }
        }

        String humanText = humans + (humans == 1
                ? ScreenText.HUMAN_SINGULAR
                : ScreenText.HUMAN_PLURAL);
        String petText = pets + (pets == 1
                ? ScreenText.PET_SINGULAR
                : ScreenText.PET_PLURAL);

        if (pets > 0) {
            return String.format(
                    ScreenText.TOTAL_MEMBERS_WITH_PETS_FORMAT,
                    members.size(),
                    humanText,
                    petText);
        }

        return String.format(
                ScreenText.TOTAL_MEMBERS_FORMAT,
                members.size(),
                humanText);
    }
}