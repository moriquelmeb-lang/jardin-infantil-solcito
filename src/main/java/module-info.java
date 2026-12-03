module grupo_4.solcitos {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens grupo_4.solcitos to javafx.fxml;
    exports grupo_4.solcitos;
    exports Controller;
    opens Controller to javafx.fxml;

}