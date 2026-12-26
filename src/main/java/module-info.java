module com.example.projectmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports com.example.projectmanager;
    opens com.example.projectmanager.controller to javafx.fxml;
}
