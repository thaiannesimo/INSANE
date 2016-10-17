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
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInY;

/**
 * This class is used to apply a geometric transformation over the elements.
 * 
 * @author Vilela, Carlos Henrique Belem & Fonseca, Flavio & Pitangueira, Roque
 *         & Penna, Samuel.
 * @since 2 June 2009
 */
public class SetPerspectiveSECommand implements Command {

  private InternalInterface parent;

  /**
   * Sets two rotations (angle x: -45, angle y: 35).
   * 
   * @param parent The parent InternalInterface
   */
  public SetPerspectiveSECommand(InternalInterface parent) {
    this.parent = parent;
  }

  /**
   * The Constructor method for this class.
   */
  public SetPerspectiveSECommand() {

  }

  /**
   * The execute method.
   */
  public void execute() {
    ((IView) parent.getView()).getViewState().getGeoTransform().clearTransformation();
    ((IView) parent.getView()).getViewState().getGeoTransform().addTransformation(new Axonometric(0, 0));

    RotationInX rotation1 = new RotationInX(-45);
    RotationInY rotation2 = new RotationInY(35);
    ((IView) parent.getView()).getViewState().getGeoTransform().addTransformation(rotation1);
    ((IView) parent.getView()).getViewState().getGeoTransform().addTransformation(rotation2);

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
   * The method return the getParent.
   * 
   * @return the parent
   */
  public InternalInterface getParent() {
    return parent;
  }

  /**
   * The method sets the InternalInterface.
   * 
   * @param parent the parent to set
   */
  public void setParent(InternalInterface parent) {
    this.parent = parent;
  }

}
