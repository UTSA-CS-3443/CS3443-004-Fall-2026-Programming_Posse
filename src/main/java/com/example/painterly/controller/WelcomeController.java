package com.example.painterly.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.io.IOException;

/**
 * Controller for the Painterly welcome screen.
 * Handles user interactions with the main menu.
 */
public class WelcomeController {

    /**
     * Closes the application when the Close button is clicked.
     */
    @FXML
    private void handleClose() {
        Platform.exit();
    }

    @FXML
    private Button newPaintButton;
    /**
     * For now, will open the TEMPORARY New Paint screen.
     * throws IOException if the FXML file cannot be loaded.
     */
    @FXML
    private void handleNewPaint() throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource("/com/example/painterly/Canvas.fxml")
        );

        Stage stage = (Stage) newPaintButton.getScene().getWindow();

        stage.setScene(new Scene(root, 1100, 700));

        stage.setWidth(1120);
        stage.setHeight(780);

        stage.setMinWidth(1120);
        stage.setMinHeight(780);

        stage.centerOnScreen();
    }

    @FXML
    private Button galleryButton;
    /**
     * For now, will open the TEMPORARY Gallery screen.
     */
    @FXML
    private void handleGallery() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/painterly/Gallery.fxml"));

        galleryButton.getScene().setRoot(root);
    }




}

