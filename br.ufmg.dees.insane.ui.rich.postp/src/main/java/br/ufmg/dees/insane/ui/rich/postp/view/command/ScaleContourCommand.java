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
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

/**
 * This class is a implementation of the interface Command.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 */
public class ScaleContourCommand implements Command {

  // private final GeneralInternalInterfacePostpJOGL parent;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public ScaleContourCommand(GeneralInternalInterfacePostp parent) {
    // this.parent = parent;
  }

  /** {@inheritDoc} */
  public void execute() {
    // if (((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).getElementsPlotContoursViewState().isContourOnOff()
    // || ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).getNodalsPlotContoursViewState().isContourOnOff())
    // {
    // if (((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).getScaleColorsViewState().isScaleContoursOnOff())
    // {
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).getScaleColorsViewState().setScaleContoursOnOff(false);
    // ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
    // } else {
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).getScaleColorsViewState().setScaleContoursOnOff(true);
    // ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
    // }
    // } else {
    // String message = "You must show the contours results first!";
    // JOptionPane.showMessageDialog(parent, message, "Warning",
    // JOptionPane.INFORMATION_MESSAGE);
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).getScaleColorsViewState().setScaleContoursOnOff(false);
    // // parent.setScaleContoursCheckBoxes();
    // }
    // parent.getView().getDrawingArea().repaint();
  }

  /** {@inheritDoc} */
  public void undo() {

  }

  /** {@inheritDoc} */
  public void redo() {

  }

}
