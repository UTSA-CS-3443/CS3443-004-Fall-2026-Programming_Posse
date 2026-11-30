module com.example.painterly {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;
    requires java.desktop;


    opens com.example.painterly to javafx.fxml;
    exports com.example.painterly;
    exports com.example.painterly.controller;
    opens com.example.painterly.controller to javafx.fxml;
}