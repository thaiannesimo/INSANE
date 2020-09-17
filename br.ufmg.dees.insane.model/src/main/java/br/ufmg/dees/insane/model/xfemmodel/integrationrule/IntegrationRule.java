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

package br.ufmg.dees.insane.model.xfemmodel.integrationrule;

import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.List;

/**
 * IntegrationRule.
 * @author Kelson Wolff
 */
public abstract class IntegrationRule implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  private int numberOfIntegrationPoints;
  private List<IPoint3d> integrationPointsList;
  private List<Double> weightList;

  /**
   * Constructor.
   */
  public IntegrationRule() {
    this.numberOfIntegrationPoints = 0;
    this.integrationPointsList = new ArrayList<IPoint3d>();
    this.weightList = new ArrayList<Double>();
  }

  /**
   * getIntegrationPointsList.
   * @return the integrationPointsList
   */
  public List<IPoint3d> getIntegrationPointsList() {
    return integrationPointsList;
  }

  /**
   * getNumberOfIntegrationPoints.
   * @return the numberOfIntegrationPoints
   */
  public int getNumberOfIntegrationPoints() {
    return numberOfIntegrationPoints;
  }

  /**
   * getWeightList.
   * @return the weightList
   */
  public List<Double> getWeightList() {
    return weightList;
  }

  /**
   * Computes new integration points for provided XFEMElement e, splited by a crack.
   * @param e The provided XFEMElement.
   * @param nPoints The number of integration points for provided XFEMElement e.
   */
  public abstract void setUpIntegrationPoints(XfemElement e, int nPoints);

  /**
   * setIntegrationPointsList.
   * @param integrationPointsList the integrationPointsList to set
   */
  public void setIntegrationPointsList(List<IPoint3d> integrationPointsList) {
    this.integrationPointsList = integrationPointsList;
  }

  /**
   * setWeightList.
   * @param weightList the weightList to set
   */
  public void setWeightList(List<Double> weightList) {
    this.weightList = weightList;
  }

}