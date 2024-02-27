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

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.util.io.InputOutputFiles;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.io.XyzPlotFile;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;

import java.io.File;
import java.io.FileReader;

import javax.swing.JFileChooser;

/**
 * Command.
 * 
 * @author Samuel Silva Penna
 */
public class AddSequencesCommand implements Command {

  private InsaneInternalInterface parent;
  private JFileChooser fileChooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "iplot" },
      "TXT Files");

  /**
   * Constructor.
   * @param parent parent interface.
   */
  public AddSequencesCommand(InsaneInternalInterface parent) {
    this.parent = parent;
    fileChooser.setFileFilter(filter);
  }
  
  @Override
  public void execute() {
    fileChooser.setFileFilter(filter);
    fileChooser.setMultiSelectionEnabled(true);

    int returnVal = fileChooser.showOpenDialog(parent);
    if (returnVal == JFileChooser.APPROVE_OPTION) {
      File inputFile = fileChooser.getSelectedFile();

      File[] files = fileChooser.getSelectedFiles();

      for (int i = 0; i < files.length; i++) {
        inputFile = files[i];

        FileReader reader = InputOutputFiles.getReader(inputFile.getPath());
        PlotModel currentModel = ((InternalInterfaceXyzPlot) parent).getPlotModel();
        PlotModel model = null;
        try {
          model = XyzPlotFile.fillModelFromFile(reader);
        } catch (Exception exc) {
          exc.printStackTrace();
        }

        if (model.getAxis(0).getP1().getX() > currentModel.getAxis(0).getP1().getX()) {
          model.getAxis(0).getP1().setX(currentModel.getAxis(0).getP1().getX());
        }
        if (model.getAxis(0).getP2().getX() < currentModel.getAxis(0).getP2().getX()) {
          model.getAxis(0).getP2().setX(currentModel.getAxis(0).getP2().getX());
        }

        if (model.getAxis(1).getP1().getY() > currentModel.getAxis(1).getP1().getY()) {
          model.getAxis(1).getP1().setY(currentModel.getAxis(1).getP1().getY());
        }
        if (model.getAxis(1).getP2().getY() < currentModel.getAxis(1).getP2().getY()) {
          model.getAxis(1).getP2().setY(currentModel.getAxis(1).getP2().getY());
        }

        for (int j = 0; j < model.getSequencesList().size(); j++) {
          ((InternalInterfaceXyzPlot) parent).getPlotModel().getSequencesList().add(model.getSequencesList().get(j));
        }
      }
    }
    ((InternalInterfaceXyzPlot) parent).getView().getController().fit();
    ((InternalInterfaceXyzPlot) parent).getView().getViewState().setLimitsHasChanged(true);
    ((InternalInterfaceXyzPlot) parent).getView().getDrawingArea().display();
  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

}
