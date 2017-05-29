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

package br.ufmg.dees.insane.ui.rich.postp.view;

import br.ufmg.dees.insane.model.postp.PostpModel;

import java.io.Serializable;

/**
 * A class representing the state of the model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since november 2007
 */
public class PostpFile implements Serializable {

  private static final long serialVersionUID = 1L;

  private PostpModel model;
  private PostpViewState viewState;

  /**
   * The class constructor.
   */
  public PostpFile() {
  }

  /**
   * Returns the viewState.
   * @return the viewState
   */
  public PostpViewState getViewState() {
    return viewState;
  }

  /**
   * Sets the viewState.
   * @param viewState the viewState to set
   */
  public void setViewState(PostpViewState viewState) {
    this.viewState = viewState;
  }

  /**
   * The method returns the model.
   * 
   * @return the model
   */
  public PostpModel getModel() {
    return model;
  }

  /**
   * Set PostpModel to model.
   * 
   * @param model the model to set
   */
  public void setModel(PostpModel model) {
    this.model = model;
  }

}
