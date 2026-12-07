package com.pending.controllers;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.utils.StyleClasses;

import com.pending.controllers.utils.FxmlFiles;

import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.data.serializables.Location;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.data.serializables.ShelterManager;
import com.pending.model.enums.ReliefStatus;
import com.pending.model.enums.ReliefType;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;

/**
 * Displays the details of a selected relief request and its available actions.
 */
public class ReliefRequestDetailsController extends NavController {
    @FXML
    private Button btn_back;

    @FXML
    private Button btn_cancel;

    @FXML
    private Button btn_claim;

    @FXML
    private Button btn_edit;

    @FXML
    private Button btn_complete;

    @FXML
    private Label label_assigned_to;

    @FXML
    private Label label_description;

    @FXML
    private Label label_email;

    @FXML
    private Label label_location;

    @FXML
    private Label label_phone;

    @FXML
    private VBox vbox_members;

    @FXML
    private FlowPane flowpane_needs;

    @FXML
    private Label label_contact_pref;

    @FXML
    private Label label_status;

    @FXML
    private StackPane map_container;

    @FXML
    private MapController requestMapController;

    /**
     * Performs the claim operation for this component.
     */
    @FXML
    private void claim() {
        application.acceptCurrentReliefRequest();
        App.setRoot(FxmlFiles.HOME);
    }

    /**
     * Performs the edit operation for this component.
     */
    @FXML
    private void edit() {
    }

    /**
     * Performs the cancel operation for this component.
     */
    @FXML
    private void cancel() {
        application.cancelReliefRequest(App.getCurrentViewedReliefRequest());
        App.setRoot(FxmlFiles.HOME);
    }

    /**
     * Performs the complete operation for this component.
     */
    @FXML
    private void complete() {
        application.closeReliefRequest(App.getCurrentViewedReliefRequest());
        App.setRoot(FxmlFiles.HOME);
    }

    /**
     * Updates status label.
     */
    private void updateStatusLabel(ReliefStatus status) {
        if (status == null) {
            label_status.setText(ScreenText.UNKNOWN);
            label_status.setTextFill(UiStyleValues.MUTED_GRAY);
            return;
        }

        String raw = status.name().replace("_", " ");
        String formatted = raw.substring(0, 1).toUpperCase()
                + raw.substring(1).toLowerCase();

        switch (status) {
            case CANCELED -> {
                label_status.setText(formatted);
                label_status.setTextFill(UiStyleValues.ERROR_RED);
            }
            case REQUESTED -> {
                label_status.setText(formatted);
                label_status.setTextFill(UiStyleValues.WARNING_AMBER);
            }
            default -> {
                label_status.setText(formatted);
                label_status.setTextFill(UiStyleValues.SUCCESS_GREEN);
            }
        }
    }

    /**
     * Sets up route map.
     */
    private void setupRouteMap(ReliefRequest reliefRequest) {
        boolean isClaimingVolunteer = user instanceof Volunteer;

        boolean needsRoute = reliefRequest.getTypes() != null
                && (reliefRequest.getTypes().contains(ReliefType.EVACUATION)
                || reliefRequest.getTypes().contains(ReliefType.TRANSPORTATION)
                || reliefRequest.getTypes().contains(ReliefType.SHELTER));

        Location volunteerLocation = application.getUserLocation();
        Location requestLocation = reliefRequest.getLocation();

        if (isClaimingVolunteer && needsRoute
                && volunteerLocation != null && requestLocation != null
                && requestMapController != null) {
            requestMapController.showRouteOnMap(volunteerLocation, requestLocation, "USER");
        } else if (map_container != null && map_container.getParent() instanceof VBox parent) {
            parent.getChildren().remove(map_container);
        }
    }

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);

        ReliefRequest reliefRequest = App.getCurrentViewedReliefRequest();
        setupRouteMap(reliefRequest);
        updateStatusLabel(reliefRequest.getStatus());

        btn_edit.setVisible(false);
        btn_claim.setVisible(reliefRequest.getAssignedTo() == null
                && user instanceof Volunteer 
                && !user.getUserReliefRequests().contains(reliefRequest));
        btn_complete.setVisible(user instanceof ShelterManager
                && reliefRequest.getAssignedTo() != null
                && reliefRequest.getStatus() == ReliefStatus.ASSIGNED);
        btn_cancel.setVisible(reliefRequest.getStatus() != ReliefStatus.COMPLETED
                && reliefRequest.getStatus() != ReliefStatus.CANCELED
                && user.getUserReliefRequests().contains(reliefRequest));

        for (Button button : Arrays.asList(
                btn_edit, btn_claim, btn_complete, btn_cancel)) {
            if (!button.isVisible()) {
                ((VBox) button.getParent()).getChildren().remove(button);
            }
        }

        label_assigned_to.setText(reliefRequest.getAssignedTo() == null
                ? ScreenText.NOBODY
                : reliefRequest.getAssignedTo().getFullName());
        label_description.setText(reliefRequest.getDescription());

        for (ReliefType reliefType : reliefRequest.getTypes()) {
            Label needLabel = new Label(reliefType.toString());
            needLabel.getStyleClass().add(StyleClasses.SKILL);
            flowpane_needs.getChildren().add(needLabel);
        }

        for (LivingBeing livingBeing : reliefRequest.getLivingBeings()) {
            vbox_members.getChildren().add(new Label(String.format(
                    ScreenText.MEMBER_BULLET_FORMAT,
                    livingBeing.getFirstName(),
                    livingBeing.getLastName())));
            System.out.println(livingBeing);
        }

        label_location.setText(reliefRequest.getLocation().toString());
        label_phone.setText(ScreenText.PHONE_PREFIX
                + reliefRequest.getContactInfo().getPhone());
        label_email.setText(ScreenText.EMAIL_PREFIX
                + reliefRequest.getContactInfo().getEmail());
        label_contact_pref.setText(ScreenText.CONTACT_PREFERENCE_PREFIX
                + reliefRequest.getContactInfo().getContactPreference());
    }
}
