/**
 * Defines the module for the Balaji Kirana application.
 */
module com.balajikirana {
    // JavaFX modules required by the application
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

   

    // AWT is needed for the Desktop class to open files
    requires java.desktop;

    // Open our packages to other modules for reflection and FXML loading
    opens com.balajikirana.controller to javafx.fxml;
    opens com.balajikirana.model to javafx.base;
    exports com.balajikirana;
}

