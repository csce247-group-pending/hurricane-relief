package com.pending.controllers;

import com.pending.controllers.cards.RequestCard;
import com.pending.hurricanerelief.App;
import com.pending.model.Application;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.enums.ReliefStatus;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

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

    private ArrayList<VBox> getReliefRequestCards() {
        ArrayList<ReliefRequest> reliefRequests = application.getReliefRequests();
        ArrayList<VBox> output = new ArrayList<>();
        for (ReliefRequest reliefRequest: reliefRequests) {
            if (reliefRequest.getStatus() != ReliefStatus.COMPLETED && reliefRequest.getStatus() != ReliefStatus.CANCELED) {
                output.add(new RequestCard(reliefRequest));
            }
        }
        return output;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        vbox_requests.getChildren().addAll(getReliefRequestCards());
    }

    @FXML
    public void newRequest() {
        App.navigateTo("create_request_relief");
    }

    @FXML
    public void pastRequests() {
        App.navigateTo("available_relief_requests");
    }
}
