package com.pending.controllers;

import com.pending.hurricanerelief.App;
import com.pending.model.Application;
import com.pending.model.data.serializables.ReliefRequest;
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

    private Application application;

    private ArrayList<VBox> getReliefRequestCards() {
        ArrayList<ReliefRequest> reliefRequests = application.getReliefRequests();
        ArrayList<VBox> output = new ArrayList<>();
        for (ReliefRequest reliefRequest: reliefRequests) {
            VBox body = new VBox();
            body.getStyleClass().add("request-card");
//            body.setPadding(new Insets(15));
//            body.setSpacing(12);
            body.setFillWidth(true);
            HBox header = new HBox();

            // add styles to the header elements
            Label descriptionLabel = new Label("Description");
            descriptionLabel.getStyleClass().add("request-card-h1");

            Region headerSpacer = new Region();
            HBox.setHgrow(headerSpacer, Priority.ALWAYS);

            Label reliefStatusLabel = new Label(reliefRequest.getStatus().name());
            reliefStatusLabel.getStyleClass().add("request-card-status");
            
            header.getChildren().addAll(
                    descriptionLabel,
                    headerSpacer,
                    reliefStatusLabel
            );
            Label description = new Label(reliefRequest.getDescription());
            description.setWrapText(true);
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

            Button details = new Button("View Details");
            //! make these properties a part of the style
            details.setPrefHeight(45);
            details.setMaxWidth(Integer.MAX_VALUE);
            details.getStyleClass().add("btn-primary");
            details.setOnAction(event -> System.out.println(reliefRequest.toStringDetailed()));
            body.getChildren().addAll(header, description, data, details);
            output.add(body);
        }
        return output;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        application = Application.getInstance();
        vbox_requests.getChildren().addAll(getReliefRequestCards());
    }

    @FXML
    public void newRequest() {
        App.setRoot("create_request_relief");
    }
}
