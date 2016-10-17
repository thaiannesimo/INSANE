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
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * A class defining the Beer BEM integration criterion.
 * 
 * @since June 2012
 */
public class BemIntegrationCriterionBeer extends BemIntegrationCriteria {

  private static int distant = 6;
  private static int close = 12;
  private static int veryclose = 24;

  /** Integration criterion constructor. */
  public BemIntegrationCriterionBeer() {

    ArrayList<IMatrix> arrayCriterion = new ArrayList<IMatrix>();

    IMatrix mIntegCriterion0 = new IMatrix(8, 4);

    mIntegCriterion0.getMatrix()[0][0] = 2;
    mIntegCriterion0.getMatrix()[1][0] = 3;
    mIntegCriterion0.getMatrix()[2][0] = 4;
    mIntegCriterion0.getMatrix()[3][0] = 5;
    mIntegCriterion0.getMatrix()[4][0] = 6;
    mIntegCriterion0.getMatrix()[5][0] = 7;
    mIntegCriterion0.getMatrix()[6][0] = 8;
    mIntegCriterion0.getMatrix()[7][0] = 12;

    mIntegCriterion0.getMatrix()[0][1] = 1.6382;
    mIntegCriterion0.getMatrix()[1][1] = 0.6461;
    mIntegCriterion0.getMatrix()[2][1] = 0.3550;
    mIntegCriterion0.getMatrix()[3][1] = 0.2230;
    mIntegCriterion0.getMatrix()[4][1] = 0.1490;
    mIntegCriterion0.getMatrix()[5][1] = 0.1021;
    mIntegCriterion0.getMatrix()[6][1] = 0.0698;
    mIntegCriterion0.getMatrix()[7][1] = 0.0;

    mIntegCriterion0.getMatrix()[0][2] = 2.6230;
    mIntegCriterion0.getMatrix()[1][2] = 1.0276;
    mIntegCriterion0.getMatrix()[2][2] = 0.5779;
    mIntegCriterion0.getMatrix()[3][2] = 0.3783;
    mIntegCriterion0.getMatrix()[4][2] = 0.2679;
    mIntegCriterion0.getMatrix()[5][2] = 0.1986;
    mIntegCriterion0.getMatrix()[6][2] = 0.1512;
    mIntegCriterion0.getMatrix()[7][2] = 0.0;

    mIntegCriterion0.getMatrix()[0][3] = 3.5627;
    mIntegCriterion0.getMatrix()[1][3] = 1.3857;
    mIntegCriterion0.getMatrix()[2][3] = 0.7846;
    mIntegCriterion0.getMatrix()[3][3] = 0.5212;
    mIntegCriterion0.getMatrix()[4][3] = 0.3767;
    mIntegCriterion0.getMatrix()[5][3] = 0.2864;
    mIntegCriterion0.getMatrix()[6][3] = 0.2249;
    mIntegCriterion0.getMatrix()[7][3] = 0.0;

    arrayCriterion.add(0, mIntegCriterion0);

    setIntegCriterion(arrayCriterion);

  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfGaussPoints(BemElement be, BemNode cp, FundamentalSolution fs) {

    if (be.getShape().getNumberOfNaturalCoords() == 0) {
      return 1;
    }

    double dR = be.getMinDistance(cp);

    if (dR < 1.000) {
      if (be.getShape() instanceof BT3) {
        return 13;
      }
      return veryclose;
    } else if (dR < 4.000) {
      if (be.getShape() instanceof BT3) {
        return 13;
      }
      return close;
    } else {
      return distant;
    }

  }

  /**
   * Set the criterion number of gauss points for 'distant' points. See
   * criterion for details.
   * 
   * @param n A int.
   */
  public static void setNumberOfGaussPointsWhenDistant(int n) {
    distant = n;
  }

  /**
   * Set the criterion number of gauss points for 'close' points. See criterion
   * for details.
   * 
   * @param n A int.
   */
  public static void setNumberOfGaussPointsWhenClose(int n) {
    close = n;
  }

  /**
   * Set the criterion number of gauss points for 'very close' points. See
   * criterion for details.
   * 
   * @param n A int.
   */
  public static void setNumberOfGaussPointsWhenVeryClose(int n) {
    veryclose = n;
  }

}
