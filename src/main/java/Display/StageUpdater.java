package Display;

import Modules.DatabaseClass;
import Modules.DatabaseObjects.SnmpResultObject;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.time.LocalDateTime;
import java.util.List;

public class StageUpdater {
    private static final DatabaseClass database = new DatabaseClass();

    private StageUpdater() {
    }

    public static Stage update(Stage primaryStage) {
        // Create scene
        primaryStage.initStyle(StageStyle.DECORATED);
        primaryStage.setTitle("Bandwidth monitor");
        primaryStage.setScene(
                updateScene()
        );

        return primaryStage;
    }

    public static Scene updateScene() {
        GraphSceneCreator scene = new GraphSceneCreator();

        // Get data from database
        List<SnmpResultObject> objectList = database.getRange(
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now()
        );

        return new Scene(
                scene.generateStage(objectList)
        );
    }
}
