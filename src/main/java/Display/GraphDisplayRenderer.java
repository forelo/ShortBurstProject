package Display;

import Modules.DatabaseClass;
import Modules.DatabaseObjects.SnmpResultObject;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.time.LocalDateTime;
import java.util.List;

public class GraphDisplayRenderer extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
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

        // Display
        primaryStage.show();
    }
}
