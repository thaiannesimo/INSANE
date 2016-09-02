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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpFile;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class is a implementation of the interface Command. Its unabled to undo
 * or redo. Its "execute" method verify the existence of a model, and if that is
 * one, it calls a file chooser to set the models name and the save routine is
 * called.
 * 
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since 05/07/2006
 * @see postp_view.command.Command
 */
public class SaveFileAsCommand implements Command {

  private InternalInterface parent;
  private final JFileChooser fileChooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter("ipp", "INSANE-POSTP Files");
  private boolean validFile;

  /**
   * Creates new SaveAsFileCommand and sets the FileFilter to FileChooser.
   * 
   * @param parent
   *          The JFrame parent.
   */
  public SaveFileAsCommand(InternalInterface parent) {
    this.parent = parent;
    fileChooser.setFileFilter(filter);
  }

  /**
   * Saves the current model accordding to ModelState name. Prompts a dialog to
   * choose another model name.
   * 
   * @see gui.command.Command#execute()
   */
  public void execute() {
    this.parent = ((InternalInterface) (((InsaneInterface) parent.getOwner()).getDesktop()).getSelectedFrame());
    if (this.parent instanceof GeneralInternalInterfacePostp) {
      if (((GeneralInternalInterfacePostp) this.parent).getPostpModel() != null) {
        validFile = false;
        while (!validFile) {
          // fileChooser.setCurrentDirectory(new File(((InternalInterfacePostp)
          // this.parent).getView().getViewState().getPath()));
          fileChooser.setDialogTitle("Save as");
          int retVal = fileChooser.showSaveDialog(parent);
          if (retVal == JFileChooser.APPROVE_OPTION) {
            // Getting the file name
            String s = fileChooser.getSelectedFile().getName();
            // Getting the file extension
            String ext = new String();
            int i = s.lastIndexOf('.');
            if (i > 0 && i < s.length() - 1) {
              ext = s.substring(i + 1).toLowerCase();
            }
            // Comparing the extension
            if (!ext.equals("ipp")) {
              s = s + ".ipp";
              File file = fileChooser.getSelectedFile();
              // Changing the file in case of no good extensions
              fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
            }
            // Checks if the file exists
            if (fileChooser.getSelectedFile().exists()) {
              if (((GeneralInternalInterfacePostp) this.parent).getPath()
                  .equals(fileChooser.getSelectedFile().getPath())) {
                validFile = true;
              } else {
                int value = 10;
                value = JOptionPane.showConfirmDialog(parent,
                    "File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?",
                    "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (value == JOptionPane.YES_OPTION) {
                  validFile = true;
                }
              }
            } else {
              validFile = true;
            }
          } else {
            return;
          }
        }
        String modelName = fileChooser.getSelectedFile().getName();
        String path = fileChooser.getSelectedFile().getPath();
        ((GeneralInternalInterfacePostp) this.parent).setModelName(modelName);
        ((GeneralInternalInterfacePostp) this.parent).setPath(path);
        save();
      }
    } else if (this.parent instanceof InternalInterfaceXyzPlot) {
      if (((InternalInterfaceXyzPlot) this.parent).getModel() != null) {
        validFile = false;
        while (!validFile) {
          fileChooser.setCurrentDirectory(new File(((InternalInterfaceXyzPlot) this.parent).getPath()));
          fileChooser.setDialogTitle("Save as");
          int retVal = fileChooser.showSaveDialog(parent);
          if (retVal == JFileChooser.APPROVE_OPTION) {
            // Getting the file name
            String s = fileChooser.getSelectedFile().getName();
            // Getting the file extension
            String ext = new String();
            int i = s.lastIndexOf('.');
            if (i > 0 && i < s.length() - 1) {
              ext = s.substring(i + 1).toLowerCase();
            }
            // Comparing the extension
            if (!ext.equals("ipp")) {
              s = s + ".ipp";
              File file = fileChooser.getSelectedFile();
              // Changing the file in case of no good extensions
              fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
            }
            // Checks if the file exists
            if (fileChooser.getSelectedFile().exists()) {
              if (((InternalInterfaceXyzPlot) this.parent).getPath().equals(fileChooser.getSelectedFile().getPath())) {
                validFile = true;
              } else {
                int value = 10;
                value = JOptionPane.showConfirmDialog(parent,
                    "File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?",
                    "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (value == JOptionPane.YES_OPTION) {
                  validFile = true;
                }
              }
            } else {
              validFile = true;
            }
          } else {
            return;
          }
        }
        String modelName = fileChooser.getSelectedFile().getName();
        String path = fileChooser.getSelectedFile().getPath();
        ((InternalInterfaceXyzPlot) this.parent).setModelName(modelName);
        ((InternalInterfaceXyzPlot) this.parent).setPath(path);
        save();
      }
    }
  }

  /**
   * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
   */
  private void save() {
    if (this.parent instanceof GeneralInternalInterfacePostp) {
      try {
        FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
        ObjectOutputStream stream = new ObjectOutputStream(serialStream);

        PostpFile file = new PostpFile();
        file.setModel(((GeneralInternalInterfacePostp) this.parent).getPostpModel());
        file.setViewState(
            (PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.parent).getView()).getViewState());

        stream.writeObject(file);
        serialStream.flush();
        stream.close();
      } catch (Exception exc) {
        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(parent, exc.getMessage(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
      }
    } else if (this.parent instanceof InternalInterfaceXyzPlot) {
      try {
        FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
        ObjectOutputStream stream = new ObjectOutputStream(serialStream);

        // FileSave file = new FileSave();
        // file.setModel(((InternalInterfaceXYZPlotJOGL)
        // this.parent).getModel());
        // file.setState(state)(((XYZPlotViewStateJOGL)
        // ((InternalInterfaceXYZPlotJOGL)
        // this.parent).getView().getViewStateJOGL()));

        // stream.writeObject(file);
        // serialStream.flush();
        stream.close();
      } catch (Exception exc) {

        System.out.print(exc);

        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(parent, "Couldn't save file!", "ERROR Message", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
  }

}
