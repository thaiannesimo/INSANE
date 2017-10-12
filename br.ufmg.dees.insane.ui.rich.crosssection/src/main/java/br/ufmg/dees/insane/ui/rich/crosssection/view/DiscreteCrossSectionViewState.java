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

package br.ufmg.dees.insane.ui.rich.crosssection.view;

import br.ufmg.dees.insane.commons.view.jogl.ViewState;

import java.io.Serializable;

/**
 * DiscreteCrossSectionViewState class.
 * @author Debora Cordeiro
 *
 */
public class DiscreteCrossSectionViewState extends ViewState implements Serializable {

  private DiscretizationVisualizable discretizationVisualizable = new DiscretizationVisualizable();
  private MaterialPointVisualizable materialPointVisualizable = new MaterialPointVisualizable();
  private CentroidVisualizable centroidVisualizable = new CentroidVisualizable();

  private static final long serialVersionUID = 1L;

  /**
   * The class constructor.
   */
  public DiscreteCrossSectionViewState() {
    setSnap(false);
    setGrid(false);
  }

  /**
   * Returns the discretizationVisualizable.
   * @return the discretizationVisualizable
   */
  public DiscretizationVisualizable getDiscretizationVisualizable() {
    return discretizationVisualizable;
  }

  /**
   * Sets the discretizationVisualizable.
   * @param discretizationVisualizable the discretizationVisualizable to set
   */
  public void setDiscretizationVisualizable(DiscretizationVisualizable discretizationVisualizable) {
    this.discretizationVisualizable = discretizationVisualizable;
  }

  /**
   * Returns the materialPointVisualizable.
   * @return the materialPointVisualizable
   */
  public MaterialPointVisualizable getMaterialPointVisualizable() {
    return materialPointVisualizable;
  }

  /**
   * Sets the materialPointVisualizable.
   * @param materialPointVisualizable the materialPointVisualizable to set
   */
  public void setMaterialPointVisualizable(MaterialPointVisualizable materialPointVisualizable) {
    this.materialPointVisualizable = materialPointVisualizable;
  }

  /**
   * Returns the centroidVisualizable.
   * @return the centroidVisualizable
   */
  public CentroidVisualizable getCentroidVisualizable() {
    return centroidVisualizable;
  }

  /**
   * Sets the centroidVisualizable.
   * @param centroidVisualizable the centroidVisualizable to set
   */
  public void setCentroidVisualizable(CentroidVisualizable centroidVisualizable) {
    this.centroidVisualizable = centroidVisualizable;
  }

}