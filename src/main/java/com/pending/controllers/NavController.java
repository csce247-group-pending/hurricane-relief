package com.pending.controllers;

import com.pending.controllers.utils.FxmlFiles;

import com.pending.hurricanerelief.App;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Provides shared navigation actions for screens with the application navigation bar.
 */
public abstract class NavController extends ApplicationController implements Initializable {
    @FXML
    private Button nav_account;

    @FXML
    private Button nav_home;

    @FXML
    private Button nav_requests;

    @FXML
    private Button nav_shelters;

    /**
     * Navigates to the account screen.
     */
    @FXML
    void account(ActionEvent event) {
        System.out.println("account");
        App.setRoot(FxmlFiles.ACCOUNT_SETTINGS);
    }

    /**
     * Navigates to the home screen.
     */
    @FXML
    void home(ActionEvent event) {
        System.out.println("home");
        App.setRoot(FxmlFiles.HOME);
    }

    /**
     * Navigates to the requests screen.
     */
    @FXML
    void requests(ActionEvent event) {
        System.out.println("requests");
        App.setRoot(FxmlFiles.AVAILABLE_RELIEF_REQUESTS);
    }

    /**
     * Navigates to the shelters screen.
     */
    @FXML
    void shelters(ActionEvent event) {
        System.out.println("shelters");
        App.setRoot(FxmlFiles.FIND_SHELTERS);
    }

    /**
     * Returns to the previous application screen.
     */
    @FXML
    void back(ActionEvent event) {
        App.back();
    }

    /**
     * Initializes this component after its FXML fields have been injected.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
//        Parent root = App.getScene().getRoot();
//        HBox nav = new HBox();
//
//        nav_home = new Button();
//        nav_shelters = new Button();
//        nav_requests = new Button();
//        nav_account = new Button();
//        nav.getChildren().addAll(
//                nav_home,
//                nav_shelters,
//                nav_requests,
//                nav_account
//        );
//
//        for (Node navButton: nav.getChildren()) {
//            //((Parent)navButton).getChildren().addAll();
//        }

        nav_account.setOnAction(this::account);
        nav_home.setOnAction(this::home);
        nav_requests.setOnAction(this::requests);
        nav_shelters.setOnAction(this::shelters);
    }
}
