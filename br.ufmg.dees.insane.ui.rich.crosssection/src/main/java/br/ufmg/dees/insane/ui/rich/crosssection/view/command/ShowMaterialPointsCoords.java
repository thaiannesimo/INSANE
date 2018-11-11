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

package br.ufmg.dees.insane.ui.rich.crosssection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionViewState;

/**
 * ShowMaterialPointsCoords command.
 * @author Débora Cordeiro
 * 
 */
public class ShowMaterialPointsCoords implements Command {

  private InternalInterfaceDiscreteCrossSection parent;
  private double show = 0.0;

  /**
   * The constructor.
   * 
   * @param parent the InternalInterfaceCrossSection
   */
  public ShowMaterialPointsCoords(InternalInterfaceDiscreteCrossSection parent) {
    this.parent = parent;

  }

  /**
   * Calls the Set Limits dialog.
   */
  public void execute() {
    show++;
    // if show is odd...
    if (show % 2 != 0) {
      ((DiscreteCrossSectionViewState) ((IView) parent.getView()).getViewState()).getMaterialPointVisualizable()
          .setIsOn(true);
      ((DiscreteCrossSectionViewState) ((IView) parent.getView()).getViewState()).getMaterialPointVisualizable()
          .setCoordsOn(true);

      // if show is even...
    } else {
      ((DiscreteCrossSectionViewState) ((IView) parent.getView()).getViewState()).getMaterialPointVisualizable()
          .setIsOn(true);
      ((DiscreteCrossSectionViewState) ((IView) parent.getView()).getViewState()).getMaterialPointVisualizable()
          .setCoordsOn(false);
    }

    ((IView) parent.getView()).getDrawingArea().recompose();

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
