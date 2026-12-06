package com.pending.controllers;

import com.pending.controllers.utils.UiStyleValues;

import com.pending.controllers.utils.FxmlFiles;

import com.pending.controllers.cards.RequestCard;
import com.pending.controllers.cards.VolunteerRequestCard;
import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.enums.ReliefStatus;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * Displays the signed-in user's home screen and active relief requests.
 */
public class HomeController extends NavController {

    @FXML
    private Button btn_details;

    @FXML
    private Label btn_request;

    @FXML
    private ImageView btn_shelter;

    @FXML
    private VBox vbox_requests;

    @FXML
    private Button btn_new_request;

    @FXML
    private Button btn_past_requests;

    /**
     * Returns user relief request cards.
     */
    private ArrayList<VBox> getUserReliefRequestCards() {
        ArrayList<VBox> output = new ArrayList<>();

        if (user == null || user.getUserReliefRequests() == null) {
            return output;
        }

        for (ReliefRequest reliefRequest : user.getUserReliefRequests()) {
            if (reliefRequest.getStatus() != ReliefStatus.COMPLETED
                    && reliefRequest.getStatus() != ReliefStatus.CANCELED) {
                output.add(new RequestCard(reliefRequest));
            }
        }

        return output;
    }

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);

        ArrayList<VBox> ownRequests = getUserReliefRequestCards();
        if (ownRequests.isEmpty()) {
            Label noneLabel = new Label(ScreenText.NO_ACTIVE_RELIEF_REQUESTS);
            noneLabel.setTextFill(UiStyleValues.MUTED_GRAY);
            vbox_requests.getChildren().add(noneLabel);
        } else {
            vbox_requests.getChildren().addAll(ownRequests);
        }

        if (user instanceof Volunteer volunteer) {
            Label acceptedHeader = new Label(
                    ScreenText.OPEN_RELIEF_REQUEST);
            acceptedHeader.setTextFill(UiStyleValues.NAVY);
            acceptedHeader.setFont(
                    Font.font(UiStyleValues.FONT_FAMILY, FontWeight.BOLD, 18.0));
            VBox.setMargin(acceptedHeader, new Insets(15.0, 0, 0, 0));
            vbox_requests.getChildren().add(acceptedHeader);

            ReliefRequest acceptedTask = volunteer.getTask();
            if (acceptedTask != null
                    && acceptedTask.getStatus() != ReliefStatus.COMPLETED
                    && acceptedTask.getStatus() != ReliefStatus.CANCELED) {
                vbox_requests.getChildren().add(
                        new VolunteerRequestCard(acceptedTask));
            } else {
                Label noTaskLabel = new Label(
                        ScreenText.NO_OPEN_RELIEF_REQUEST);
                noTaskLabel.setTextFill(UiStyleValues.MUTED_GRAY);
                vbox_requests.getChildren().add(noTaskLabel);
            }
        }
    }

    /**
     * Opens the screen for creating a new relief request.
     */
    @FXML
    public void newRequest() {
        App.navigateTo(FxmlFiles.CREATE_REQUEST_RELIEF);
    }

    /**
     * Opens the completed relief requests screen.
     */
    @FXML
    public void pastRequests() {
        App.navigateTo(FxmlFiles.AVAILABLE_RELIEF_REQUESTS);
    }
}
