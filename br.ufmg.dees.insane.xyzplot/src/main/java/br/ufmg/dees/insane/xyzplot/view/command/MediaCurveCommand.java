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
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;
import br.ufmg.dees.insane.xyzplot.view.SequenceVisualizable;
import br.ufmg.dees.insane.xyzplot.view.XyzPlotViewState;

import java.awt.Color;
import java.lang.reflect.Array;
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
    ArrayList<ISequence> sequences = plotModel.getSequencesList();
   
    PlotModel newPlotModel = new PlotModel();
    newPlotModel.add(sequences.get(0));

    InternalInterfaceXyzPlot xyPlotIntFrame = new InternalInterfaceXyzPlot();
    xyPlotIntFrame.setPlotModel(newPlotModel);
    
//    ArrayList<SequenceVisualizable> sequencesVisualizable = ((XyzPlotViewState)xyPlotIntFrame.getView().getViewState()).getSequencesView();
//    for (int i = 0; i < sequences.size(); i++) {
//      SequenceVisualizable vs = sequencesVisualizable.get(i);
//      vs.setLineColor(new Color(200,200,200));
//      vs.setMarkColor(new Color(200,200,200));
//    }
    
    
    xyPlotIntFrame.validate();
    xyPlotIntFrame.show();
   // xyPlotIntFrame.setTitle("Values for: " + inputFile.getName());
    this.intFrame.getOwner().addInternalFrame(xyPlotIntFrame);
  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

}
