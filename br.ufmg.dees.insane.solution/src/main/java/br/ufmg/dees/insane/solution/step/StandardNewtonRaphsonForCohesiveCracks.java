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
import br.ufmg.dees.insane.model.femmodel.node.Node;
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
 * @version December 2025
 * @see https://doi.org/10.1002/nme.849
 *
 */
public class StandardNewtonRaphsonForCohesiveCracks extends StandardNewtonRaphson {
  
  protected IVector f_coh;
  protected IMatrix K_coh;
  
  protected IVector x_free;
  protected IVector dx_free;
  protected IVector dxp_free;
  protected IVector dxq_free;
  protected IMatrix K_free;
  protected IVector p_free;
  protected IVector q_free;
  protected IVector r_free;
  protected IVector f_free;
  
  protected SurfaceDiscontinuityByGfem sD;
  protected boolean cohesivePropagationWasStarted;
  protected double totalArea;
  private static final long serialVersionUID = 1L;
  
  public StandardNewtonRaphsonForCohesiveCracks() {
    super(); 
    totalArea = 0;
  }

  @Override
  public void execute() throws Exception {
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    
    ////////////////////////////////////// - start
    x_free = ((GFemAssembler) assembler).getAdditionalXu();
    dx_free = new IVector(x.getSize());
    dxp_free = new IVector(x.getSize());
    dxq_free = new IVector(x.getSize());
    //////////////////////////////////////- end
    
    sD = (SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0);
    cohesivePropagationWasStarted = this.sD.getCohesivePropagationWasStarted();
    
    f_coh = new IVector(x.getSize());
    K_coh = new IMatrix(x.getSize(), x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());
    
    //////////////////////////////////////- start
    p_free = new IVector(p.getSize());
    f_free = new IVector(r.getSize());
    q_free = new IVector(r.getSize());
    r_free = new IVector(getProportionalLoad());
    r_free.scale(loadFactorTotal);
    r_free.add(getConstantLoad());
    K_free = new IMatrix(x.getSize(), x.getSize());
    //////////////////////////////////////- end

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
      
      K_free.set(cuu);

      this.getXpAndXq();
      
      is.setIterationCounter(currentIteration);
      double lf = 0;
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
        this.testIntegrationOverSurface();
        //this.computeMatrixConditionNumber();
        currentIteration = 1;
        //printFinalVariables();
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
    
    p_free = p;
    sel.setSystem(K_free, p_free);
    sel.solveEquations();
    dxp_free = sel.getXVector();
    
    sel.setBVector(q_free);
    sel.solveEquations();
    dxq_free = sel.getXVector();
  }
  
  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    //((GFemAssembler) assembler).setAdditionalXu(x);
    r.add(p.scale2(lambda));
    loadFactorTotal += lambda;
    
    dx_free.add(dxp_free.scale2(lambda), dxq_free);
    x_free.add(dx_free);
    ((GFemAssembler) assembler).setAdditionalXu(x_free);
    r_free.add(p_free.scale2(lambda));
  }
  
  @Override
  public void residue() throws Exception {
    this.f = assembler.getFp();
    if (this.cohesivePropagationWasStarted) {
      f_coh = assembler.getCohesiveFp();
      this.f.add(f_coh);
    }
    q.sub(r, this.f);
    
    this.f_free = assembler.getFp();
    q_free.sub(r_free, f_free);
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
  
  protected void testIntegrationOverSurface() {
    double area = ((GFemAssembler) assembler).getIntegralOverSurface();
    System.out.println("=====================================================");
    System.out.println("CRACK SURFACE AREA FOR STEP " + stepCount + ": " + area);
    System.out.println("=====================================================");
  }
  
  protected void computeMatrixConditionNumber() {
    double conditionNumber = cuu.getMatrixScaledConditionNumberJeigen();
    DecimalFormat fmt = new DecimalFormat();
    fmt.applyPattern("0.0000E00");
    System.out.println("==========================================================");
    System.out.println("Step " + this.getLabel() + ", iter. " + this.currentIteration + ": c_uu condition number = " + fmt.format(conditionNumber));
    System.out.println("==========================================================");
  }
  
  protected void printCohesiveResults() {
    System.out.println("==========================================================");
    System.out.println("COHESIVE LOAD-DISPLACEMENT RESPONSE FOR STEP " + stepCount + ": ");
    System.out.println("LOAD FACTOR = " + loadFactorTotal);
    printDisplacementCtrl();
    //printSENBeamResults();
  }
  
  protected void printInitialVariables() {
    System.out.println("==========================================================");
    System.out.println("Initial Vector p: " + p.norm());
    System.out.println("Initial Vector q: " + q.norm());
    System.out.println("Initial Vector x: " + x.norm());
    System.out.println("Initial Vector dx: " + dx.norm());
    System.out.println("Initial Vector r: " + r.norm());
    System.out.println("Initial Load Factor: " + loadFactorTotal);
    System.out.println("==========================================================");
  }
  
  protected void printFinalVariables() {
    System.out.println("==========================================================");
    System.out.println("Final Vector p: " + p.norm());
    System.out.println("Final Vector q: " + q.norm());
    System.out.println("Final Vector x: " + x.norm());
    System.out.println("Final Vector dx: " + dx.norm());
    System.out.println("Final Vector r: " + r.norm());
    System.out.println("Final Load Factor: " + loadFactorTotal);
    System.out.println("==========================================================");
  }
  
  protected void printDisplacementCtrl() {
    double displCtrl = 0;
    if (this.is instanceof DisplacementControl) {
      int eqCtrl = ((DisplacementControl) this.is).getDisplacementControlEquation();
      displCtrl = this.x.getElement(eqCtrl - 1);
    }
    System.out.println("DISPLACEMENT (CONTROL) = " + displCtrl);
    System.out.println("==========================================================");
  }
  
  protected void printSENBeamResults() {
    double dy1 = 0;
    double dy2 = 0;
    double dx3 = 0;
    double dx4 = 0;
    double cmsd = 0;
    double cmod = 0;
    if (this.is instanceof DisplacementControl) {
      // nodeResult = node used for plot result
      String node1 = "472";
      String node2 = "373";
      String node3 = "452";
      String node4 = "393";
      // x = 1; y = 2; z = 3
      int directionControl = 2;
      int eqResult = this.getAssembler().getModel().getNode(node1).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
      dy1 = this.x.getElement(eqResult - 1);
      
      directionControl = 2;
      eqResult = this.getAssembler().getModel().getNode(node2).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
      dy2 = this.x.getElement(eqResult - 1);
      
      directionControl = 1;
      eqResult = this.getAssembler().getModel().getNode(node3).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
      dx3 = this.x.getElement(eqResult - 1);
      
      directionControl = 1;
      eqResult = this.getAssembler().getModel().getNode(node4).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
      dx4 = this.x.getElement(eqResult - 1);
    }
    cmsd = dy2 - dy1;
    cmod = dx3 - dx4;
    System.out.println("CMSD = " + cmsd);
    System.out.println("CMOD = " + cmod);
    System.out.println("==========================================================");
  }
  
  protected void printX() {
    System.out.println("==========================================================");
    System.out.println("Vector x (x_coh + x_free): " + x.norm());
    System.out.println("Vector x_free: " + x_free.norm());
    System.out.println("==========================================================");
  }

}
