package com.pending.controllers;

import com.pending.hurricanerelief.App;
import com.pending.model.Application;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.data.serializables.User;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.enums.ReliefStatus;
import com.pending.model.enums.ReliefType;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;

public class ReliefRequestDetailsController extends NavController implements Initializable {
    @FXML
    private Button btn_back;

    @FXML
    private Button btn_cancel;

    @FXML
    private Button btn_claim;

    @FXML
    private Button btn_edit;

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
    private void claim() {
        App.getCurrentViewedReliefRequest().setAssignedTo((Volunteer) user);
        ((Volunteer) user).setTask(App.getCurrentViewedReliefRequest());
        App.setRoot("home");
    }

    @FXML
    private void edit() {

    }

    @FXML
    private void cancel() {
        App.getCurrentViewedReliefRequest().setStatus(ReliefStatus.CANCELED);
        App.setRoot("home");
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);
        ReliefRequest reliefRequest = App.getCurrentViewedReliefRequest();
        btn_edit.setVisible(false);
        btn_claim.setVisible(user instanceof Volunteer);
        btn_cancel.setVisible(user.getUserReliefRequests().contains(reliefRequest));
        for (Button button: Arrays.asList(btn_edit, btn_claim, btn_cancel)) {
            if (!button.isVisible()) ((VBox) button.getParent()).getChildren().remove(button);
        }
        label_assigned_to.setText(reliefRequest.getAssignedTo() == null? "Nobody" : reliefRequest.getAssignedTo().getFullName());
        label_description.setText(reliefRequest.getDescription());
        for (ReliefType reliefType: reliefRequest.getTypes()) {
            Label needLabel = new Label(reliefType.toString());
            needLabel.getStyleClass().add("btn-secondary");
            flowpane_needs.getChildren().add(needLabel);
        }
        for (LivingBeing livingBeing: reliefRequest.getLivingBeings()) {
            vbox_members.getChildren().add(new Label(String.format("• %s %s", livingBeing.getFirstName(), livingBeing.getLastName())));
            System.out.println(livingBeing);
        }
        label_location.setText(reliefRequest.getLocation().toString());
        label_phone.setText("Phone: " + reliefRequest.getContactInfo().getPhone());
        label_email.setText("Email: " + reliefRequest.getContactInfo().getEmail());
        label_contact_pref.setText("Contact preference: " + reliefRequest.getContactInfo().getContactPreference().toString());

    }
}
