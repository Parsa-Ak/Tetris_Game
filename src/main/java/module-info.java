module com.example.oosdtetrisgroup1 {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.oosdtetrisgroup1 to javafx.fxml;
    exports com.example.oosdtetrisgroup1;
}