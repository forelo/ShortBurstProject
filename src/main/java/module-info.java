module ShortBurstProject {
    requires javafx.controls;
    requires javafx.fxml;
    requires xchart;
    requires jakarta.persistence;
    requires org.snmp4j;
    requires org.hibernate.orm.core;
    requires javafx.swing;

    exports Display;
    exports Modules.Interfaces;
    exports Modules.DatabaseObjects;
    exports Objects;
    exports Workers;
    exports Startup;

    opens Display to javafx.fxml;   // FXML needs reflection access to your controller
    opens Modules.DatabaseObjects;  // Needed for org.hibernate.cfg
    opens Startup to javafx.fxml;
}
