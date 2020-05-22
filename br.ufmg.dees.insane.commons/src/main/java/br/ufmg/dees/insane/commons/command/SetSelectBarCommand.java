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
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;

import java.awt.Cursor;

/**
 * Command which prepares the Interface to select only bar elements.
 * 
 * @author Silva, Leandro Lopes
 * @since 05 set 2017
 */
public class SetSelectBarCommand implements Command {

  private InternalInterface intFrame;
  private DrawingArea da;
  private IView view;
  private ViewState viewState;

  // *****************************************************************************

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public SetSelectBarCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.view = (IView) intFrame.getView();
    this.viewState = (ViewState) view.getViewState();
    this.da = (DrawingArea) view.getDrawingArea();
  }

  // ***************************************************************************

  /** The execute method. */
  public void execute() {
      da.removeAllCommands();
      try {
        ((IView) intFrame.getView()).getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
      } catch (IndexOutOfBoundsException obe) {
        System.out.println(obe.toString());
      }
      da.setClickedCommand(new SelectCommand(intFrame));
      da.setRightClickedCommand(new SelectClearCommand(intFrame));
      da.setShape(null);

      viewState.getVertexVisualizable().setSelectable(false);
      viewState.getEdgeVisualizable().setSelectable(false);
      viewState.getFaceVisualizable().setSelectable(false);
      viewState.getSteelReinforcingBarsVisualizable().setSelectable(true);

  }

  // ****************************************************************************

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  // ****************************************************************************

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

  // ****************************************************************************
} // end of this class
