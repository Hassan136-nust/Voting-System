module com.example.plzz {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    requires webcam.capture;
    requires javafx.swing;
    requires jakarta.mail;
    requires jdk.httpserver;

    opens com.example.plzz to javafx.fxml;
    exports com.example.plzz;
}
