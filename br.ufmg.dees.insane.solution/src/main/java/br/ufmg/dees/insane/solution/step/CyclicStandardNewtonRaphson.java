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
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;


/**
 * A class defining a Standard Newton-Raphson.
 * @author Lívia Ramos
 * @since 07/05/2019
 */
public class CyclicStandardNewtonRaphson extends StandardNewtonRaphson implements Step, Cloneable, Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Constructor method.
   */
  public CyclicStandardNewtonRaphson() {
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
    if (this.solverAdapter == null) {
      this.solverAdapter = new FemSolverAdapter(); 
    }
  }

  /**
   * Constructor method.
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   */
  public CyclicStandardNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    loadFactorMultiplier = 1.0;
    if (this.solverAdapter == null) {
      this.solverAdapter = new FemSolverAdapter();
    }
  }

  @Override
  public void execute() throws Exception {
    int tempCount = 1;

    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    currentIteration = 1;
    for (int j = 0; j < numMaxIterations; j++) {
      System.out.print("Iteration number" + j); //Test Lívia

      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }

      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }

      // this.getXPXQ();
      this.getXpAndXq();
      
      
      //lívia - INÍCIO
      
      //**************************** 1st Cyclic*****************************//
      //-----------------------------Unloading------------------------------//
      //if (this.stepCount == 15 && j == 0) {
        //is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      //-----------------------------Reloading------------------------------//
      //if (this.stepCount == 25 && j == 0) {
       // is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      
      //**************************** 2nd Cyclic*****************************/
      //-----------------------------Unloading------------------------------//
      //if (this.stepCount == 45 && j == 0) {
        //is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      //-----------------------------Reloading------------------------------//
      //if (this.stepCount == 55 && j == 0) {
        //is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      
      //**************************** 3rd Cyclic*****************************/
      //-----------------------------Unloading------------------------------//
      //if (this.stepCount == 75 && j == 0) {
       // is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      //-----------------------------Reloading------------------------------//
      //if (this.stepCount == 85 && j == 0) {
        //is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      
      //**************************** 4th Cyclic*****************************/
      //-----------------------------Unloading------------------------------//
      //if (this.stepCount == 105 && j == 0) {
        //is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      //-----------------------------Reloading------------------------------//
      //if (this.stepCount == 115 && j == 0) {
        //is.setLoadFactor(is.getLoadFactor() * -1.0);
      //}
      
      //lívia - FIM
      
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

      q.sub(r, this.f);
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();

      if (!convResult) {
        if (tempCount == 50) {
          tempCount = 0;
          //System.out.println("\nStep = " + stepCount + "; Iter. = " + currentIteration + "; Error = " + currentError);
        }
        currentIteration++;
        tempCount++;
      } else {
          
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        return;
      }
    }
  }
  
}