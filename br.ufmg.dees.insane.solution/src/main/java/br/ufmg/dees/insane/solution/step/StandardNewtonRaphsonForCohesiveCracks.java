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

package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

/**
 * A Standard Newton-Raphson class for nonlinear cohesive cracks problems, where the zero stress intensity factor condition is imposed.
 * For cohesive cracks, the stress intensity factor at the crack front should vanish, which implies that the crack closes smoothly.
 * @author Kelson Wolff
 * @since November 2020
 * @see https://doi.org/10.1002/nme.849
 *
 */
public class StandardNewtonRaphsonForCohesiveCracks extends StandardNewtonRaphson {
  
  protected IMatrix ccuu;
  protected IMatrix cuut;
  protected IVector fcoh;

  private static final long serialVersionUID = 1L;

  @Override
  public void execute() throws Exception {
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    
    cuut = new IMatrix(x.getSize(), x.getSize());
    cuu = new IMatrix(x.getSize(), x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    fcoh = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    currentIteration = 1;
    for (int j = 0; j < numMaxIterations; j++) {
      
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      
      /*if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }*/
      
      IMatrix kuu = assembler.getIncrementalCuu();
      this.ccuu = assembler.getCohesiveIncrementalCuu(); // ccuu = K_coh
      this.cuu.sub(kuu, ccuu);
      
      // this.getXPXQ();
      this.getXpAndXq();
      
      is.setIterationCounter(currentIteration);
      double lf;
      if (currentIteration == 1) {
        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
        } else {
          lf = is.getPredictor();
        }
      } else {
        lf = is.getCorrector();
      }
      
      this.assignStepState(lf);
      
      this.f = assembler.getFp();

      this.fcoh = assembler.getCohesiveFp(); // f_coh
      this.f.add(fcoh);
      
      q.sub(r, this.f);
      
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        return;
      }
    }
  }
  
  /**
   * Evaluates XP and XQ.
   **/
  /*protected void getXpAndXq() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    cuut.sub(cuu, ccuu); // cuut = K_T = K - K_coh
    sel.setSystem(cuut, p);
    sel.solveEquations();
    dxp = sel.getXVector(); // dxp = q_e = (K_T)^(-1) * f_ext

    sel.setBVector(r);
    sel.solveEquations();
    dxq = sel.getXVector();
    dxq.negate(); // dxq = Delta_q_ = -(K_T)^(-1) * R
  }*/
  
  protected void getXpAndXq() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    sel.setSystem(cuu, p);
    sel.solveEquations();
    dxp = sel.getXVector();

    sel.setBVector(q);
    sel.solveEquations();
    dxq = sel.getXVector();
  }
  
  /*public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    IVector aux = new IVector(p.getSize());
    aux.add(p.scale2(lambda), fcoh);
    r.add(aux);
    loadFactorTotal += lambda;
  }*/
  
  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));
    loadFactorTotal += lambda;
  }

}
