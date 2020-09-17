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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.LineBasedMeshDialog;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

import javax.swing.JOptionPane;

/**
 * The command thar refines the mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna
 * @since March, 2016.
 */
public class PointBasedMeshCommand implements Command {

  private InternalInterfacePlaneMesh intFrame;
  private Controller controller;
  private DrawingArea da;

  /**
   * Constructor.
   * 
   * @param parent parent InternalInterface
   */
  public PointBasedMeshCommand(InternalInterfacePlaneMesh parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    da = ((IView) intFrame.getView()).getDrawingArea();
    controller.deSelectAll();
  }

  /**
   * The execute method.
   */
  public void execute() {

    if (controller.getSelectedVerticesList().size() == 1) {
      ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
      for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
        list.add(controller.getSelectedVerticesList().get(i).getCoords());
      }
      LineBasedMeshDialog dlg = new LineBasedMeshDialog(intFrame, false, list);
      dlg.setVisible(true);
      da.recompose();
      da.display();
    } else {
      JOptionPane.showMessageDialog(intFrame, "Please select one vertex.", "", 0);
    }
  }

  // /**
  // * Clears the initial variables.
  // */
  // private void clearAll() {
  // intFrame = null;
  // controller = null;
  // da = null;
  //
  // }

  /**
   * The undo method.
   */
  public void undo() {

  }

  /**
   * The redo method.
   */
  public void redo() {

  }

}
