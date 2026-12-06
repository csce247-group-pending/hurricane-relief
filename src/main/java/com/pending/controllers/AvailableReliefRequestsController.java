package com.pending.controllers;

import com.pending.controllers.cards.VolunteerRequestCard;
import com.pending.controllers.cards.RequestCard;
import com.pending.controllers.utils.ScreenText;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.enums.ReliefStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        vbox_requests.getChildren().addAll(getReliefRequestCards());
        label_header.setText((user instanceof Volunteer? ScreenText.REQUESTS_HEADER_VOLUNTEER : ScreenText.REQUESTS_HEADER_USER) + ScreenText.REQUESTS_HEADER);
    }
}
