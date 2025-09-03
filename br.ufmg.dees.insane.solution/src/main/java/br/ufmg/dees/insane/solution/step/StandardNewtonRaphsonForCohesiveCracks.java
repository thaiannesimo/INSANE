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
 * A Standard Newton-Raphson class for nonlinear cohesive cracks problems, where the zero stress intensity factor condition is imposed.
 * For cohesive cracks, the stress intensity factor at the crack front should vanish, which implies that the crack closes smoothly.
 * @author Kelson Wolff
 * @since November 2020
 * @see https://doi.org/10.1002/nme.849
 *
 */
public class StandardNewtonRaphsonForCohesiveCracks extends StandardNewtonRaphson {
  
  protected IVector f_coh;
  protected IMatrix K_coh;
  protected IMatrix K_ext;
  protected IVector f_ext;
  protected IVector r_ext;
  protected IVector q_ext;
  protected IVector initialX_ext;
  protected IVector x_ext;
  protected IVector dx_ext;
  protected IVector dxp_ext;
  protected IVector dxq_ext;
  protected double lambda_ext;
  protected double loadFactorTotal_ext;
  protected SurfaceDiscontinuityByGfem sD;
  protected boolean cohesivePropagationWasStarted;
  protected double totalArea;

  private static final long serialVersionUID = 1L;
  
  public StandardNewtonRaphsonForCohesiveCracks() {
    super(); 
    lambda_ext = 0;
    loadFactorTotal_ext = 0;
    totalArea = 0;
  }

  @Override
  public void execute() throws Exception {
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    
    x_ext = ((GFemAssembler) assembler).getAdditionalXu();
    initialX_ext = x_ext;
    dx_ext = new IVector(x.getSize());
    dxp_ext = new IVector(x.getSize());
    dxq_ext = new IVector(x.getSize());
    
    sD = (SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0);
    cohesivePropagationWasStarted = this.sD.getCohesivePropagationWasStarted();
    
    f_coh = new IVector(x.getSize());
    K_coh = new IMatrix(x.getSize(), x.getSize());
    K_ext = new IMatrix(x.getSize(), x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());
    
    r_ext = new IVector(getProportionalLoad());
    //r_ext.scale(loadFactorTotal_ext);
    r_ext.scale(loadFactorTotal);
    r_ext.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());
    
    f_ext = new IVector(x.getSize());
    q_ext = new IVector(x.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    for (int j = 0; j < numMaxIterations; j++) {
      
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
      this.K_ext = assembler.getIncrementalCuu();

      // this.getXPXQ();
      this.getXpAndXq();
      
      is.setIterationCounter(currentIteration);
      double lf = 0;
      double lf_ext = 0;
      if (currentIteration == 1) {
        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
        } else {
          lf = is.getPredictor();
          lf_ext = is.getPredictor();
        }
      } else {
        lf = is.getCorrector();
        lf_ext = is.getCorrector();
        //this.setExternalLambda();
      }
      
      this.assignStepState(lf);
      //this.assignStepState2(lf, lf_ext);
      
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
        this.initialX_ext = this.x_ext;
        //this.testIntegrationOverSurface();
        //this.computeMatrixConditionNumber();
        currentIteration = 1;
        this.printCohesiveResults();
        return;
      }
    }
    
  }
  
  @Override
  protected void getXpAndXq() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    if (this.cohesivePropagationWasStarted) {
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
    
    sel.setSystem(K_ext, p);
    sel.solveEquations();
    dxp_ext = sel.getXVector();

    sel.setBVector(q_ext);
    sel.solveEquations();
    dxq_ext = sel.getXVector();
  }
  
  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));
    
    if (currentIteration == 1) {
      dx_ext.add(dxp_ext.scale2(lambda), dxq_ext);
      x_ext.add(dx_ext);
      ((GFemAssembler) assembler).setAdditionalXu(x_ext);
      r_ext.add(p.scale2(lambda));
    }
    
    loadFactorTotal += lambda;
  }
  
  /*protected void assignStepState2(double lambda, double lambda_ext) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));
    
    dx_ext.add(dxp_ext.scale2(lambda_ext), dxq_ext);
    x_ext.add(dx_ext);
    ((GFemAssembler) assembler).setAdditionalXu(x_ext);
    r_ext.add(p.scale2(lambda_ext));
    
    loadFactorTotal += lambda;
    loadFactorTotal_ext += lambda_ext;
  }*/
  
  @Override
  public void residue() throws Exception {
    this.f = assembler.getFp();
    this.f_ext = assembler.getFp();
    if (this.cohesivePropagationWasStarted) {
      f_coh = assembler.getCohesiveFp();
      this.f.add(f_coh);
    }
    q.sub(r, this.f);
    if (currentIteration == 1) {
      q_ext.sub(r_ext, this.f_ext);
    }
  }
  
  @Override
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      convResult = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
  }
  
  /*protected void setExternalLambda() {
    double lmbd = 0;
    if (this.is instanceof DisplacementControl) {
      int eqCtrl = ((DisplacementControl) this.is).getDisplacementControlEquation();
      double control = ((DisplacementControl) this.is).getLoadFactorControl();
      lmbd = (-this.dxq_ext.getElement(eqCtrl - 1) / this.dxp_ext.getElement(eqCtrl - 1));
      lmbd = lmbd * control;
    }
    this.lambda_ext = lmbd;
  } */
  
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

}
