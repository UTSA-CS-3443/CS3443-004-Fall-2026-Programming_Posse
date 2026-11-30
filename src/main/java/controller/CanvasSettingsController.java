
package controller;

import javafx.fxml.FXML;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class CanvasSettingsController {

    @FXML
    private TextField widthField;

    @FXML
    private TextField heightField;

    @FXML
    private ColorPicker backgroundPicker;

    private CanvasSettingsCallback callback;

    public void setCurrentSettings(int width, int height, Color background) {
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
            int width = Integer.parseInt(widthField.getText().trim());
            int height = Integer.parseInt(heightField.getText().trim());

            if (width <= 0 || height <= 0 || width > 2000 || height > 2000) {
                return;
            }

            if (callback != null) {
                callback.apply(width, height, backgroundPicker.getValue());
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
        void apply(int width, int height, Color background);
    }
}
