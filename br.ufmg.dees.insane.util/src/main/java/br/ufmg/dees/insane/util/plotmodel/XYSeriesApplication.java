package br.ufmg.dees.insane.util.plotmodel;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ListIterator;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtilities;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.ApplicationFrame;
import org.jfree.ui.RefineryUtilities;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class XYSeriesApplication extends ApplicationFrame {

  private static final long serialVersionUID = 1L;

  public XYSeriesApplication(final String title) {
    super(title);
    // TODO Auto-generated constructor stub
  }
  
  public void loadData(String title, String dataSerieTitle, List<IPoint3d> dataPoints) {
    final XYSeries series = new XYSeries(dataSerieTitle);
    ListIterator<IPoint3d> dataIterator = dataPoints.listIterator();
    while (dataIterator.hasNext()) {
      IPoint3d dataPoint = dataIterator.next();
      series.add(dataPoint.getX(), dataPoint.getY());
    }
    final XYSeriesCollection data = new XYSeriesCollection(series);
    final JFreeChart chart = ChartFactory.createScatterPlot( //ChartFactory.createXYLineChart(
    "DISPLACEMENT CORRELATION METHOD",
    "POSITION RELATIVE TO CRACK TIP VERTEX", 
    "K_I PARAMETERS", 
    data,
    PlotOrientation.VERTICAL,
    true,
    true,
    false
    );

    final ChartPanel chartPanel = new ChartPanel(chart);
    chartPanel.setPreferredSize(new java.awt.Dimension(500, 270));
    setContentPane(chartPanel);
  }
  
  public void saveChartAsPNG(String fileName, String title, String dataSerieTitle, List<IPoint3d> dataPoints) {
    final XYSeries series = new XYSeries(dataSerieTitle);
    ListIterator<IPoint3d> dataIterator = dataPoints.listIterator();
    while (dataIterator.hasNext()) {
      IPoint3d dataPoint = dataIterator.next();
      series.add(dataPoint.getX(), dataPoint.getY());
    }
    final XYSeriesCollection data = new XYSeriesCollection(series);
    final JFreeChart chart = ChartFactory.createScatterPlot( //ChartFactory.createXYLineChart(
    title,
    "POSITION RELATIVE TO CRACK TIP VERTEX", 
    "K_I PARAMETERS", 
    data,
    PlotOrientation.VERTICAL,
    true,
    true,
    false
    );
    
    File file = new File(fileName);
    try {
      ChartUtilities.saveChartAsPNG(file, chart, 1000, 540);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  public static void main(final String[] args, List<IPoint3d> dataPoints, String fileName) {

    final XYSeriesApplication demo = new XYSeriesApplication("DCM Series Test");
    demo.loadData("DCM", "DCM data", dataPoints);
    demo.pack();
    RefineryUtilities.centerFrameOnScreen(demo);
    demo.setVisible(true);
  }

}
