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
import java.io.PrintStream;
import java.nio.file.FileSystems;
import java.nio.file.Path;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * @author Samuel Silva Penna.
 */
public class SavePlotModelCommand implements Command {

  private InsaneInternalInterface parent;

  private JFileChooser chooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "iplot" },
      "TXT Files");
  private String fileName;
  private String parentPath;
  private String extension = ".iplot";
  private boolean validFile;

  /**
   * The constructor of this class.
   * 
   * @param parent parent interface.
   */
  public SavePlotModelCommand(InsaneInternalInterface parent) {
    this.parent = parent;
  }

  /** 
   * {@inheritDoc}.
   */
  public void execute() {
    Thread exec = new Thread() {
      @Override
      public void run() {
        validFile = false;
        while (!validFile) {
          chooser.setFileFilter(filter);
          int returnVal = chooser.showSaveDialog(parent);

          if (returnVal == JFileChooser.APPROVE_OPTION) {
            parentPath = chooser.getSelectedFile().getParent();
            fileName = chooser.getSelectedFile().getName();

            boolean check = fileName.endsWith(extension);
            if (check) {
              int cont = fileName.lastIndexOf('.');
              if (cont > 0 && cont < fileName.length() - 1) {
                fileName = fileName.substring(0, cont);
              }
            }

            Path path = FileSystems.getDefault().getPath(parentPath + File.separator + fileName);
            PrintStream printer = InputOutputFiles.getPrinter(path.toString(), extension);
            PlotModel xyPlot = ((InternalInterfaceXyzPlot) parent).getPlotModel();

            if (chooser.getSelectedFile().exists()) {
              Object[] options = { "Yes", "No" };
              int answer = JOptionPane.showOptionDialog(null,
                  "The file already exists, do you wish to overwrite it?",
                  "Warning Message - File already exists", JOptionPane.YES_NO_OPTION,
                  JOptionPane.PLAIN_MESSAGE, null, options, null);
              if (answer == 0) {
                XyzPlotFile.fillFileFromModel(printer, xyPlot);
                validFile = true;
              } else {
                answer = -1;
                validFile = false;
              }

            } else {
              XyzPlotFile.fillFileFromModel(printer, xyPlot);
              validFile = true;
            }

          }
        }
      }
    };
    exec.start();
  }

  /** 
   * {@inheritDoc}.
   */
  public void undo() {
  }

  /** 
   * {@inheritDoc}.
   */
  public void redo() {
  }

}
