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

package br.ufmg.dees.insane.util.eigenvaluesolver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class for modal analysis.
 * 
 * @author Leibnitz Germanio, Roque Pitangueira, Flavio Fonseca
 * @since February 2005, last September 2007
 */
public class SubspaceIteration extends EigenvalueSolver implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The Inverse Iteration problem of this Subspace problem. */
  private final InverseIteration invIter = new InverseIteration();

  /** The extended subspace number of modes. */
  private int extendedNumOfModes;

  /** {@inheritDoc} */
  @Override
  public void modalSolver() {
    IMatrix lu = new IMatrix(this.getA().getNumRow(), this.getA().getNumCol());
    IVector p = new IVector(this.getA().getNumRow());
    this.getA().lud(lu, p);

    if (this.getNumOfModes() < 3 && 2 * this.getNumOfModes() <= this.getA().getNumRow()) {
      extendedNumOfModes = 2 * this.getNumOfModes();
    } else if (this.getNumOfModes() + 3 <= this.getA().getNumRow()) {
      extendedNumOfModes = 3 + this.getNumOfModes();
    } else {
      extendedNumOfModes = this.getNumOfModes();
    }

    this.setLambda(new IVector(extendedNumOfModes));

    IMatrix q = new IMatrix(extendedNumOfModes, extendedNumOfModes); // subspace
                                                                     // eigenvector
    IMatrix aux;
    IVector phii = new IVector(this.getA().getNumRow()); // current phi column
                                                         // being calculated
    IMatrix psl = new IMatrix(this.getA().getNumRow(), extendedNumOfModes); // pseudo
                                                                            // static
                                                                            // load
    IMatrix sa = new IMatrix(extendedNumOfModes, extendedNumOfModes); // subspace
                                                                      // a
                                                                      // matrix
    IMatrix sb = new IMatrix(extendedNumOfModes, extendedNumOfModes); // subspace
                                                                      // b
                                                                      // matrix
    double calculatedPrecision = 1;
    this.getLambda().setElement(0, 1);
    this.randomPhiGenerator();

    while (calculatedPrecision > this.getPrecision()) {
      psl.mul(this.getB(), this.getPhi());
      for (int i = 0; i < extendedNumOfModes; i++) {
        phii.ludBackSolve(lu, psl.getColumn(i), p);
        this.getPhi().setColumn(i, phii);
      }
      aux = new IMatrix(this.getB().getNumRow(), extendedNumOfModes);
      aux.mul(this.getA(), this.getPhi());
      sa.mulTransposeLeft(this.getPhi(), aux);
      aux.mul(this.getB(), this.getPhi());
      sb.mulTransposeLeft(this.getPhi(), aux);

      // Creates an instance of the Inverse Iteration Modal to obtain the
      // inverse iteration solution
      this.invIter.setModalProblem(sa, sb);
      this.invIter.setNumOfModes(extendedNumOfModes);
      this.invIter.setPrecision(this.getPrecision());

      invIter.modalSolver();
      aux = new IMatrix(invIter.getEigenVectors());
      q.set(invIter.getEigenVectors());

      calculatedPrecision = Math.abs(
          (this.getLambda().getElement(0) - invIter.getEigenValues().getElement(0)) / this.getLambda().getElement(0));
      for (int i = 1; i < extendedNumOfModes; i++) {
        if (calculatedPrecision < Math.abs((this.getLambda().getElement(i) - invIter.getEigenValues().getElement(i))
            / this.getLambda().getElement(i))) {
          calculatedPrecision = Math.abs((this.getLambda().getElement(i) - invIter.getEigenValues().getElement(i))
              / this.getLambda().getElement(i));
        }
      }

      this.getLambda().set(invIter.getEigenValues());
      aux = new IMatrix(this.getPhi());
      this.getPhi().mul(aux, q);
    }

    for (int i = 0; i < extendedNumOfModes; i++) {
      this.getLambda().setElement(i, invIter.getEigenValues().getElement(i) + this.getSpectralShift());
    }

    this.getPhi().trim(this.getA().getNumRow(), this.getNumOfModes());
    this.getLambda().setSize(this.getNumOfModes());
    this.numOfNullEigenValues();
  }

  /** {@inheritDoc} */
  @Override
  public void randomPhiGenerator() {
    this.setPhi(new IMatrix(this.getA().getNumRow(), extendedNumOfModes));
    for (int i = 0; i < this.getA().getNumRow(); i++) {
      for (int j = 0; j < extendedNumOfModes; j++) {
        this.getPhi().setElement(i, j, Math.random());
      }
    }
  }

}
