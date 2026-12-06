package com.pending.controllers;

import com.pending.controllers.utils.FxmlFiles;

import com.pending.hurricanerelief.App;
import com.pending.model.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Handles user sign-in and navigation to account creation.
 */
public class LoginController extends ApplicationController implements Initializable {
    @FXML
    private Button btn_create_account;

    @FXML
    private Button btn_sign_in;

    @FXML
    private TextField email_field;

    @FXML
    private PasswordField password_field;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        btn_sign_in.setOnAction(this::login);
        btn_create_account.setOnAction(event -> App.navigateTo(FxmlFiles.CREATE_ACCOUNT));
    }

    @FXML
    void login(ActionEvent event) {
        String email = email_field.getText();
        String password = password_field.getText();
        // email = "heisenberg@aol.com";
        // password = "!mTh3Cook";
//        email = "rosa.delgado@example.com";
//        password = "RosaStrong2026!";
        // email = "averagejoe@gmail.com";
        // password = "password1";
        // email = "jimmycarter@gmail.com";
        // password = "Buddy1&";
        // email = "felix.mendelssohn@sheltermanager.org";
        // password = "S@xUndV10lins";
        String loginResult = application.attemptLogin(email, password);
        System.out.println(loginResult);
        if (loginResult != null) App.setRoot(FxmlFiles.HOME);
    }
}
