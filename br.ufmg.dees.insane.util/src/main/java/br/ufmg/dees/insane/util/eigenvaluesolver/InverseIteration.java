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
 * A class for inverse iteration modal analysis.
 * 
 * @author Leibnitz Germanio, Roque Pitangueira, Flavio Fonseca
 * @since February 2005, last modified April 2014
 */
public class InverseIteration extends EigenvalueSolver implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public void modalSolver() {
    this.setLambda(new IVector(this.getNumOfModes()));
    randomPhiGenerator();
    IMatrix lu = new IMatrix(this.getA().getNumRow(), this.getA().getNumCol());
    IVector p = new IVector(this.getA().getNumRow());
    this.getA().lud(lu, p);

    double dv1 = 0, dv2 = 1; // deviations

    IVector psl = new IVector(this.getA().getNumRow()); // Pseudo Static Load
    IVector phii = new IVector(this.getPhi().getNumRow()); // phi(i) vector
    IVector phisa = new IVector(this.getA().getNumRow()); // phi(i) vector one
                                                          // step ahead

    for (int i = 0; i < this.getPhi().getNumCol(); i++) {
      phii.set(this.getPhi().getColumn(i));
      while (Math.abs((dv2 - dv1) / dv2) > this.getPrecision()) {
        psl.mul(this.getDynamicMatrix(), phii);

        // Calculating phisa
        // Choice of the solver:
        if (this.getSolverType() == 1) { // Cholesky method
          this.getSel().choleskySolver(this.getA(), psl);
          phisa = this.getSel().getXVector();

        } else if (this.getSolverType() == 2) { // Crout method
          this.getSel().croutSolver(this.getA(), psl);
          phisa = this.getSel().getXVector();

        } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate
                                                // Gradients method
          this.getSel().preconditionedConjugateGradientsSolver(this.getA(), psl);
          phisa = this.getSel().getXVector();

        } else if (this.getSolverType() == 4) { // Babuska Method
          this.getSel().babuskaSolverWithPCCGDiag(this.getA(), psl);
          phisa = this.getSel().getXVector();

        } else {
          phisa.ludBackSolve(lu, psl, p);
        }

        dv1 = dv2;
        dv2 = rayleighRatio(phisa, phii);
        phii.scale(1 / this.getRayleighNorm(), phisa);

      }

      this.getLambda().setElement(i, dv2 + this.getSpectralShift());
      this.getPhi().setColumn(i, phii);
      if (i != this.getNumOfModes() - 1) {
        this.getDynamicMatrix().set(matrixDeflator(phii, this.getDynamicMatrix()));
        dv1 = 0;
        dv2 = 1;
      }

    }

  }

}
