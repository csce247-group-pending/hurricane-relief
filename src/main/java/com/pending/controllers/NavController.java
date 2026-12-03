package com.pending.controllers;

import com.pending.hurricanerelief.App;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

import java.net.URL;
import java.util.ResourceBundle;

public abstract class NavController extends ApplicationController implements Initializable {
    @FXML
    private Button nav_account;

    @FXML
    private Button nav_home;

    @FXML
    private Button nav_requests;

    @FXML
    private Button nav_shelters;

    @FXML
    void account(ActionEvent event) {
        System.out.println("account");
    }

    @FXML
    void home(ActionEvent event) {
        System.out.println("home");
        App.setRoot("home");
    }

    @FXML
    void requests(ActionEvent event) {
        System.out.println("requests");
        App.setRoot("available_relief_requests");
    }

    @FXML
    void shelters(ActionEvent event) {
        System.out.println("shelters");
        App.setRoot("find_shelters");
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        nav_account.setOnAction(this::account);
        nav_home.setOnAction(this::home);
        nav_requests.setOnAction(this::requests);
        nav_shelters.setOnAction(this::shelters);
    }
}