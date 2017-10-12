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

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;

import java.util.ResourceBundle;

import javax.swing.JInternalFrame;

/**
 * LastZoom Command.
 * @author Samuel Penna, Debora Cordeiro
 */
public class LastZoomCommand implements Command {

  private InternalInterface parent;
  private int count = 0;

  /**
   * Creates new LastZoomCommand.
   * 
   * @param parent The parent JInternalFrame
   */
  public LastZoomCommand(JInternalFrame parent) {
    this.parent = (InternalInterface) parent;
  }

  /** Creates new LastZoomCommand. */
  public LastZoomCommand() {

  }

  @Override
  public void execute() {

    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons",
        parent.getOwner().getLocale());
    ((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomPrevious"));

    if (count < (((IView) parent.getView()).getViewState().getPreviousLimits().size() - 1)) {
      double[] limits = ((IView) parent.getView()).getViewState().getPreviousLimits()
          .get(((IView) parent.getView()).getViewState().getPreviousLimits().size() - 2 - count);

      ((IView) parent.getView()).getDrawingArea().setLimits(limits[3], limits[4], limits[5]);
      ((IView) parent.getView()).getViewState().setLimits(limits);

      ((IView) parent.getView()).getViewState().setLastZoom(true);
      ((IView) parent.getView()).getViewState().setLimitsHasChanged(true);
      ((IView) parent.getView()).getDrawingArea().recompose();
      ((IView) parent.getView()).getDrawingArea().display();
      count++;
    } else {
      count = 0;

      ((IView) parent.getView()).getViewState().getPreviousLimits().clear();
      ((IView) parent.getView()).getViewState().getPreviousLimits()
          .add(((IView) parent.getView()).getViewState().getLimits());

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
