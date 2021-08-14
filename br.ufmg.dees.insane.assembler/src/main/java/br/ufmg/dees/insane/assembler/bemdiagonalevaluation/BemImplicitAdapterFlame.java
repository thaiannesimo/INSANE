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

package br.ufmg.dees.insane.assembler.bemdiagonalevaluation;

import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

/**
 * A BemImplicitAdapter.
 * @since January 2014
 */
public class BemImplicitAdapterFlame extends BemImplicitAdapterStandard {

  @Override
  public IVector evaluateStrainSolutionVectorDueToP(BemImplicit assembler, IMatrix c, IVector p) {
    System.out.println("*** BemImplicitAdapterFlame::evaluateStrainSolutionVectorDueToP() ***");
    System.out.println("*** THIS SHOULD NOT HAPPEN!!! ***");
    System.out.flush();
    System.exit(-1);
    //LinearEquationSystems sel = new LinearEquationSystems(SolverType.Flame);
    //sel.setSystem(c, p);
    //sel.solveEquations();
    //return sel.getXVector();
    return null;
  }

  @Override
  public IVector evaluateStrainSolutionVectorDueToQ(BemImplicit assembler, IMatrix c, IVector q) {
    //System.out.println("BemImplicitAdapterFlame::evaluateStrainSolutionVectorDueToQ()");
    //System.out.println("c(" + c.getNumRow() + "x" + c.getNumCol() + ") and q(size) = " + q.getSize());
    //System.out.flush();
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.Flame);
    sel.setSystem(c, q);
    sel.solveEquations();
    return sel.getXVector();
  }

  @Override
  public IVector getInitalStressDueToP(BemImplicit assembler, IMatrix iCuu, IVector ep) {

    BemProblemDriver pd = ((BemProblemDriver) assembler.getModel().getProblemDriver());

    IMatrix c = assembler.getmC();

    if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

      // print(" - DIVAR Evaluating [c] matrix. \n");
      c.sub(iCuu);

    } else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

      // print(" - IVAR Evaluating [c] matrix. \n");
      IMatrix mI = new FlameMatrix(assembler.getSizeOfS(), assembler.getSizeOfS());
      mI.setIdentity();
      c.mul(mI.sub2(iCuu)); 

    }

    // print(" - IVAR Evaluating [vSo] vector. \n");
    return c.mul(ep);

  }

}
