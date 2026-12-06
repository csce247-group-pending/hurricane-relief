package com.pending.controllers.cards;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.utils.StyleClasses;

import com.pending.controllers.utils.FxmlFiles;

import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.location.MapTools;
import com.pending.model.Application;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.data.serializables.Location;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.enums.LivingBeingType;
import com.pending.model.enums.ReliefStatus;
import com.pending.model.enums.ReliefType;

import javafx.concurrent.Task;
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
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Displays a request summary for volunteers to review and accept.
 */
public class VolunteerRequestCard extends Card {
    private static final Map<String, Double> ETA_CACHE = new ConcurrentHashMap<>();

    private final ReliefRequest reliefRequest;
    private Label etaValueLabel;

    /**
     * Creates a new VolunteerRequestCard instance.
     */
    public VolunteerRequestCard(ReliefRequest reliefRequest) {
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
        setMinHeight(Region.USE_PREF_SIZE);

        ImageView userIcon = new ImageView(new Image(
                Objects.requireNonNull(
                        App.class.getResource("images/user.png"))
                        .toExternalForm()
        ));
        userIcon.setFitHeight(UiStyleValues.USER_ICON_SIZE);
        userIcon.setFitWidth(UiStyleValues.USER_ICON_SIZE);
        userIcon.setPreserveRatio(true);

        Label nameLabel = new Label(getRequesterName());
        nameLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_HEADING);

        HBox header = new HBox(8.0, userIcon, nameLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        boolean needsEta = reliefRequest.getStatus() != ReliefStatus.COMPLETED
                && reliefRequest.getStatus() != ReliefStatus.CANCELED
                && reliefRequest.getTypes() != null
                && (reliefRequest.getTypes().contains(ReliefType.EVACUATION)
                || reliefRequest.getTypes().contains(ReliefType.TRANSPORTATION)
                || reliefRequest.getTypes().contains(ReliefType.SHELTER));

        if (needsEta) {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label etaKeyLabel = new Label(ScreenText.ETA);
            etaKeyLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_KEY);
            etaKeyLabel.setMinWidth(Region.USE_PREF_SIZE);

            etaValueLabel = new Label(ScreenText.NOT_AVAILABLE);
            etaValueLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_VALUE);
            etaValueLabel.setMinWidth(Region.USE_PREF_SIZE);

            HBox etaBox = new HBox(4.0, etaKeyLabel, etaValueLabel);
            etaBox.setAlignment(Pos.CENTER_RIGHT);

            header.getChildren().addAll(spacer, etaBox);
        }

        Label description = new Label(reliefRequest.getDescription());
        description.setWrapText(true);
        description.setMinHeight(Region.USE_PREF_SIZE);
        description.getStyleClass().add(StyleClasses.REQUEST_CARD_BODY);

        String addressText = reliefRequest.getLocation() != null
                ? reliefRequest.getLocation().toString()
                : ScreenText.LOCATION_UNAVAILABLE;
        Label locationLabel = new Label(addressText);
        locationLabel.setWrapText(true);
        locationLabel.setMinHeight(Region.USE_PREF_SIZE);
        locationLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_BODY);

        Label membersLabel = new Label(formatMemberSummary());
        membersLabel.getStyleClass().add(StyleClasses.REQUEST_CARD_KEY);

        Application application = Application.getInstance();
        Button details = new Button(ScreenText.VIEW_DETAILS);
        details.setPrefHeight(UiStyleValues.DETAILS_BUTTON_HEIGHT);
        details.setMaxWidth(Double.MAX_VALUE);
        details.getStyleClass().add(StyleClasses.BUTTON_VIEW_DETAILS);
        details.setOnAction(event -> {
            App.setCurrentViewedReliefRequest(reliefRequest);
            application.openReliefRequest(reliefRequest);
            App.navigateTo(FxmlFiles.RELIEF_REQUEST_DETAILS_RESIDENT);
        });

        getChildren().addAll(
                header,
                description,
                locationLabel,
                membersLabel,
                details
        );

        if (needsEta) {
            loadEtaAsync(application.getUserLocation());
        }
    }

    /**
     * Loads eta async.
     */
    private void loadEtaAsync(Location userLocation) {
        Location requestLocation = reliefRequest.getLocation();
        if (userLocation == null || requestLocation == null) {
            etaValueLabel.setText(ScreenText.NOT_AVAILABLE);
            return;
        }

        String cacheKey = userLocation + "->" + requestLocation;
        Double cachedTime = ETA_CACHE.get(cacheKey);
        if (cachedTime != null) {
            etaValueLabel.setText(formatEta(cachedTime));
            return;
        }

        etaValueLabel.setText(ScreenText.CALCULATING);

        Task<Double> etaTask = new Task<>() {
            /**
             * Computes the background result for this asynchronous task.
             */
            @Override
            protected Double call() throws Exception {
                return MapTools.getInstance().getDrivingTime(
                        userLocation,
                        requestLocation
                );
            }
        };

        etaTask.setOnSucceeded(event -> {
            double drivingTime = etaTask.getValue();
            ETA_CACHE.put(cacheKey, drivingTime);
            etaValueLabel.setText(formatEta(drivingTime));
        });

        etaTask.setOnFailed(event -> {
            System.out.println("Could not calculate ETA for request: "
                    + getRequesterName());
            etaValueLabel.setText(ScreenText.NOT_AVAILABLE);
        });

        Thread worker = new Thread(etaTask);
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Formats eta.
     */
    private String formatEta(double seconds) {
        return (int) Math.round(seconds / 60.0) + ScreenText.MINUTES_SUFFIX;
    }

    /**
     * Returns requester name.
     */
    private String getRequesterName() {
        List<LivingBeing> members = reliefRequest.getLivingBeings();
        if (members != null && !members.isEmpty()) {
            LivingBeing primary = members.get(0);
            return primary.getFirstName() + " " + primary.getLastName();
        }

        return ScreenText.RESIDENT;
    }

    /**
     * Formats member summary.
     */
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
