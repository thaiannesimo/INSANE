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
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;
import br.ufmg.dees.insane.xyzplot.view.dialog.PlotModelCreator;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;

import javax.swing.JFileChooser;
import javax.swing.JInternalFrame;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * This class is an implementation of the interface Command.
 * 
 * @author Samuel Penna, Filipe Emanuel.
 * @since October 2012.
 */
public class OpenMaxValuesCommand implements Command {

  private InternalInterfaceXyzPlot intFrame;
  private static String mainFolderM = "D:\\INSANE\\ARQUIVOS\\";

  /**
   * The constructor of this class.
   * 
   * @param parent parent interface.
   */
  public OpenMaxValuesCommand(JInternalFrame parent) {
    this.intFrame = (InternalInterfaceXyzPlot) parent;
  }

  /**
   * . {@inheritDoc}
   */
  public void execute() {

    String filename = File.separator + mainFolderM;
    JFileChooser fileChooser = new JFileChooser(new File(filename));
    fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txtm"));

    int width = (int) Toolkit.getDefaultToolkit().getScreenSize().getWidth() * 7 / 10;
    int height = (int) Toolkit.getDefaultToolkit().getScreenSize().getHeight() * 7 / 10;
    fileChooser.setPreferredSize(new Dimension(width, height));

    fileChooser.showOpenDialog(fileChooser);

    if (fileChooser.getSelectedFile() != null) {
      File selFile = fileChooser.getSelectedFile();
      String name = selFile.getName().replaceFirst("[.][^.]+$", "");
      mainFolderM = selFile.getAbsolutePath();

      try {

        FileInputStream fstream = new FileInputStream(selFile);
        DataInputStream in = new DataInputStream(fstream);
        BufferedReader br = new BufferedReader(new InputStreamReader(in));
        StringBuffer contents = new StringBuffer();

        String text = "";
        while ((text = br.readLine()) != null) {
          contents.append(text).append(System.getProperty("line.separator"));
        }
        in.close();

        // Creating a XYPLot
        PlotModel model = PlotModelCreator.createPlotModelMaxValues(contents.toString());

        InternalInterfaceXyzPlot xyPlotIntFrame = new InternalInterfaceXyzPlot();
        xyPlotIntFrame.setPlotModel(model);
        xyPlotIntFrame.validate();
        xyPlotIntFrame.show();
        xyPlotIntFrame.setTitle("Values for: " + name);

        intFrame.getOwner().addInternalFrame(xyPlotIntFrame);

        ControlSequencesDialogCommand cmd = new ControlSequencesDialogCommand(xyPlotIntFrame);
        cmd.execute();

      } catch (Exception e1) {
        System.err.println("Error: " + e1.getMessage());
      }
    }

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
