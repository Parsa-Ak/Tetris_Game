module com.example.oosdtetrisgroup1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.desktop;

    opens com.example.oosdtetrisgroup1 to javafx.fxml;
    exports com.example.oosdtetrisgroup1;
    exports com.example.oosdtetrisgroup1.controller;
    opens com.example.oosdtetrisgroup1.controller to javafx.fxml;
    exports com.example.oosdtetrisgroup1.model;
    opens com.example.oosdtetrisgroup1.model to javafx.fxml;
    opens com.example.oosdtetrisgroup1.ui to javafx.fxml;
    exports com.example.oosdtetrisgroup1.interfaces;
    opens com.example.oosdtetrisgroup1.interfaces to javafx.fxml;
}