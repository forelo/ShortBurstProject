package Display;

import Modules.DatabaseObjects.SnmpResultObject;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.XYChart;

import java.awt.image.BufferedImage;
import java.util.List;

public class GraphSceneCreator {

    public StackPane generateStage(List<SnmpResultObject> snmpValues) {
        // Render display
        GraphDisplay display = new GraphDisplay(snmpValues);
        XYChart chart = display.getChart();

        // Wrap into SwingNode, dynamic
        //SwingNode node = new SwingNode();
        //node.setContent(new XChartPanel<>(chart));

        // Static image
        BufferedImage img = BitmapEncoder.getBufferedImage(chart);
        ImageView view = new ImageView(SwingFXUtils.toFXImage(img, null));

        // Create a StackPane
        return new StackPane(view);
    }
}
