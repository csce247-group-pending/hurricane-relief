package com.pending.controllers;

import com.pending.controllers.cards.RequestCard;
import com.pending.controllers.cards.VolunteerRequestCard;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.enums.ReliefStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * Provides controller behavior for the completed relief requests screen.
 */
public class CompletedRequestsController extends NavController {

    @FXML
    private VBox vbox_requests;

    @FXML
    private Label label_header;

    /**
     * Returns past request cards.
     */
    private ArrayList<VBox> getPastRequestCards() {
        ArrayList<ReliefRequest> reliefRequests = application.getReliefRequests();
        ArrayList<VBox> output = new ArrayList<>();

        if (reliefRequests == null || user == null) {
            return output;
        }

        for (ReliefRequest reliefRequest : reliefRequests) {
            if (user instanceof Volunteer) {
                if (reliefRequest.getStatus() == ReliefStatus.COMPLETED
                        && reliefRequest.getAssignedTo() != null
                        && reliefRequest.getAssignedTo().getId().equals(user.getId())) {
                    output.add(new VolunteerRequestCard(reliefRequest));
                }
            } else {
                if (reliefRequest.getStatus() == ReliefStatus.COMPLETED
                        || reliefRequest.getStatus() == ReliefStatus.CANCELED) {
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
        if (label_header != null) {
            label_header.setText(isVolunteer ? "Completed Requests" : "Past Requests");
        }

        ArrayList<VBox> cards = getPastRequestCards();
        if (cards.isEmpty()) {
            Label emptyLabel = new Label(isVolunteer
                    ? "No completed relief requests."
                    : "No past relief requests.");
            emptyLabel.setTextFill(Color.web("#555555"));
            vbox_requests.getChildren().add(emptyLabel);
        } else {
            vbox_requests.getChildren().addAll(cards);
        }
    }
}
