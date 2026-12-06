package Display;

import Modules.DatabaseObjects.SnmpResultObject;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.style.Styler;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GraphDisplay {
    private XYChart chart;
    private List<SnmpResultObject> snmpValues;

    public GraphDisplay(List<SnmpResultObject> snmpValues) {
        this.snmpValues = snmpValues;
        setChartMakeUp();
    }

    public XYChart updateList(List<SnmpResultObject> snmpValues) {
        this.snmpValues = snmpValues;
        return render();
    }

    public XYChart getChart() {
        return render();
    }

    private XYChart render() {
        // Transform data into a map
        Map<String, List<String>> chartValueMap = snmpValues.stream()
                .collect(Collectors.groupingBy(
                                SnmpResultObject::getOid,
                                Collectors.mapping(SnmpResultObject::getValue, Collectors.toList())
                        )
                );

        // Map the map to Series
        for (var entry : chartValueMap.entrySet()) {
            List<Double> yList = entry.getValue().stream().map(Double::valueOf).toList();
            chart.addSeries(entry.getKey(), yList);
        }

        // Return chart
        return chart;
    }

    private void setChartMakeUp() {
        chart = new XYChartBuilder().width(600).height(500).title("Bandwidth").build();

        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Line);
        chart.getStyler().setChartTitleVisible(true);
        chart.getStyler().setAxisTitlesVisible(false);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideSW);
        chart.getStyler().setMarkerSize(16);
    }
}
