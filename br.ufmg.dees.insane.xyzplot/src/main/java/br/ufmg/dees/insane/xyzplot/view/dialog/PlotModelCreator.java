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

package br.ufmg.dees.insane.xyzplot.view.dialog;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotmodel.Axis;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.text.DecimalFormat;
import java.util.ArrayList;

/**
 * This class interprets some sequences and creates PlotModels.
 * 
 * @author Samuel Penna, Filipe Emanuel.
 * @since October 2012.
 */
public class PlotModelCreator {

  /**
   * PlotModel.
   * @param data A String.
   * @return A PlotModel.
   */
  public static PlotModel createPlotModelSequences(String data) {

    DecimalFormat exp = new DecimalFormat("0.00E00");

    IPoint3d originX = new IPoint3d(0.0, 0.0);
    IPoint3d endX = new IPoint3d(1.0, 0.0);
    Axis xaxis = new Axis("Sequences", originX, endX);
    xaxis.setMainMark(0.1);
    xaxis.setSecondaryMark(0.05);
    xaxis.setNumberFormat(exp);

    IPoint3d originY = new IPoint3d(0.0, -250.0);
    IPoint3d endY = new IPoint3d(0.0, 150.0);
    Axis yaxis = new Axis("Sequences", originY, endY);
    yaxis.setMainMark(21.0);
    yaxis.setSecondaryMark(6.0);
    yaxis.setNumberFormat(exp);

    ArrayList<Axis> axisList = new ArrayList<Axis>();
    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    try {

      String line = "";
      BufferedReader reader = new BufferedReader(new StringReader(data));

      int cont = 0;
      while ((line = reader.readLine()) != null) {

        String[] dataValue = null;

        dataValue = line.split("\t");
        sequenceList.add(new ISequence());
        sequenceList.get(cont).setLabel(dataValue[0]);

        ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();

        line = reader.readLine();
        dataValue = line.split("\t");
        for (int i = 0; i < dataValue.length; i++) {
          pointsList.add(new IPoint3d());
        }
        for (int i = 0; i < dataValue.length; i++) {
          pointsList.get(i).setX(Double.parseDouble(dataValue[i]));
        }

        line = reader.readLine();
        dataValue = line.split("\t");
        for (int i = 0; i < dataValue.length; i++) {
          pointsList.get(i).setY(Double.parseDouble(dataValue[i]));
        }

        sequenceList.get(cont).setPointsList(pointsList);
        sequenceList.get(cont).setInfLimit(sequenceList.get(cont).getPointsList().get(0));
        sequenceList.get(cont).setSupLimit(sequenceList.get(cont).getPointsList()
            .get(sequenceList.get(cont).getPointsList().size() - 1));

        line = reader.readLine();

        cont++;

      }

    } catch (IOException exc) {
      exc.printStackTrace();
    }

    PlotModel graphicTest = new PlotModel("Sequences", "Sequences", axisList, sequenceList);

    return graphicTest;
  }

  /**
   * createPlotModelSequences.
   * @param sequenceList A array of isequences.
   * @return A PlotModel.
   */
  public static PlotModel createPlotModelSequences(ArrayList<ISequence> sequenceList) {

    DecimalFormat exp = new DecimalFormat("0.00E00");

    IPoint3d originX = new IPoint3d(0.0, 0.0);
    IPoint3d endX = new IPoint3d(1.0, 0.0);
    Axis xaxis = new Axis("Sequences", originX, endX);
    xaxis.setMainMark(0.1);
    xaxis.setSecondaryMark(0.05);
    xaxis.setNumberFormat(exp);

    IPoint3d originY = new IPoint3d(0.0, -250.0);
    IPoint3d endY = new IPoint3d(0.0, 150.0);
    Axis yaxis = new Axis("Sequences", originY, endY);
    yaxis.setMainMark(21.0);
    yaxis.setSecondaryMark(6.0);
    yaxis.setNumberFormat(exp);

    ArrayList<Axis> axisList = new ArrayList<Axis>();

    PlotModel graphicTest = new PlotModel("Sequences", "Sequences", axisList, sequenceList);

    return graphicTest;

  }

  /**
   * createPlotModelMaxValues.
   * @param data A String.
   * @return A PlotModel.
   */
  public static PlotModel createPlotModelMaxValues(String data) {

    DecimalFormat exp = new DecimalFormat("0.00E00");

    IPoint3d originX = new IPoint3d(0.0, 0.0);
    IPoint3d endX = new IPoint3d(1.0, 0.0);
    Axis xaxis = new Axis("Sequences", originX, endX);
    xaxis.setMainMark(0.1);
    xaxis.setSecondaryMark(0.05);
    xaxis.setNumberFormat(exp);

    IPoint3d originY = new IPoint3d(0.0, -250.0);
    IPoint3d endY = new IPoint3d(0.0, 150.0);
    Axis yaxis = new Axis("Sequences", originY, endY);
    yaxis.setMainMark(21.0);
    yaxis.setSecondaryMark(6.0);
    yaxis.setNumberFormat(exp);

    ArrayList<Axis> axisList = new ArrayList<Axis>();
    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    try {

      String line = "";
      BufferedReader reader = new BufferedReader(new StringReader(data));

      String[] dataValue = null;
      line = reader.readLine();
      int cont1 = 0;
      while ((line = reader.readLine()) != null) {

        dataValue = line.split("\t");
        sequenceList.add(new ISequence());
        sequenceList.get(cont1).setLabel(dataValue[0]);

        ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();
        sequenceList.get(cont1).setPointsList(pointsList);

        int cont2 = 0;
        boolean stillPoints = true;
        line = reader.readLine();

        while (stillPoints) {
          dataValue = line.split("\t");
          pointsList.add(new IPoint3d());
          pointsList.get(cont2).setX(Double.parseDouble(dataValue[0]));
          pointsList.get(cont2).setY(Double.parseDouble(dataValue[1]));
          cont2++;
          line = reader.readLine();
          if (line == null || line.equals("")) {
            stillPoints = false;
          }
        }
        cont1++;
      }
    } catch (IOException exc) {
      exc.printStackTrace();
    }

    PlotModel graphicTest = new PlotModel("Sequences", "Sequences", axisList, sequenceList);

    return graphicTest;

  }

}
