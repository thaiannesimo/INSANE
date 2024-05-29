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

package br.ufmg.dees.insane.xyzplot.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotmodel.Axis;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.model.SequenceDataStatistics;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;

import java.awt.geom.Rectangle2D;
import java.util.ArrayList;

import javax.swing.JInternalFrame;

/**
 * .
 * 
 * @author Samuel Silva Penna
 */
public class MediaCurveCommand implements Command {

  private InternalInterfaceXyzPlot intFrame;

  /**
   * The constructor of this class.
   * 
   * @param parent parent interface.
   */
  public MediaCurveCommand(JInternalFrame parent) {
    this.intFrame = (InternalInterfaceXyzPlot) parent;
  }

  @Override
  public void execute() {
    PlotModel plotModel = this.intFrame.getPlotModel();

    ArrayList<ArrayList<IPoint3d>> data = new ArrayList<ArrayList<IPoint3d>>();

    ArrayList<ISequence> sequences = plotModel.getSequencesList();
    for (int i = 0; i < sequences.size(); i++) {
      data.add(sequences.get(i).getPointsList());
    }

    SequenceDataStatistics stat = new SequenceDataStatistics();
    stat.setSequences(data);

    ArrayList<IPoint3d> max = stat.getEnvoltoriaMaxY();
    ISequence seqMax = new ISequence();
    seqMax.setPointsList(max);

    ArrayList<IPoint3d> min = stat.getEnvoltoriaMinY();
    ISequence seqMin = new ISequence();
    seqMin.setPointsList(min);

    ArrayList<IPoint3d> med = stat.getMedia();
    ISequence seqMed = new ISequence();
    seqMed.setPointsList(med);

    // Criando o modelo de grafico
    PlotModel newPlotModel = new PlotModel();

    // Adicionando as sequencias no modelo de gráfico
    newPlotModel.add(seqMax);
    newPlotModel.add(seqMin);
    newPlotModel.add(seqMed);

    // Adicionando os eixos no modelo de grafico
    // OBS: o parametro é o modelo antigo pois os eixo com os título estão especificados lá.
    // No novo modelo estão sendo definidos baseados no modelo de referência
    newPlotModel.setAxisList(this.getAxis(plotModel));

    InternalInterfaceXyzPlot xyPlotIntFrame = new InternalInterfaceXyzPlot();
    xyPlotIntFrame.setPlotModel(newPlotModel);

    // ArrayList<SequenceVisualizable> sequencesVisualizable = ((XyzPlotViewState)xyPlotIntFrame.getView().getViewState()).getSequencesView();
    // for (int i = 0; i < sequences.size(); i++) {
    // SequenceVisualizable vs = sequencesVisualizable.get(i);
    // vs.setLineColor(new Color(200,200,200));
    // vs.setMarkColor(new Color(200,200,200));
    // }

    xyPlotIntFrame.validate();
    xyPlotIntFrame.show();
    // xyPlotIntFrame.setTitle("Values for: " + inputFile.getName());
    this.intFrame.getOwner().addInternalFrame(xyPlotIntFrame);
  }

  private ArrayList<Axis> getAxis(PlotModel plotModel) {
    ArrayList<ISequence> sequences = plotModel.getSequencesList();

    double xMin = (sequences.get(0)).getPointsList().get(0).getX();
    double yMin = (sequences.get(0)).getPointsList().get(0).getY();
    double xMax = (sequences.get(0)).getPointsList().get(0).getX();
    double yMax = (sequences.get(0)).getPointsList().get(0).getY();

    for (int i = 0; i < sequences.size(); i++) {

      Rectangle2D.Double minMax = findMinMax((ArrayList<IPoint3d>) (sequences.get(i)).getPointsList());
      if (minMax.x <= xMin) {
        xMin = minMax.x;
      }
      if (minMax.y <= yMin) {
        yMin = minMax.y;
      }
      if (minMax.width >= xMax) {
        xMax = minMax.width;
      }
      if (minMax.height >= yMax) {
        yMax = minMax.height;
      }
    }

    // creating Axis
    IPoint3d originX = new IPoint3d(xMin, yMin);
    IPoint3d endX = new IPoint3d(xMax, yMin);

    Axis xx = new Axis(plotModel.getAxis(0).getLabel(), originX, endX);
    xx.setMainMark(Math.abs(xMax - xMin) / 10);
    xx.setSecondaryMark(Math.abs(xMax - xMin) / 20);

    IPoint3d originY = new IPoint3d(xMin, yMin);
    IPoint3d endY = new IPoint3d(xMin, yMax);

    Axis yy = new Axis(plotModel.getAxis(1).getLabel(), originY, endY);
    yy.setMainMark(Math.abs(yMax - yMin) / 10);
    yy.setSecondaryMark(Math.abs(xMax - xMin) / 20);

    ArrayList<Axis> axis = new ArrayList<Axis>();
    axis.add(xx);
    axis.add(yy);

    return axis;
  }

  /**
   * The method find the max and minimum to x and y coordinates of the draw's points.
   * @param pointsList The list of points.
   * @return limits the draw's limits
   */
  public Rectangle2D.Double findMinMax(ArrayList<IPoint3d> pointsList) {
    double xMin = pointsList.get(0).getX();
    double yMin = pointsList.get(0).getY();
    double xMax = pointsList.get(0).getX();
    double yMax = pointsList.get(0).getY();

    for (int i = 0; i < pointsList.size(); i++) {
      if ((pointsList.get(i)).getX() <= xMin) {
        xMin = (pointsList.get(i)).getX();
      }
      if ((pointsList.get(i)).getY() <= yMin) {
        yMin = (pointsList.get(i)).getY();
      }
      if ((pointsList.get(i)).getX() >= xMax) {
        xMax = (pointsList.get(i)).getX();
      }
      if ((pointsList.get(i)).getY() >= yMax) {
        yMax = (pointsList.get(i)).getY();
      }
    }

    if (yMax == yMin) {
      yMin -= yMin / 10;
      yMax += yMax / 10;
    }
    if (xMax == xMin) {
      xMin -= xMin / 10;
      xMax += xMax / 10;
    }

    Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
    return limits;

  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

}
