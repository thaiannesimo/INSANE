package br.ufmg.dees.insane.util.plotmodel;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ListIterator;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.ui.ApplicationFrame;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.RefineryUtilities;

public class XySeriesApplication extends ApplicationFrame {

  private static final long serialVersionUID = 1L;

  public XySeriesApplication(final String title) {
    super(title);
    // TODO Auto-generated constructor stub
  }
  
  /**
   * Loads provided data points into this XySeriesApplication class and creates a chart.
   * @param title the title of the XySeriesApplication
   * @param dataSerieTitle the title of the data series
   * @param dataPoints the provided data points
   */
  public void loadData(String title, String dataSerieTitle, List<IPoint3d> dataPoints) {
    final XYSeries series = new XYSeries(dataSerieTitle);
    ListIterator<IPoint3d> dataIterator = dataPoints.listIterator();
    while (dataIterator.hasNext()) {
      IPoint3d dataPoint = dataIterator.next();
      series.add(dataPoint.getX(), dataPoint.getY());
    }
    final XYSeriesCollection data = new XYSeriesCollection(series);
    final JFreeChart chart = ChartFactory.createScatterPlot(//ChartFactory.createXYLineChart(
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
  
  /**
   * Plots the provided data points into an image (png) file.
   * @param fileName the png file name 
   * @param title the title of the chart
   * @param dataSerieTitle the data series title
   * @param dataPoints the provided data points
   */
  public void saveChartAsPng(String fileName, String title, String dataSerieTitle, List<IPoint3d> dataPoints) {
    final XYSeries series = new XYSeries(dataSerieTitle);
    ListIterator<IPoint3d> dataIterator = dataPoints.listIterator();
    while (dataIterator.hasNext()) {
      IPoint3d dataPoint = dataIterator.next();
      series.add(dataPoint.getX(), dataPoint.getY());
    }
    final XYSeriesCollection data = new XYSeriesCollection(series);
    final JFreeChart chart = ChartFactory.createScatterPlot(//ChartFactory.createXYLineChart(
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
      ChartUtils.saveChartAsPNG(file, chart, 1000, 540);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  /**
   * The main method for the class XySeriesApplication. This class plots a chart into an image (png) chart
   * @param args the provided arguments
   * @param dataPoints the provided data points
   * @param fileName the provided file name
   */
  public static void main(final String[] args, List<IPoint3d> dataPoints, String fileName) {

    final XySeriesApplication demo = new XySeriesApplication("DCM Series Test");
    demo.loadData("DCM", "DCM data", dataPoints);
    demo.pack();
    RefineryUtilities.centerFrameOnScreen(demo);
    demo.setVisible(true);
  }

}
