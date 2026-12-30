module finalyearprojects {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports finalyearprojects;
    opens finalyearprojects.controller to javafx.fxml;
}
