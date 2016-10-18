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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ResourceBundle;

/**
 * A command to add vertices using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 dez 2008
 */
public class DrawVertexMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public DrawVertexMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar()
        .addText(bundle.getString("cmdDVMsg") + bundle.getString("cmdOR"));
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
  }

  /**
   * The execute method.
   */
  public void execute() {
    IPoint3d vertex = da.getWorldPoint();
    // if Z is locked, get its value;
    if (((IView) controller.getView()).getViewState().isZLocked()) {
      vertex.setZ(((IView) controller.getView()).getViewState().getZ());
    }

    if (dataStructure.getVerticesList().size() == 0) {
      InitHeds opMVFS = new InitHeds(dataStructure);
      opMVFS.addVertex(vertex);
      dataStructure.getVertex(vertex).setCtrlVertex(false);
      dataStructure.getVertex(vertex).setNotMovable(false);

      controller.setModel(dataStructure);
      da.recompose();
      da.display();
    } else {
      if (dataStructure.getFacesList().size() != 0) {
        if ((dataStructure.getFacesList().getFirst().getId()) == null) {
          dataStructure.getFacesList().removeFirst();
        }
      }

      ConstructVertex opMV = new ConstructVertex(dataStructure);
      opMV.addVertex(vertex);
      dataStructure.getVertex(vertex).setCtrlVertex(false);
      dataStructure.getVertex(vertex).setNotMovable(false);

      controller.setModel(dataStructure);
      da.recompose();
      da.display();
    }
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
