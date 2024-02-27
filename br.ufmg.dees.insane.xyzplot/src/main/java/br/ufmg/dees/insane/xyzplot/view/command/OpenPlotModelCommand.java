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
 * OpenPlotModelCommand.
 * @author Samuel Silva Penna.
 */
public class OpenPlotModelCommand implements Command {

  private InsaneInternalInterface parent;
  private JFileChooser fileChooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "iplot" }, "TXT Files");

  /**
   * Constructor.
   * @param parent parent interface.
   */
  public OpenPlotModelCommand(InsaneInternalInterface parent) {
    this.parent = parent;
    fileChooser.setFileFilter(filter);
  }

  @Override
  public void execute() {
    Thread exec = new Thread() {
      @Override
      public void run() {
        fileChooser.setFileFilter(filter);
        fileChooser.setMultiSelectionEnabled(true);
        int returnVal = fileChooser.showOpenDialog(parent);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
          File[] files = fileChooser.getSelectedFiles();
          
          //Criando o modelo com o primeiro arquivo
          PlotModel initialModel = null;
          File inputFile = files[0];
          FileReader reader = InputOutputFiles.getReader(inputFile.getPath());
          
          try {
            initialModel = XyzPlotFile.fillModelFromFile(reader);
          } catch (Exception exc) {
            exc.printStackTrace();
          }
          
          //Adicionando as sequencias dos outros arquivos no modelo criado
          for (int i = 1; i < files.length; i++) {
            inputFile = files[i];
            reader = InputOutputFiles.getReader(inputFile.getPath());
            
            PlotModel model = null;
            try {
              model = XyzPlotFile.fillModelFromFile(reader);
            } catch (Exception exc) {
              exc.printStackTrace();
            }
            
            if (model.getAxis(0).getP1().getX() > initialModel.getAxis(0).getP1().getX()) {
              model.getAxis(0).getP1().setX(initialModel.getAxis(0).getP1().getX());
            }
            if (model.getAxis(0).getP2().getX() < initialModel.getAxis(0).getP2().getX()) {
              model.getAxis(0).getP2().setX(initialModel.getAxis(0).getP2().getX());
            }

            if (model.getAxis(1).getP1().getY() > initialModel.getAxis(1).getP1().getY()) {
              model.getAxis(1).getP1().setY(initialModel.getAxis(1).getP1().getY());
            }
            if (model.getAxis(1).getP2().getY() < initialModel.getAxis(1).getP2().getY()) {
              model.getAxis(1).getP2().setY(initialModel.getAxis(1).getP2().getY());
            }

            for (int j = 0; j < model.getSequencesList().size(); j++) {
              initialModel.getSequencesList().add(model.getSequencesList().get(j));
            }
            
          }
          
          InternalInterfaceXyzPlot xyPlotIntFrame = new InternalInterfaceXyzPlot();
          xyPlotIntFrame.setPlotModel(initialModel);
          xyPlotIntFrame.validate();
          xyPlotIntFrame.show();
          xyPlotIntFrame.setTitle("Values for: " + inputFile.getName());
          parent.getOwner().addInternalFrame(xyPlotIntFrame);
        }
      }
    };
    exec.start();
  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

}
