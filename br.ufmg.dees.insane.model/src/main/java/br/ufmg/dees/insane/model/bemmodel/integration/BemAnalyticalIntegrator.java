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
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class which is responsible for 1D weakly and Strongly singular
 * integrations.
 * 
 * @author Filipe Emanuel and Rodrigo Peixoto
 * @since April 2013
 */
public class BemAnalyticalIntegrator extends BemIntegrator {

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    double l = e.getElementLength().getElement(0);

    double c1 = fs.getAnalyticalIntegrationMaterialConstant(
        cp.getDgn().getMaterial().getMaterialValues()) * l;

    // BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    // IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    int iNodesPerElem = shape.getNumberOfNodes();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    switch (key) {
    case 0:

      for (int i = 0; i < numRow; i++) {
        for (int j = 0; j < numCol * iNodesPerElem; j++) {
          if (i == j) {
            coefficients.setElement(i, j, c1);
          } else {
            coefficients.setElement(i, j, 0.0);
          }
        }
      }
      return coefficients;

    case 1:

      for (int i = 0; i < numRow; i++) {
        for (int j = 0; j < numCol * iNodesPerElem; j++) {
          coefficients.setElement(i, j, 0.0);
        }
      }
      return coefficients;

    default:
      throw new UnsupportedOperationException(
          "Error defining singular alytical integration: non-supported fundamental solution");
    }

  }

}