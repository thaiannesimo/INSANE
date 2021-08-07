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

import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.Iterator;

/**
 * A class defining a Standard Newton-Raphson for coupled meshfree-fem with localization analysis.
 * @author Samir Silva Saliba
 * @since October 2020
 */
public class StandardNewtonRaphsonCoupled extends StandardNewtonRaphson {
  
  private static final long serialVersionUID = 1L;

  /**
   * Constructor method.
   */
  public StandardNewtonRaphsonCoupled() {
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  /**
   * Constructor method.
   * 
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   */
  public StandardNewtonRaphsonCoupled(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    loadFactorMultiplier = 1.0;
  }
  
  @Override
  public void execute() throws Exception {
    
    this.updateNewNodes();

    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    
    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add2(getConstantLoad(), 0);

    f = new IVector(r.getSize());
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
   * Update the equation values of the new nodes
   */
  private void updateNewNodes() {
    if (((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isDetectedLocalization() 
        && ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isConvertIntegrationPoint() 
        || ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isRefined()) {
      int numberOfNewEquations = 0;
      int eqValue = this.assembler.getSizeOfXu();
      Iterator<Node> nodeIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).getNewNodesList().iterator();
      while (nodeIterator.hasNext()) {
        Node node = (Node) nodeIterator.next();
        IntPointValues equations = new IntPointValues();
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          eqValue ++;
          equations.addPointValue(eqValue);
          numberOfNewEquations ++;
        }
        node.setNodeValues(Node.EQUATIONS, equations);
      }
      
      this.resizeVectors(numberOfNewEquations);
      
      if (this.assembler instanceof CoupledSmoothedMeshfreeFemAssemblerSparse) {
        ((CoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDs();
      }
    }
  }
  
  /**
   * Resize the vectors due the new nodes
   */
  private void resizeVectors(int numberOfNewEquations) {
    this.assembler.setSizeOfX(this.assembler.getSizeOfX() + numberOfNewEquations);
    this.assembler.setSizeOfXu(this.assembler.getSizeOfXu() + numberOfNewEquations);
    if (this.assembler instanceof CoupledSmoothedMeshfreeFemAssemblerSparse) {
      ((CoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).getFemAssembler().setSizeOfX(this.assembler.getSizeOfX());
      ((CoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).getFemAssembler().setSizeOfXu(this.assembler.getSizeOfXu());
    } else {
      ((CoupledSmoothedMeshfreeFemAssembler) this.assembler).getFemAssembler().setSizeOfX(this.assembler.getSizeOfX());
      ((CoupledSmoothedMeshfreeFemAssembler) this.assembler).getFemAssembler().setSizeOfXu(this.assembler.getSizeOfXu());
    }    
    IVector currentP = this.getProportionalLoad();
    IVector newP = new IVector(this.assembler.getSizeOfXu());
    newP.add2(currentP, 0);
    this.setProportionalLoad(newP);
  }
  
}
