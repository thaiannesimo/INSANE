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

package br.ufmg.dees.insane.ui.rich.geo.view.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.persistence.HEDSPersistence;
import br.ufmg.dees.insane.ui.rich.geo.PlaneInternalInterfaceGeo;

import java.io.File;

import javax.swing.JFileChooser;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" opens a stored model calling a file chooser to
 * get the file.
 * 
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira, Carlos Belem
 * @since 23 July 2009; last modification 08/10/2015
 * @see gui.command.Command
 */
public class OpenGeoCommand implements Command {

  private InsaneInterface owner;
  private InsaneInternalInterface parent;
  private JFileChooser fileChooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "igeo" }, "XML Files");
  private HalfEdgeDataStructure heds;

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent
   *          The JFrame parent.
   */
  public OpenGeoCommand(InsaneInternalInterface parent) {
    this.parent = parent;
    this.owner = (InsaneInterface) this.parent.getOwner();
    fileChooser.setFileFilter(filter);
  }

  /**
   * Opens geo command.
   * 
   * @param owner
   *          insane interface
   */
  public OpenGeoCommand(InsaneInterface owner) {
    this.owner = owner;
    fileChooser.setFileFilter(filter);
  }

  /**
   * Calls the file chooser and opens a stored model.
   * 
   * @see gui.command.Command#execute()
   */
  public void execute() {
    fileChooser.setFileFilter(filter);
    if (parent != null && parent.isVisible()) {
      int returnVal = fileChooser.showOpenDialog(parent);
      if (returnVal == JFileChooser.APPROVE_OPTION) {
        File newdirPath = fileChooser.getSelectedFile();

        HEDSPersistence hedsP = new HEDSPersistence();
        heds = hedsP.fillInsaneFromFile(newdirPath);

        (((IView) parent.getView()).getController()).setModel(heds);
        (((IView) parent.getView()).getController()).fit();
        ((IView) parent.getView()).getDrawingArea().recompose();
        ((IView) parent.getView()).getDrawingArea().display();

      }
    } else {
      int returnVal = fileChooser.showOpenDialog(owner);
      if (returnVal == JFileChooser.APPROVE_OPTION) {
        File newdirPath = fileChooser.getSelectedFile();

        HEDSPersistence hedsP = new HEDSPersistence();
        heds = hedsP.fillInsaneFromFile(newdirPath);

        this.parent = new PlaneInternalInterfaceGeo();
        this.owner.addInternalFrame(parent);
        (((IView) parent.getView()).getController()).setModel(heds);
        (((IView) parent.getView()).getController()).fit();
        ((IView) parent.getView()).getDrawingArea().recompose();
        ((IView) parent.getView()).getDrawingArea().display();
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
