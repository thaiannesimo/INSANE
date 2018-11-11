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
 * ZoomExtents Command.
 * @author Samuel Silva Penna, Debora Cordeiro
 *
 */
public class ZoomExtentsCommand implements Command {

  private InternalInterface intFrame;

  /**
   * The constructor.
   * 
   * @param intFrame the intFrame the InternalInterfaceCrossSection
   */
  public ZoomExtentsCommand(InternalInterface intFrame) {
    this.intFrame = intFrame;
  }

  /**
   * Calls the constroler's fit method.
   */
  public void execute() {
    ((IView) intFrame.getView()).getViewState().setTranslationX(0.0);
    ((IView) intFrame.getView()).getViewState().setTranslationY(0.0);
    ((IView) intFrame.getView()).getViewState().setTranslationZ(0.0);

    ((IView) intFrame.getView()).getViewState()
        .setBasePoint(((IView) intFrame.getView()).getController().getBarycenter());
    ((IView) intFrame.getView()).getController().fit();

    ((IView) intFrame.getView()).getViewState().setLimitsHasChanged(true);
    ((IView) intFrame.getView()).getDrawingArea().display();
  }

  @Override
  public void redo() {

  }

  @Override
  public void undo() {

  }

}