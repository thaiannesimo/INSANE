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

/**
 * ZoomInCommand.
 * @author Samuel Silva Penna, Debora Cordeiro
 * @since 12/04/2009.
 */
public class ZoomInCommand implements Command {

  private InternalInterface intFrame;

  /**
   * The constructor.
   * 
   * @param parent the InternalInterfaceCrossSection
   */
  public ZoomInCommand(InternalInterface parent) {
    this.intFrame = parent;
  }

  @Override
  public void execute() {
    double[] limits = ((IView) intFrame.getView()).getViewState().getLimits();
    double w = limits[3];
    double h = limits[4];
    double d = limits[5];

    double[] newLimits = limits;
    newLimits[3] = w - (w * 0.5);
    newLimits[4] = h - (h * 0.5);
    newLimits[5] = d - (d * 0.5);

    ((IView) intFrame.getView()).getViewState().setLimits(newLimits);
    ((IView) intFrame.getView()).getViewState().setLimitsHasChanged(true);
    ((IView) intFrame.getView()).getDrawingArea().setLimits(newLimits[0], newLimits[1], newLimits[2], newLimits[3],
        newLimits[4], newLimits[5]);
    ((IView) intFrame.getView()).getDrawingArea().display();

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
