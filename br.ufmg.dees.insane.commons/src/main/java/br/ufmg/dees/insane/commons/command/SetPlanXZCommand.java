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

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.Matrix4f;
import br.ufmg.dees.insane.geometry.geometrictransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInX;

import javax.swing.JInternalFrame;

/**
 * This is a class to set the view plan to the XZ plan (adapted for OpenGL).
 * 
 * @author Carlos Belem, Samuel Penna, Roque Pitangueira
 * @since 2 June 2009
 */
public class SetPlanXZCommand implements Command {

  private InternalInterface parent;

  /**
   * The constructor.
   * 
   * @param parent The JFrame parent.
   */
  public SetPlanXZCommand(JInternalFrame parent) {
    this.parent = (InternalInterface) parent;
  }

  /**
   * The default constructor.
   */
  public SetPlanXZCommand() {
  }

  /**
   * The execute method.
   */
  public void execute() {
    ((IView) parent.getView()).getViewState().getGeoTransform().clearTransformation();
    ((IView) parent.getView()).getViewState().getGeoTransform().addTransformation(new Axonometric(0, 0));

    RotationInX rotation1 = new RotationInX(-90);
    ((IView) parent.getView()).getViewState().getGeoTransform().addTransformation(rotation1);

    Matrix4f thisRot = new Matrix4f(((IView) parent.getView()).getViewState().getGeoTransform().getMatrix());
    ((IView) parent.getView()).getDrawingArea().setThisRot(thisRot);
    ((IView) parent.getView()).getDrawingArea().display();
  }

  /**
   * Impossible to undo - Not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - Not implemented.
   */
  public void redo() {
  }

  /**
   * Gets the parent InternalInterface of the command.
   * 
   * @return return the parent InternalInterface of the command
   */
  public InternalInterface getParent() {
    return parent;
  }

  /**
   * Sets the parent InternalInterface of the command.
   * 
   * @param parent The parent InternalInterface to be set
   */
  public void setParent(InternalInterface parent) {
    this.parent = parent;
  }

}
