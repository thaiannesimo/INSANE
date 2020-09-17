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

import br.ufmg.dees.insane.commons.dialogs.XmlDialog;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.persistence.heds.HedsPersistence;

import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo.
 * 
 * @author Procopio, Carlos & Amorim, Maria & Sales, Gabriel & Dolabela, Mateus & Bernis, Anna.
 * @since 2015
 */

public class SaveXmlCommand implements Command, Runnable {

  private InsaneInternalInterface parent;

  private String extension;
  private HedsPersistence p;
  private int returnVal;

  /**
   * Constructor.
   * @param parent the internal interface
   * @param extension the interface corresponding extension
   */
  public SaveXmlCommand(InsaneInternalInterface parent, String extension) {
    this.parent = parent;
    this.extension = extension;
  }

  /**
   * Save the present dataStructure on a XML file.
   */
  public void execute() {

    boolean aux = false;

    while (!aux) {

      try {

        String stringPath = (String) this.parent.getModel().getValue("pathXml");

        boolean extensionboolean = stringPath.endsWith(extension);

        if (extensionboolean) {
          int i = stringPath.lastIndexOf('.');

          if (i > 0 && i < stringPath.length() - 1) {
            stringPath = stringPath.substring(0, i);
          }
        }

        Path path = FileSystems.getDefault().getPath(stringPath);
        this.p = new HedsPersistence(parent.getView().getController().getModel(), stringPath);
        this.p.setName(path.getFileName().toString());
        p.setExtension("." + extension);

        Path auxPath = FileSystems.getDefault().getPath(stringPath + "." + extension);
        boolean ifFileExists = Files.exists(auxPath, LinkOption.NOFOLLOW_LINKS);

        if (ifFileExists) {
          saveFile();
          aux = true;
        } else {
          SaveAsXmlCommand saxc = new SaveAsXmlCommand(parent, extension, p);
          saxc.execute();
          this.returnVal = saxc.getReturnVal();
          aux = true;
        }
      } catch (Exception e) {
        SaveAsXmlCommand saxc = new SaveAsXmlCommand(parent, extension, p);
        saxc.execute();
        this.returnVal = saxc.getReturnVal();
        aux = true;
      }
    }
  }

  /**
   * execute2 method.
   * @throws Exception e
   */
  public void execute2() throws Exception {

    boolean aux = false;

    while (!aux) {

      try {

        String stringPath = (String) this.parent.getModel().getValue("pathXml");

        boolean extensionboolean = stringPath.endsWith(extension);

        if (extensionboolean) {
          int i = stringPath.lastIndexOf('.');

          if (i > 0 && i < stringPath.length() - 1) {
            stringPath = stringPath.substring(0, i);
          }
        }

        Path path = FileSystems.getDefault().getPath(stringPath);
        this.p = new HedsPersistence(parent.getView().getController().getModel(), stringPath);
        this.p.setName(path.getFileName().toString());
        p.setExtension("." + extension);

        Path auxPath = FileSystems.getDefault().getPath(stringPath + "." + extension);
        boolean ifFileExists = Files.exists(auxPath, LinkOption.NOFOLLOW_LINKS);

        if (ifFileExists) {
          saveFile();
          aux = true;
        } else {
          SaveAsXmlCommand saxc = new SaveAsXmlCommand(parent, extension, p);
          saxc.execute();
          this.returnVal = saxc.getReturnVal();
          aux = true;
        }
      } catch (Exception e) {
        SaveAsXmlCommand saxc = new SaveAsXmlCommand(parent, extension, p);
        saxc.execute();
        this.returnVal = saxc.getReturnVal();
        aux = true;
      }
    }

    throw new Exception();
  }

  /**
   * Saves the file.
   */
  public void saveFile() {
    ProcessingXmlConstructor pxmlc = new ProcessingXmlConstructor(parent);
    pxmlc.setP(p);
    pxmlc.setIsSave(true);

    Thread threadProcessing = new Thread(pxmlc);

    XmlDialog dlg = new XmlDialog(parent, threadProcessing, false);
    pxmlc.setDlg(dlg);

    threadProcessing.start();
  }

  /**
   * Returns the value corresponding to the button chose by the user on the FileChooser on the SaveAsCommand.
   * @return The value corresponding to the button chose by the user on the FileChooser on the SaveAsCommand.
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

  }
}