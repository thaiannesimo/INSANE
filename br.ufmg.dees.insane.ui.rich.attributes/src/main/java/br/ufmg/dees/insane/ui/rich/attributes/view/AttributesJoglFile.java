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

package br.ufmg.dees.insane.ui.rich.attributes.view;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;

import java.io.Serializable;

/**
 * This class is used to store the data structure and the view state necessary
 * for its visualization.
 * 
 * @author Carlos Belem
 * @since 5 August 2009
 */
public class AttributesJoglFile implements Serializable {

  private static final long serialVersionUID = 1L;
  private HalfEdgeDataStructure dataStructure;
  private AttributesViewState viewState;
  private Combinable combinable;

  /**
   * The constructor.
   * 
   * @param dataStructure the data structure
   * @param viewState the view state
   * @param combinable the combinable
   */
  public AttributesJoglFile(HalfEdgeDataStructure dataStructure, AttributesViewState viewState, Combinable combinable) {
    this.dataStructure = dataStructure;
    this.viewState = viewState;
    this.combinable = combinable;
  }

  /**
   * Returns the model.
   * @return the model
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * Sets dataStructure.
   * @param dataStructure the data structure to set
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * Returns the viewState.
   * @return the viewState
   */
  public AttributesViewState getViewState() {
    return viewState;
  }

  /**
   * Sets the viewState.
   * @param viewState the viewState to set
   */
  public void setViewState(AttributesViewState viewState) {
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
