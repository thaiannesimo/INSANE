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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;

/**
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 21 July 2017
 */
public class SelectAllBarsCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private IView view;
  private ViewState viewState;
  private static final String STEELREINFORCINGBARS_COMPOSER = "STEELREINFORCINGBARS_COMPOSER";
  private int clicks = 0;
  // ****************************************************************************

  /**
   * Creates new SelectAllBarsCommand.
   * 
   * @param parent the parent Internal Interface GeoJOGL
   */
  public SelectAllBarsCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.view = (IView) intFrame.getView();
    this.viewState = (ViewState) view.getViewState();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
  }

  // ****************************************************************************

  /**
   * The execute method.
   */
  public void execute() {

    viewState.getSteelReinforcingBarsVisualizable().setSelectable(true);

    clicks++;
    if (clicks % 2 != 0) {
      controller.getComposer(STEELREINFORCINGBARS_COMPOSER).selectAll();
      da.recompose();
      da.display();
    } else {
      controller.getComposer(STEELREINFORCINGBARS_COMPOSER).deSelectAll();
      da.recompose();
      da.display();
    }

  }

  // ****************************************************************************

  /** The undo method. */
  public void undo() {
    controller.deSelectAll();
    da.recompose();
    da.display();
  }

  // ****************************************************************************

  /** The redo method. */
  public void redo() {
    this.execute();
  }

  // ****************************************************************************
} // end of this class
