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

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;

/**
 * Command that makes the Cross Sections' Names visible (or not).
 * 
 * @author Carlos Henrique Belem Vilela
 * @since 04 may 2010
 * 
 */
public class ShowCrossSectionsCommand implements Command {

  private InternalInterface parent;

  /**
   * The constructor.
   * 
   * @param parent the InternalInterface
   */
  public ShowCrossSectionsCommand(InternalInterface parent) {
    this.parent = parent;
  }

  /**
   * Sets the {@link EdgeVisualizable} true, and the other ones false.
   */
  public void execute() {
    if ((((IView) parent.getView()).getViewState()).getEdgeVisualizable().isCrossSectionOn()) {
      (((IView) parent.getView()).getViewState()).getEdgeVisualizable().setCrossSectionOn(false);
    } else {
      (((IView) parent.getView()).getViewState()).getEdgeVisualizable().setCrossSectionOn(true);
    }
    ((IView) parent.getView()).getDrawingArea().recompose();
  }

  /** {@inheritDoc} */
  public void redo() {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void undo() {
    // TODO Auto-generated method stub
  }

}
