package com.example.painterly.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class CanvasSettingsController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField widthField;

    @FXML
    private TextField heightField;

    @FXML
    private ColorPicker backgroundPicker;

    private CanvasSettingsCallback callback;

    public void setCurrentSettings(String name, int width, int height, Color background) {
        nameField.setText(name);
        widthField.setText(String.valueOf(width));
        heightField.setText(String.valueOf(height));
        backgroundPicker.setValue(background);
    }

    public void setCallback(CanvasSettingsCallback callback) {
        this.callback = callback;
    }

    @FXML
    private void applySettings() {
        try {
            String name = nameField.getText().trim();
            int width = Integer.parseInt(widthField.getText().trim());
            int height = Integer.parseInt(heightField.getText().trim());

            if(name.isEmpty()){
                return;
            }

            if (width <= 0 || height <= 0 || width > 2000 || height > 2000) {
                return;
            }

            if (callback != null) {
                callback.apply(name, width, height, backgroundPicker.getValue());
            }

            closeWindow();

        } catch (NumberFormatException e) {
            // Invalid dimensions: keep the window open.
        }
    }

    @FXML
    private void cancelSettings() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) widthField.getScene().getWindow();
        stage.close();
    }

    public interface CanvasSettingsCallback {
        void apply(String name, int width, int height, Color background);
    }
}

