module com.example.virtualpetgame {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;


    opens com.example.virtualpetgame to javafx.fxml;
    exports com.example.virtualpetgame;
}