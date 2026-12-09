package com.example.painterly.controller; //push this

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;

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
    @FXML //////
    private void handleNewPaint() throws IOException {

        Stage mainStage = (Stage) newPaintButton.getScene().getWindow();

        FXMLLoader settingsLoader = new FXMLLoader(
                getClass().getResource("/com/example/painterly/CanvasSettings.fxml")
        );

        Parent settingsRoot = settingsLoader.load();

        CanvasSettingsController settingsController = settingsLoader.getController();

        Stage settingsStage = new Stage();
        settingsStage.setTitle("Canvas Settings");
        settingsStage.initOwner(mainStage);
        settingsStage.initModality(Modality.WINDOW_MODAL);
        settingsStage.setScene(new Scene(settingsRoot));

        settingsStage.setWidth(500);
        settingsStage.setHeight(400);
        settingsStage.setMinWidth(420);
        settingsStage.setMinHeight(350);
        settingsStage.centerOnScreen();

        settingsController.setCallback((width, height, background) -> {

            try {
                FXMLLoader canvasLoader = new FXMLLoader(
                        getClass().getResource("/com/example/painterly/Canvas.fxml")
                );

                Parent canvasRoot = canvasLoader.load();

                CanvasController canvasController =
                        canvasLoader.getController();

                canvasController.applyCanvasSettings(name, width, height, background);

                canvasController.getCanvas().setName(name);
                
                mainStage.setScene(new Scene(canvasRoot, 1100, 700));
                mainStage.setTitle(name);
                mainStage.setWidth(1120);
                mainStage.setHeight(780);
                mainStage.setMinWidth(1120);
                mainStage.setMinHeight(780);
                mainStage.centerOnScreen();

            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Canvas Error");
                alert.setHeaderText("Unable to open Canvas");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        });

        settingsStage.showAndWait();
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


