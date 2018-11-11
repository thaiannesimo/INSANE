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

package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.dialogs.XmlDialog;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.persistence.HedsPersistence;

import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo.
 * 
 * @author Procopio, Carlos & Amorim, Maria & Sales, Gabriel & Dolabela, Mateus
 *         & Bernis, Anna.
 * @since 2015
 */

public class SaveAsXmlCommand implements Command, Runnable {

  private InsaneInternalInterface parent;

  private JFileChooser chooser = new JFileChooser();

  private String fileName;
  private String parentPath;
  private HedsPersistence p;
  private String extension;
  private File newdirPath;
  private int returnVal;
  private final ExtensionFileFilter filterDeg = new ExtensionFileFilter(new String[] { "ideg" }, "Degeneration Files");
  private final ExtensionFileFilter filterGeo = new ExtensionFileFilter(new String[] { "igeo" }, "Geometry Files");
  private final ExtensionFileFilter filterMesh = new ExtensionFileFilter(new String[] { "imesh" }, "Mesh Files");

  /**
   * the {@link Constructor#}.
   * 
   * @param parent the internal interface
   * @param extension the interface corresponding extension
   */
  public SaveAsXmlCommand(InsaneInternalInterface parent, String extension) {
    this.parent = parent;
    this.extension = extension;
  }

  /**
   * the {@link Constructor#}.
   * 
   * @param parent the internal interface
   * @param extension the interface corresponding extension
   * @param p the HEDSPersistence for this file
   */
  public SaveAsXmlCommand(InsaneInternalInterface parent, String extension, HedsPersistence p) {
    this.parent = parent;
    this.extension = extension;
    this.p = p;
  }

  /**
   * Save the present dataStructure on a XML file.
   */
  public void execute() {

    boolean aux = false;

    while (!aux) {

      // Set the file filter for the current interface and the choosable
      // options.
      if (extension == "ideg") {
        chooser.setFileFilter(filterDeg);
      } else if (extension == "igeo") {
        chooser.setFileFilter(filterGeo);
      } else if (extension == "imesh") {
        chooser.setFileFilter(filterMesh);
      }

      chooser.setSelectedFile(new File(parent.getModelName()));

      this.returnVal = chooser.showSaveDialog(parent);

      if (returnVal == JFileChooser.APPROVE_OPTION) {
        parentPath = chooser.getSelectedFile().getParent();
        fileName = chooser.getSelectedFile().getName();

        this.parent.getModel().setValue("pathXml", parentPath + File.separator + fileName);

        boolean extensionBoolean = fileName.endsWith(extension);

        if (extensionBoolean) {
          int i = fileName.lastIndexOf('.');

          if (i > 0 && i < fileName.length() - 1) {
            fileName = fileName.substring(0, i);
          }
        }

        newdirPath = new File(parentPath + File.separator + fileName);
        this.p = new HedsPersistence(parent.getView().getController().getModel(),
            parentPath + File.separator + fileName);
        this.p.setName(fileName);
        p.setExtension("." + extension);

        Path path = FileSystems.getDefault().getPath(parentPath + File.separator + fileName + "." + extension);
        boolean ifFileExists = Files.exists(path, LinkOption.NOFOLLOW_LINKS);

        if (!ifFileExists) {
          saveFile();
          aux = true;
        } else {
          Object[] options = { "Yes", "No" };
          int answer = JOptionPane.showOptionDialog(null, "The file already exists, do you wish to overwrite it?",
              "Warning Message - File already exists", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, null,
              options, null);

          if (answer == 0) {
            saveFile();
            aux = true;
          } else {
            aux = false;
          }
        }
      } else {
        aux = true;
      }
    }

  }

  /**
   * save file.
   */
  public void saveFile() {

    ProcessingXmlConstructor pxmlc = new ProcessingXmlConstructor(parent);
    Thread threadProcessing = new Thread(pxmlc);
    pxmlc.setP(p);
    pxmlc.setNewdirPath(newdirPath);
    pxmlc.setIsSave(true);
    XmlDialog dlg = new XmlDialog(parent, threadProcessing, false);
    pxmlc.setDlg(dlg);
    threadProcessing.start();
  }

  /**
   * @return returnVal The value corresponding to the button chose by the user
   *         on the FileChooser.
   */
  public int getReturnVal() {
    return returnVal;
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

  /**
   * The run method.
   */
  public void run() {
    execute();
  }
}