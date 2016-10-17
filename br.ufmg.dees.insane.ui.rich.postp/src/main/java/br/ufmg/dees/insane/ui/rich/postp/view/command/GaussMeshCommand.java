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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * Show the gauss mesh.
 * 
 * @author Samuel Penna
 * @since December 2008
 */
public class GaussMeshCommand implements Command {

  private GeneralInternalInterfacePostp parent;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public GaussMeshCommand(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /** {@inheritDoc} */
  public void execute() {
    if (((PostpViewState) ((IView) this.parent.getView()).getViewState()).getDegenerationVisualizable().isMeshOn()) {
      ((PostpViewState) ((IView) this.parent.getView()).getViewState()).getDegenerationVisualizable().setMeshOn(false);
      ((IView) this.parent.getView()).getDrawingArea().display();
    } else {
      ((PostpViewState) ((IView) this.parent.getView()).getViewState()).getDegenerationVisualizable().setMeshOn(true);
      ((IView) this.parent.getView()).getDrawingArea().display();
    }
    // ((PostpJOGLController) ((IViewJOGL)
    // parent.getView()).getControllerJOGL()).getContoursElementResultsComposer().triangulate();
    parent.getView().getDrawingArea().display();
  }

  /** {@inheritDoc} */
  public void undo() {

  }

  /** {@inheritDoc} */
  public void redo() {
  }

  /**
   * The method return the getParent.
   * 
   * @return the parent
   */
  public GeneralInternalInterfacePostp getParent() {
    return parent;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param parent the parent to set
   */
  public void setParent(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

}
