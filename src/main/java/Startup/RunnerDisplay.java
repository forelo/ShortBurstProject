package Startup;

import Config.ConfigLoader;
import Display.GraphSceneCreator;
import Modules.DatabaseClass;
import Modules.DatabaseObjects.SnmpResultObject;
import Modules.SnmpObjects.CommunityTarget;
import Workers.SnmpWorker;
import Objects.SnmpObject;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.snmp4j.mp.SnmpConstants;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class RunnerDisplay extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Config parameter check
        if (!checkConfig()) {
            System.out.println("Configuration chack failed ...");
            Platform.exit();
            return;
        }

        // Background worker
        Thread.startVirtualThread(this::startBackgroundWorker);

        // Display
        updateStage(primaryStage).show();
    }

    private Stage updateStage(Stage primaryStage) {
        DatabaseClass database = new DatabaseClass();
        GraphSceneCreator scene = new GraphSceneCreator();

        // Get data from database
        List<SnmpResultObject> objectList = database.getRange(
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now()
        );

        // Create scene
        primaryStage.initStyle(StageStyle.DECORATED);
        primaryStage.setTitle("Bandwidth monitor");
        primaryStage.setScene(
                new Scene(
                        scene.generateStage(objectList)
                )
        );

        return primaryStage;
    }

    private boolean checkConfig() {
        if (Objects.equals(ConfigLoader.getProperty("snmp.deviceName"), "")) {
            return false;
        }
        if (Objects.equals(ConfigLoader.getProperty("snmp.serverIp"), "")) {
            return false;
        }
        if (Objects.equals(ConfigLoader.getProperty("db.url"), "")) {
            return false;
        }
        return !Objects.equals(ConfigLoader.getProperty("db.user"), "");
    }

    private void startBackgroundWorker() {
        // Create SNMP objects
        SnmpObject snmpWAN_IN = new SnmpObject(
                new CommunityTarget(
                        ConfigLoader.getProperty("snmp.serverIp"),
                        SnmpConstants.version2c
                ),
                ConfigLoader.getProperty("snmp.OID.WAN.IN")
        );
        SnmpObject snmpWAN_OUT = new SnmpObject(
                new CommunityTarget(
                        ConfigLoader.getProperty("snmp.serverIp"),
                        SnmpConstants.version2c
                ),
                ConfigLoader.getProperty("snmp.OID.WAN.OUT")
        );

        SnmpWorker worker = new SnmpWorker();

        worker.addSnmpObject(snmpWAN_IN);
        worker.addSnmpObject(snmpWAN_OUT);

        worker.start();
    }
}
