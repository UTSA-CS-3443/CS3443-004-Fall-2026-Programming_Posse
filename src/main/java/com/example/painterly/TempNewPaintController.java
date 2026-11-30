package com.example.painterly;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;

import java.io.IOException;

public class TempNewPaintController {

    @FXML
    private Button backButton;

    /**
     * Returns to the Welcome Screen.
     * @throws IOException if fxml cannot be loaded.
     */
    @FXML
    private void handleBack() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("welcome-view.fxml"));

        backButton.getScene().setRoot(root);
    }






}
