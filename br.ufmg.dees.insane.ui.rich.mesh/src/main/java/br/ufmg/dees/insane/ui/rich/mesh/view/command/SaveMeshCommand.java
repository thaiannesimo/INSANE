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

package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.persistence.heds.HedsPersistence;

import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class is a implementation of the interface Command.
 * 
 * @author Samuel Penna, Roque Pitangueira, Carlos Belem
 * @see br.ufmg.dees.insane.commons.command.Command
 */
public class SaveMeshCommand implements Command {

  private InsaneInternalInterface parent;

  private JFileChooser chooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "imesh" }, "XML Files");
  private String fileName;
  private String parentPath;

  /**
   * Constructor.
   * @param parent the internal interface
   */
  public SaveMeshCommand(InsaneInternalInterface parent) {
    this.parent = parent;
  }

  /**
   * Save the present dataStructure on a XML file.
   */
  public void execute() {
    boolean aux = false;
    while (!aux) {
      chooser.setFileFilter(filter);
      int returnVal = chooser.showSaveDialog(parent);

      if (returnVal == JFileChooser.APPROVE_OPTION) {
        parentPath = chooser.getSelectedFile().getParent();
        fileName = chooser.getSelectedFile().getName();

        boolean extentionDeg = fileName.endsWith("-DEG.xml");
        boolean extension = fileName.endsWith(".imesh");

        if (extentionDeg) {
          int i = fileName.lastIndexOf('-');

          if (i > 0 && i < fileName.length() - 1) {
            fileName = fileName.substring(0, i);
          }
        } else {

          if (extension) {
            int i = fileName.lastIndexOf('.');

            if (i > 0 && i < fileName.length() - 1) {
              fileName = fileName.substring(0, i);
            }
          }
        }

        Path path = FileSystems.getDefault().getPath(parentPath + File.separator + fileName);
        HedsPersistence p = new HedsPersistence(parent.getView().getController().getModel(),
            parentPath + File.separator + fileName);
        p.setName(fileName);
        p.setExtension(".imesh");

        boolean ifFileExistsDeg = Files.exists(path, LinkOption.NOFOLLOW_LINKS);

        if (!ifFileExistsDeg) {
          Path auxPath = FileSystems.getDefault().getPath(parentPath + File.separator + fileName + ".imesh");
          boolean ifFileExists = Files.exists(auxPath, LinkOption.NOFOLLOW_LINKS);

          if (!ifFileExists) {
            p.fillFile();
            aux = true;
          } else {
            Object[] options = { "Yes", "No" };
            int answer = JOptionPane.showOptionDialog(null, "The file already exists, do you wish to overwrite it?",
                "Warning Message - File already exists", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                options, null);

            if (answer == 0) {
              p.fillFile();
              aux = true;
            } else {
              answer = -1;
              aux = false;
            }
          }
        } else {
          Object[] options = { "Yes", "No" };
          int answer = JOptionPane.showOptionDialog(null, "The file already exists, do you wish to overwrite it?",
              "Warning Message - File already exists", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, null,
              options, null);

          if (answer == 0) {
            p.fillFile();
            aux = true;
          } else {
            answer = -1;
            aux = false;
          }
        }
      } else {
        aux = true;
      }
    }
  }

  /**
   * Returns parent.
   * @return parent
   */
  public InsaneInternalInterface getParent() {
    return parent;
  }

  /**
   * Returns chooser.
   * @return chooser
   */
  public JFileChooser getChooser() {
    return chooser;
  }

  /**
   * Returns fileName.
   * @return fileName
   */
  public String getFileName() {
    return fileName;
  }

  /**
   * Returns parentPath.
   * @return parentPath
   */
  public String getParentPath() {
    return parentPath;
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