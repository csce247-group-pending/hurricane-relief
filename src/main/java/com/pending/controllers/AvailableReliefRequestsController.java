package com.pending.controllers;

import com.pending.controllers.cards.RequestCard;
import com.pending.controllers.cards.VolunteerRequestCard;
import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.enums.ReliefStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * Displays relief requests that are currently available to the signed-in user.
 */
public class AvailableReliefRequestsController extends NavController {
    @FXML
    private Label label_header;

    @FXML
    private VBox vbox_requests;

    @FXML
    private Button btn_completed_requests;

    /**
     * Opens completed requests.
     */
    @FXML
    private void openCompletedRequests() {
        App.navigateTo("completed_requests");
    }

    /**
     * Returns relief request cards.
     */
    private ArrayList<VBox> getReliefRequestCards() {
        ArrayList<ReliefRequest> reliefRequests = application.getReliefRequests();
        ArrayList<VBox> output = new ArrayList<>();
        for (ReliefRequest reliefRequest : reliefRequests) {
            if (reliefRequest.getStatus() != ReliefStatus.CANCELED
                    && reliefRequest.getStatus() != ReliefStatus.COMPLETED) {
                if (user instanceof Volunteer) {
                    output.add(new VolunteerRequestCard(reliefRequest));
                } else {
                    output.add(new RequestCard(reliefRequest));
                }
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

        boolean isVolunteer = user instanceof Volunteer;

        btn_completed_requests.setText(isVolunteer
                ? "View Completed Requests"
                : "View Past Requests");

        ArrayList<VBox> cards = getReliefRequestCards();
        if (cards.isEmpty()) {
            Label emptyLabel = new Label(isVolunteer
                    ? "No available relief requests."
                    : ScreenText.NO_ACTIVE_RELIEF_REQUESTS);
            emptyLabel.setTextFill(Color.web("#555555"));
            vbox_requests.getChildren().add(emptyLabel);
        } else {
            vbox_requests.getChildren().addAll(cards);
        }

        label_header.setText((isVolunteer
                ? ScreenText.REQUESTS_HEADER_VOLUNTEER
                : ScreenText.REQUESTS_HEADER_USER) + ScreenText.REQUESTS_HEADER);
    }
}
