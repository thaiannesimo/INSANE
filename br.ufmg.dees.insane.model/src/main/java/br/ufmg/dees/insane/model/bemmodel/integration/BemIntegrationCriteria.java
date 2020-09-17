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

package br.ufmg.dees.insane.model.bemmodel.integration;

import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * A class defining a BEM integration criteria.
 * @author Filipe Emanuel
 * @since June 2012
 */
public abstract class BemIntegrationCriteria {

  private ArrayList<IMatrix> integCriterion;

  /**
   * Get the gauss quadrature order for regular integration for given minimum distance and singularity order.
   * @param be The boundary element to be integrated.
   * @param cp The current collocation node.
   * @param fs The fundamental solution.
   * @return The Gauss quadrature order.
   */
  public abstract int getNumberOfGaussPoints(BemElement be, BemNode cp, FundamentalSolution fs);

  /**
   * Returns the integration criterion.
   * @return The integration criterion
   **/
  public ArrayList<IMatrix> getIntegCriterion() {
    return integCriterion;
  }

  /**
   * Sets the integration criterion.
   * @param integCriterion The integration criterion to be set
   **/
  public void setIntegCriterion(ArrayList<IMatrix> integCriterion) {
    this.integCriterion = integCriterion;
  }

}