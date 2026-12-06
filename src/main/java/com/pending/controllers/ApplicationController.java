package com.pending.controllers;

import com.pending.model.Application;
import com.pending.model.data.serializables.User;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Provides shared access to the application model for screen controllers.
 */
public abstract class ApplicationController implements Initializable {
    Application application;
    User user;

    /**
     * Creates a new ApplicationController instance.
     */
    public ApplicationController() {
        application = Application.getInstance();
        user = application.getCurrentUser();
    }
}
