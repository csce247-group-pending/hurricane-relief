package com.pending.controllers;

import com.pending.model.Application;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

public abstract class ApplicationController implements Initializable {
    Application application;

    public ApplicationController() {
        application = Application.getInstance();
    }
}
