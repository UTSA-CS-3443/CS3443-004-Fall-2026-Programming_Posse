module com.example.painterly {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.painterly to javafx.fxml;

    opens controller to javafx.fxml;

    exports com.example.painterly;
}