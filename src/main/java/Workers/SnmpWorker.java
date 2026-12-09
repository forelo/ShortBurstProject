package Workers;

import Config.ConfigLoader;
import Display.StageUpdater;
import Modules.DatabaseClass;
import Modules.DatabaseObjects.SnmpResultObject;
import Modules.SnmpClass;
import Objects.SnmpObject;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.snmp4j.smi.Variable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class SnmpWorker {
    // Stage (for update)
    Stage primaryStage;

    // Variables
    private final List<SnmpObject> snmpList = new ArrayList<>();
    private final SnmpClass snmpClass;
    private final DatabaseClass database;

    // Scheduler
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(
                    Thread.ofVirtual().factory()
            );
    private ScheduledFuture<?> future;
    private final AtomicBoolean started = new AtomicBoolean(false);

    // Constructor
    public SnmpWorker(Stage primaryStage) {
        snmpClass = new SnmpClass();
        database = new DatabaseClass();

        // Set stage
        this.primaryStage = primaryStage;
    }

    /*
     * Runnable method for virtual thread
     */

    private Runnable snmpRunner() {
        return () -> {
            // Run SNMP
            for (SnmpObject object : snmpList) {
                runSequence(object);
            }
            // SNMP done for this run

            // Update image
            Platform.runLater(() -> {
                // Update Graph after every cycle
                primaryStage.setScene(StageUpdater.updateScene());
            });
        };
    }

    /**
     *
     * @param object {@link SnmpObject}
     */
    private void runSequence(SnmpObject object) {
        try {
            // Stop when stop() is called
            if (!started.get()) {
                future.cancel(false);
            }

            // SNMP call
            Variable snmpResult = snmpClass.callSnmpHost(object);

            // Check response
            if (snmpResult == null) {
                System.out.println("SNMP result error ...");
                return;
            }

            // Database object
            SnmpResultObject result = new SnmpResultObject(
                    ConfigLoader.getProperty("snmp.deviceName"),
                    LocalDateTime.now(),
                    object.getOid(),
                    snmpResult.toString()
            );

            // Database
            database.save(result);

        } catch (RuntimeException exception) {
            System.out.println(exception.getMessage());
            future.cancel(false);
            scheduler.shutdown();
        }
    }

    /*
     * Start stop
     */

    public synchronized void start() {
        if (started.get()) return;

        // Start
        started.set(true);
        future = scheduler.scheduleAtFixedRate(snmpRunner(), 0, 5, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        started.set(false);
    }

    /*
     * Object list
     */

    public void addSnmpObject(SnmpObject object) {
        snmpList.add(object);
    }

    public void removeSnmpObject(SnmpObject object) {
        snmpList.remove(object);
    }
}
