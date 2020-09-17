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

package br.ufmg.dees.insane.commons.view.jogl;

import br.ufmg.dees.insane.commons.controller.Controller;

/**
 * IView class.
 * @author Samuel Silva Penna.
 * @since October 2008.
 */
public abstract class IView {

  private DrawingArea drawingArea;

  private ViewState viewState;

  private Controller controller;

  /**
   * The constructor of this class..
   */
  public IView() {

  }

  /**
   * Returns the current da.
   * @return the current da
   */
  public DrawingArea getDrawingArea() {
    return drawingArea;
  }

  /**
   * setDrawingArea.
   * @param drawingArea set the da.
   */
  public void setDrawingArea(DrawingArea drawingArea) {
    this.drawingArea = drawingArea;
  }

  /**
   * Returns the state.
   * @return the state
   */
  public ViewState getViewState() {
    return viewState;
  }

  /**
   * setViewState.
   * @param viewState set the state.
   */
  public void setViewState(ViewState viewState) {
    this.viewState = viewState;
  }

  /**
   * Returns the controller.
   * @return the controller
   */
  public Controller getController() {
    return controller;
  }

  /**
   * setController.
   * @param controller set the controller.
   */
  public void setController(Controller controller) {
    this.controller = controller;
  }

  /**
   * Sets coords.
   * 
   * @param x x coord
   * @param y y coord
   * @param z z coord
   */
  public abstract void setCoord(String x, String y, String z);

}
