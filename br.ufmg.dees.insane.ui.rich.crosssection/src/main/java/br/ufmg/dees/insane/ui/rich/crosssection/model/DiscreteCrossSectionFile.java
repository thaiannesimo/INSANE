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

package br.ufmg.dees.insane.ui.rich.crosssection.model;

import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionViewState;

import java.io.Serializable;

/**
 * This class is used to store a model, its combinable, an the viewstate
 * necessary for its visualization.
 * 
 * @author Debora Cordeiro
 */
public class DiscreteCrossSectionFile implements Serializable {

  private static final long serialVersionUID = 1L;
  private DiscreteCrossSectionModel model;
  private DiscreteCrossSectionViewState viewState;
  private Combinable combinable;

  /**
   * The constructor.
   * 
   * @param model the model
   * @param viewState the view state
   * @param combinable the combinable
   */
  public DiscreteCrossSectionFile(DiscreteCrossSectionModel model, DiscreteCrossSectionViewState viewState,
      Combinable combinable) {
    this.model = model;
    this.viewState = viewState;
    this.combinable = combinable;
  }

  /**
   * Returns the model.
   * @return the model
   */
  public DiscreteCrossSectionModel getModel() {
    return model;
  }

  /**
   * Sets the model.
   * @param model the model to set
   */
  public void setModel(DiscreteCrossSectionModel model) {
    this.model = model;
  }

  /**
   * Returns the viewState.
   * @return the viewState
   */
  public DiscreteCrossSectionViewState getViewState() {
    return viewState;
  }

  /**
   * Sets the viewState.
   * @param viewState the viewState to set
   */
  public void setViewState(DiscreteCrossSectionViewState viewState) {
    this.viewState = viewState;
  }

  /**
   * Returns the combinable.
   * @return the combinable
   */
  public Combinable getCombinable() {
    return combinable;
  }

  /**
   * Sets the combinable.
   * @param combinable the combinable to set
   */
  public void setCombinable(Combinable combinable) {
    this.combinable = combinable;
  }

}