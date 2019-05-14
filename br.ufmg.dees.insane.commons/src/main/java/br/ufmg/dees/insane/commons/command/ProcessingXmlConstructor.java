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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.persistence.heds.HedsPersistence;

import java.io.File;

/**
 * A class to organize the random mesh generator.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since April, 2015.
 */
public class ProcessingXmlConstructor implements Runnable {

  private InsaneInternalInterface parent;
  private HalfEdgeDataStructure originalDataStructure = null;
  private HalfEdgeDataStructure heds = null;
  private XmlDialog dlg = null;
  private File newdirPath;
  private Boolean isLoad = false;
  private Boolean isSave = false;
  private HedsPersistence p;

  /**
   * The default constructor.
   * 
   * @param parent The interface.
   * @param originalDataStructure The originalDataStructure to be set.
   */
  public ProcessingXmlConstructor(InsaneInternalInterface parent, HalfEdgeDataStructure originalDataStructure) {
    super();
    this.parent = parent;
    this.originalDataStructure = originalDataStructure;
  }

  /**
   * The constructor.
   * 
   * @param parent The interface.
   */
  public ProcessingXmlConstructor(InsaneInternalInterface parent) {
    super();
    this.parent = parent;
  }

  /**
   * setDlg.
   * @param dlg The associated dialog to be set.
   */
  public void setDlg(XmlDialog dlg) {
    this.dlg = dlg;
  }

  /**
   * setNewdirPath.
   * @param newdirPath The file being processed.
   */
  public void setNewdirPath(File newdirPath) {
    this.newdirPath = newdirPath;
  }

  /**
   * setIsLoad.
   * @param isLoad If the method used is the LoadXmlCommand.
   */
  public void setIsLoad(Boolean isLoad) {
    this.isLoad = isLoad;
  }

  /**
   * setIsSave.
   * @param isSave If the method used is the SaveXmlCommand.
   */
  public void setIsSave(Boolean isSave) {
    this.isSave = isSave;
  }

  /**
   * setP.
   * @param p Sets the HEDSPersistence.
   */
  public void setP(HedsPersistence p) {
    this.p = p;
  }

  /**
   * Returns originalDataStructure.
   * @return originalDataStructure
   */
  public HalfEdgeDataStructure getOriginalDataStructure() {
    return originalDataStructure;
  }

  /**
   * Returns newDataStructure.
   * @return newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return heds;
  }

  /**
   * A method to call the mesh generator and the dialog.
   */
  @SuppressWarnings("deprecation")
  public void loadFileWithDialog() {

    Thread threadDlg = new Thread(dlg);

    try {
      dlg.setIsLoad(true);
      dlg.run();

    } catch (Exception e) {

      loadFile();

      (((IView) parent.getView()).getController()).setModel(heds);      // (((IView) parent.getView()).getController()).fit();
      ((IView) parent.getView()).getDrawingArea().recompose();
      ((IView) parent.getView()).getDrawingArea().display();

      try {
        dlg.dispose();
        threadDlg.stop();
      } catch (Exception e2) {
        //does nothing
      }

    }
  }

  /**
   * A method to load the file.
   */
  public void loadFile() {

    HedsPersistence hedsPersistence = new HedsPersistence();
    heds = hedsPersistence.fillInsaneFromFile(newdirPath);
  }

  /**
   * A method to call the mesh generator and the dialog.
   */
  @SuppressWarnings("deprecation")
  public void saveFileWithDialog() {

    Thread threadDlg = new Thread(dlg);

    try {
      dlg.setIsSave(true);
      dlg.run();

    } catch (Exception e) {

      saveFile();

      try {
        dlg.dispose();
        threadDlg.stop();
      } catch (Exception e2) {
        //does nothing
      }

    }
  }

  /**
   * A method to save the file.
   */
  public void saveFile() {
    try {
      p.setOriginalHeds((HalfEdgeDataStructure) parent.getModel().getValue("originalDataStructure"));
    } catch (Exception e) {
      // TODO: handle exception
    }
    p.fillFile();
    p.fillOriginalFile();
  }

  /**
   * The run method.
   */
  public void run() {
    if (isLoad) {
      if (dlg == null) {
        loadFile();
        this.parent.getModel().setValue("pathXml", newdirPath.getPath());
        this.parent.setModelName(newdirPath.getName());
      } else {
        loadFileWithDialog();
        this.parent.getModel().setValue("pathXml", newdirPath.getPath());
        this.parent.setModelName(newdirPath.getName());
      }
    }
    if (isSave) {
      if (dlg == null) {
        saveFile();
        this.parent.setModelName(newdirPath.getName());
      } else {
        saveFileWithDialog();
        this.parent.setModelName(newdirPath.getName());
      }
    }
  }

}