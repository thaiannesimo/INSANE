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

package br.ufmg.dees.insane.model.xfemmodel.phenomenadetector;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ListIterator;

/**
 * CohesiveCrackPropagation.
 * @author Kelson Wolff
 */
public class CohesiveCrackPropagation extends PhenomenaDetector {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * The tensile strength of the material.
   */
  private double tensileStrength;

  /**
   * Constructor.
   */
  public CohesiveCrackPropagation() {

  }

  /**
   * getTensileStrength.
   * @return Returns the tensileStrength.
   */
  public double getTensileStrength() {
    return tensileStrength;
  }

  /**
   * setTensileStrength.
   * @param tensileStrength The tensileStrength to set.
   */
  public void setTensileStrength(double tensileStrength) {
    this.tensileStrength = tensileStrength;
  }

  /**
   * Verifies if the tensile strength limit is reached in any degeneration point that belongs to provided XFEMElement
   * elm. If this limit is reached, the crack is allowed to carry its propagation out.
   * @param elm The provided XFEMElement.
   * @return True if tensile strength limit is reached in any degeneration point that belongs to provided XFEMElement
   *         elm and false if it isn't reached.
   * @throws Exception e
   */
  public boolean verifyPhenomenonOccurrence(XfemElement elm) throws Exception {
    ListIterator<Degeneration> dgns = elm.getDegenerations().listIterator();
    while (dgns.hasNext()) {
      Degeneration dg = (Degeneration) dgns.next();
      ConstitutiveModel cm = dg.getRepresentation().getCm();
      if (cm instanceof LinearElasticConstModel) {
        IVector stresses = elm.getDegenerationDualInternalVariables(dg);
        IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
        IMatrix stressTensor2D = new IMatrix(2, 2);
        for (int i = 0; i < 2; i++) {
          for (int j = 0; j < 2; j++) {
            stressTensor2D.setElement(i, j, stressTensor.getElement(i, j));
          }
        }
        IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor2D);
        IMatrix principalStresses = eigenValues.getD();
        for (int i = 0; i < principalStresses.getNumRow(); i++) {
          for (int j = 0; j < principalStresses.getNumCol(); j++) {
            if (i == j) {
              if (principalStresses.getElement(i, j) >= this.tensileStrength) {
                return true;
              }
            }
          }
        }
      }
    }
    return false;
  }

}