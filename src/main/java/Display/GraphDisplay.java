package Display;

import Config.ConfigLoader;
import Modules.DatabaseObjects.SnmpResultObject;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.style.Styler;

import java.util.ArrayList;
import java.util.HashMap;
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

        List<Double> yList;
        List<Double> xList;

        // Title
        HashMap<String, String> wanInfo = new HashMap<>();
        wanInfo.put(ConfigLoader.getProperty("snmp.OID.WAN.IN"), "WAN IN");
        wanInfo.put(ConfigLoader.getProperty("snmp.OID.WAN.OUT"), "WAN OUT");

        // Map the map to Series
        for (var entry : chartValueMap.entrySet()) {
            // Y-axis
            yList = entry.getValue().stream().map(Double::valueOf)
                    .filter(v -> !v.isInfinite() && !v.isNaN())
                    .toList();
            // X-axis
            xList = new ArrayList<>();
            for (int i = 0; i < yList.size(); i++)
                xList.add((double) i);

            // Skip when data is null / table empty
            if (yList.isEmpty())
                continue;

            // Title and add X/Y-list to chart
            chart.addSeries(wanInfo.get(entry.getKey()), xList, yList);
        }

        // Return chart
        return chart;
    }

    private void setChartMakeUp() {
        chart = new XYChartBuilder().width(600).height(300).title("Bandwidth").xAxisTitle("Time").yAxisTitle("KBps").build();

        // Important, Anchor y-axis to zero
        chart.getStyler().setYAxisMin(0.0);

        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Line);
        chart.getStyler().setChartTitleVisible(true);
        chart.getStyler().setAxisTitlesVisible(true);
        // Hide X-axis values
        chart.getStyler().setXAxisTicksVisible(false);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.OutsideS);
        chart.getStyler().setPlotMargin(0);
        chart.getStyler().setMarkerSize(3);
        chart.getStyler().setPlotContentSize(0.95);
    }
}
