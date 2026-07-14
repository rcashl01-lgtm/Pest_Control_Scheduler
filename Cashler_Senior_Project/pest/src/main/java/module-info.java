module com.pestcontrol {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.pestcontrol to javafx.fxml;
    opens com.pestcontrol.ui.views to javafx.fxml;
    opens com.pestcontrol.ui.components to javafx.fxml;

    exports com.pestcontrol;
    exports com.pestcontrol.ui.views;
    exports com.pestcontrol.ui.components;
}