/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.xyzplot.io;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.InputOutputFiles;
import br.ufmg.dees.insane.util.plotmodel.Axis;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;

import java.io.FileReader;
import java.io.PrintStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.StringTokenizer;

/**
 * Class to read a file.
 * 
 * @author Samuel
 *
 */
public class XyzPlotFile {

  private static double oX = 0.0;
  private static double oY = 0.0;
  private static double eX = 0.0;
  private static double eY = 0.0;

  /**
   * .
   * 
   * @param printer printer
   * @param xyPlot model
   */
  public static void fillFileFromModel(PrintStream printer, PlotModel xyPlot) {
    DecimalFormat numberFormat = new DecimalFormat();
    numberFormat.setDecimalSeparatorAlwaysShown(true);
    numberFormat.setGroupingUsed(false);
    numberFormat.setMaximumFractionDigits(15);
    numberFormat.setMinimumFractionDigits(15);
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator(',');
    numberFormat.setDecimalFormatSymbols(fsym);

    Axis axisX = xyPlot.getAxisList().get(0);
    Axis axisY = xyPlot.getAxisList().get(1);

    printer.println("%BEGIN_PLOT_DATA");
    printer.println(xyPlot.getTitle() + "\t" + (xyPlot.getSequencesList()).size() + "\t"
        + axisX.getLabel() + "\t\t" + axisY.getLabel());
    printer.println("%END_PLOT_DATA");

    for (int i = 0; i < xyPlot.getSequencesList().size(); i++) {
      ISequence seq = xyPlot.getSequencesList().get(i);
      printer.println("-------------------------------------------------"
          + "--------------------------------------------------------------------------");
      printer.println("Sequence: " + seq.getLabel().trim());
      printer.println("-------------------------------------------------" + ""
          + "--------------------------------------------------------------------------");

      printer.println("%BEGIN_SEQUENCE_" + (i + 1));
      printer.println(seq.getLabel().trim());
      printer.println("%BEGIN_TABLE");
      for (int j = 0; j < seq.getPointsList().size(); j++) {
        String xaux = numberFormat.format(seq.getPointsList().get(j).getX());
        String yaux = numberFormat.format(seq.getPointsList().get(j).getY());
        printer.println(xaux.replace(".", "") + "\t\t" + yaux.replace(".", ""));
      }
      printer.println("%END_TABLE");
      printer.println("%END_SEQUENCE_" + (xyPlot.getSequencesList()).size());

      printer.println("\n");
    }
    printer.flush();
    printer.close();
  }

  /**
   * Fill model.
   * @param reader reader
   * @return data
   * @throws Exception e
   */
  public static PlotModel fillModelFromFile(FileReader reader) throws Exception {
    PlotModel model = new PlotModel();
    String info = readModelInfo(reader);
    StringTokenizer st = new StringTokenizer(info);
    String title = st.nextToken();
    model.setParentModelTitle(title);
    int nseqs = Integer.parseInt(st.nextToken());
    
    ArrayList<ISequence> sequences = new ArrayList<ISequence>();
    for (int i = 0; i < nseqs; i++) {
      sequences.add(readSequence(reader, i + 1));
    }

    IPoint3d originX = new IPoint3d(oX, oY);
    IPoint3d endX = new IPoint3d(eX, oY);
    
    String xlabel = st.nextToken();
    Axis xaxis = new Axis(xlabel, originX, endX);
    xaxis.setMainMark(Math.abs(eX - oX) / 10);
    xaxis.setSecondaryMark(Math.abs(eX - oX) / 20);
    
    String ylabel = st.nextToken();
    Axis yaxis = new Axis(ylabel, originX, endX);
    yaxis.setMainMark(Math.abs(eY - oY) / 10);
    yaxis.setSecondaryMark(Math.abs(eY - oY) / 20);
    
    ArrayList<Axis> axis = new ArrayList<Axis>();
    axis.add(xaxis);
    axis.add(yaxis);

    model.setAxisList(axis);
    model.setSequencesList(sequences);

    return model;
  }

  /**
   * Read model info.
   * @param fi reader
   * @return data
   */
  public static String readModelInfo(FileReader fi) {
    InputOutputFiles.findLineStartingWithString(fi, "%BEGIN_PLOT_DATA");
    String line = "";
    try {
      line = InputOutputFiles.readLine(fi);
    } catch (Exception exc) {
      exc.printStackTrace();
    }
    return line;
  }

  /**
   * Read sequence.
   * @param reader reader
   * @param seqId sequence index
   * @return sequence
   * @throws Exception e
   */
  public static ISequence readSequence(FileReader reader, int seqId) throws Exception {
    InputOutputFiles.findLineStartingWithString(reader, "%BEGIN_SEQUENCE_" + seqId);
    String segLabel = InputOutputFiles.readLine(reader);
    InputOutputFiles.findLineStartingWithString(reader, "%BEGIN_TABLE");
    String line = "";
    ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
    ISequence sequence = new ISequence();
    sequence.setLabel(segLabel);
    double xmin = 0.0;
    double ymin = 0.0;
    double xmax = 0.0;
    double ymax = 0.0;
    boolean isFirst = true;
    try {
      while (!line.startsWith("%END_TABLE")) {
        line = InputOutputFiles.readLine(reader);
        if (line.startsWith("%END_TABLE")) {
          break;
        }
        StringTokenizer st = new StringTokenizer(line);
        double xcoord = Double.parseDouble(st.nextToken().replace(",", "."));
        double ycoord = Double.parseDouble(st.nextToken().replace(",", "."));

        // find max and min values
        if (isFirst) {
          xmin = xcoord;
          ymin = ycoord;
          xmax = xcoord;
          ymax = ycoord;
          isFirst = false;
        } else {

          if (xcoord < xmin) {
            xmin = xcoord;
          }
          if (ycoord < ymin) {
            ymin = ycoord;
          }

          if (xcoord > xmax) {
            xmax = xcoord;
          }
          if (ycoord > ymax) {
            ymax = ycoord;
          }
        }

        IPoint3d point = new IPoint3d(xcoord, ycoord);
        pointList.add(point);
      }
    } catch (Exception exc) {
      exc.printStackTrace();
    }

    sequence.setPointsList(pointList);

    IPoint3d inf = new IPoint3d(xmin, ymin);
    IPoint3d sup = new IPoint3d(xmax, ymax);

    sequence.setInfLimit(inf);
    sequence.setSupLimit(sup);
    
    return sequence;
  }

}
