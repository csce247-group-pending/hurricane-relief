package com.pending.controllers;

import com.pending.controllers.utils.ScreenText;
import com.pending.hurricanerelief.App;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.enums.ReliefStatus;
import com.pending.model.enums.ReliefType;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;

/**
 * Displays the details of a selected relief request and its available actions.
 */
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
    private Label label_status;

    @FXML
    private void claim() {
        application.acceptCurrentReliefRequest();
        App.setRoot("home");
    }

    @FXML
    private void edit() {
    }

    @FXML
    private void cancel() {
        application.cancelReliefRequest(App.getCurrentViewedReliefRequest());
        App.setRoot("home");
    }

    private void updateStatusLabel(ReliefStatus status) {
        if (status == null) {
            label_status.setText(ScreenText.UNKNOWN);
            label_status.setTextFill(Color.web("#555555"));
            return;
        }

        String raw = status.name().replace("_", " ");
        String formatted = raw.substring(0, 1).toUpperCase()
                + raw.substring(1).toLowerCase();

        switch (status) {
            case CANCELED -> {
                label_status.setText(formatted);
                label_status.setTextFill(Color.web("#D62828"));
            }
            case REQUESTED -> {
                label_status.setText(formatted);
                label_status.setTextFill(Color.web("#D4A017"));
            }
            default -> {
                label_status.setText(formatted);
                label_status.setTextFill(Color.web("#2E7D32"));
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        super.initialize(location, resources);

        ReliefRequest reliefRequest = App.getCurrentViewedReliefRequest();
        updateStatusLabel(reliefRequest.getStatus());

        btn_edit.setVisible(false);
        btn_claim.setVisible(reliefRequest.getAssignedTo() == null
                && user instanceof com.pending.model.data.serializables.Volunteer);
        btn_cancel.setVisible(user.getUserReliefRequests()
                .contains(reliefRequest));

        for (Button button : Arrays.asList(
                btn_edit, btn_claim, btn_cancel)) {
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
            needLabel.getStyleClass().add("btn-secondary");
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