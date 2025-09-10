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

import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

import java.text.DecimalFormat;

/**
 * A Standard Newton-Raphson class for nonlinear cohesive cracks problems.
 * @author Kelson Wolff
 * @since August 2025
 * @see https://doi.org/10.1002/nme.849
 *
 */
public class StandardNewtonRaphsonForCohesiveCracks2 extends StandardNewtonRaphson {
  
  protected IVector f_coh;
  protected IMatrix K_coh;
  protected IVector x_cohesive;
  protected SurfaceDiscontinuityByGfem sD;
  protected boolean cohesivePropagationWasStarted;
  protected double totalArea;
  protected boolean elasticConvResult;
  protected boolean cohesiveConvResult;
  protected boolean isCohesiveIteration;
  protected IVector x_init;
  protected IVector r_init;
  protected boolean reset;
  protected int firstCohesiveIteration;
  protected double initialLFTotal;
  
  private static final long serialVersionUID = 1L;

  public StandardNewtonRaphsonForCohesiveCracks2() {
    // TODO Auto-generated constructor stub
    super(); 
    totalArea = 0;
  }

  public StandardNewtonRaphsonForCohesiveCracks2(int numMaxIterations, double tolerance, byte convType) {
    super(numMaxIterations, tolerance, convType);
    // TODO Auto-generated constructor stub
    totalArea = 0;
  }
  
  @Override
  public void execute() throws Exception {
    sD = (SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0);
    cohesivePropagationWasStarted = this.sD.getCohesivePropagationWasStarted();
    
    convResult = false;
    elasticConvResult = false;
    cohesiveConvResult = false;
    isCohesiveIteration = false;
    reset = false;
    firstCohesiveIteration = 0;
    
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    x_init = new IVector(x.getSize());
    
    f_coh = new IVector(x.getSize());
    K_coh = new IMatrix(x.getSize(), x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(initialLoadFactor);
    r.add(getConstantLoad());
    r_init = new IVector(r.getSize()); 

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();
    
    stepCount++;

    for (int j = 0; j < numMaxIterations; j++) {
      
      if (currentIteration == 1) {
        x_init.set(x);
        r_init.set(r);
        initialLFTotal = loadFactorTotal;
        printInitialVariables();
      }
      
      if (reset) {
        x.set(x_init);
        r.set(r_init);
        loadFactorTotal = initialLFTotal;
        q.zero();
        dx.zero();
        reset = false;
      }
      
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

      this.getXpAndXq();
      
      is.setIterationCounter(currentIteration);
      double lf;
      if (currentIteration == 1 || currentIteration == firstCohesiveIteration) {
        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
        } else {
          lf = is.getPredictor();
        }
      } else {
        lf = is.getCorrector();
      }
      
      this.assignStepState(lf);
      
      //compute Q
      this.residue();
      this.setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        currentIteration = 1;
        printFinalVariables();
        printCohesiveResults();
        return;
      }
    }
  }
  
  protected void getXpAndXq() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    if (isCohesiveIteration) {
      try {
        K_coh = assembler.getCohesiveIncrementalCuu();
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      cuu.add(K_coh);
    }
    
    sel.setSystem(cuu, p);
    sel.solveEquations();
    dxp = sel.getXVector();

    sel.setBVector(q);
    sel.solveEquations();
    dxq = sel.getXVector();
  }
  
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    if (isCohesiveIteration) {
      assembler.setXu(x);
    } else {
      assembler.setXu(x);
      ((GFemAssembler) assembler).setAdditionalXu(x);
    }
    r.add(p.scale2(lambda));
    loadFactorTotal += lambda;
  }
  
  public void residue() throws Exception {
    this.f = assembler.getFp();
    if (isCohesiveIteration) {
      f_coh = assembler.getCohesiveFp();
      this.f.add(f_coh);
    }
    q.sub(r, this.f); 
  }
  
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      if (isCohesiveIteration) {
        cohesiveConvResult = conv.checkConvergence(q, r);
      } else {
        elasticConvResult = conv.checkConvergence(q, r);
      } 
    } else if (convType == DISPLACEMENT) {
      if (isCohesiveIteration) {
        cohesiveConvResult = conv.checkConvergence(dx, x);
      } else {
        elasticConvResult = conv.checkConvergence(dx, x);
      } 
    } else if (convType == BOTH) {
      if (isCohesiveIteration) {
        cohesiveConvResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
      } else {
        elasticConvResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
      }
    }
    if (cohesivePropagationWasStarted) {
      if (elasticConvResult) {
        isCohesiveIteration = true;
        if (!reset) {
          reset = true;
          firstCohesiveIteration = currentIteration + 1;
        }
        if (cohesiveConvResult) {
          convResult = true;
        } 
      } 
    } else {
      if (elasticConvResult) {
        convResult = true;
      } 
    }
    this.currentError = conv.getError();
  }
  
  private void testIntegrationOverSurface() {
    double area = ((GFemAssembler) assembler).getIntegralOverSurface();
    System.out.println("=====================================================");
    System.out.println("CRACK SURFACE AREA FOR STEP " + stepCount + ": " + area);
    System.out.println("=====================================================");
  }
  
  private void computeMatrixConditionNumber() {
    double conditionNumber = cuu.getMatrixScaledConditionNumberJeigen();
    DecimalFormat fmt = new DecimalFormat();
    fmt.applyPattern("0.0000E00");
    System.out.println("==========================================================");
    System.out.println("Step " + this.getLabel() + ", iter. " + this.currentIteration + ": c_uu condition number = " + fmt.format(conditionNumber));
    System.out.println("==========================================================");
  }
  
  protected void printCohesiveResults() {
    double displ = 0;
    if (this.is instanceof DisplacementControl) {
      int eqCtrl = ((DisplacementControl) this.is).getDisplacementControlEquation();
      displ = this.x.getElement(eqCtrl - 1);
    }
    System.out.println("==========================================================");
    System.out.println("COHESIVE LOAD-DISPLACEMENT RESPONSE FOR STEP " + stepCount + ": ");
    System.out.println("LOAD FACTOR = " + loadFactorTotal);
    System.out.println("DISPLACEMENT = " + displ);
    System.out.println("==========================================================");
  }
  
  protected void printInitialVariables() {
    System.out.println("==========================================================");
    System.out.println("Initial Vector x: " + x_init.norm());
    System.out.println("Initial Vector r: " + r_init.norm());
    System.out.println("Initial Load Factor: " + initialLFTotal);
    System.out.println("==========================================================");
  }
  
  protected void printFinalVariables() {
    System.out.println("==========================================================");
    System.out.println("Final Vector x: " + x.norm());
    System.out.println("Final Vector r: " + r.norm());
    System.out.println("Final Load Factor: " + loadFactorTotal);
    System.out.println("==========================================================");
  }

}
