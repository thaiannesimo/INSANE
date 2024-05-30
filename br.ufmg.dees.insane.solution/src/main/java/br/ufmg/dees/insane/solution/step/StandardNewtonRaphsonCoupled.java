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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.HashMap;
import java.util.Iterator;

/**
 * A class defining a Standard Newton-Raphson for coupled meshfree-fem with localization analysis.
 * @author Samir Silva Saliba
 * @since October 2020
 */
public class StandardNewtonRaphsonCoupled extends StandardNewtonRaphson {
  
  private static final long serialVersionUID = 1L;
  
  private boolean changedModel = false;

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
    
    boolean aux = false;
    for (int j = 0; j < numMaxIterations; j++) {

      if (!changedModel) {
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
      }
      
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
      
      if (this.changedModel) {
        this.adjustingConstitutiveVariables();
        this.changedModel = false;
      }

      q.sub(r, this.f);
      
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        // verify if model will be changed, but it only change one time to step
        if (!this.checkModelChange()) {
          ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).updateCoupledSmoothedModel();
        } 
        
        // update nodes' equations and resizes vectors if new nodes are added
        if (this.checkModelChange() && !aux) {
          if (this.addedNewNodesInTheModel()) {
            this.updateEquationsAndResizeVectorsDueNewNodes();
          } else if (this.assembler instanceof CoupledSmoothedMeshfreeFemAssemblerSparse) {
            ((CoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDs();
          }
          aux = true;
          currentIteration++;
          this.changedModel = true;
          this.convResult = false;
        } else {
          this.initialLoadFactor = this.loadFactorTotal;
          this.initialX = this.x;
          return;
        }
      }
    }
  }

  
  private boolean checkModelChange() {
    return ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isSubstitutionRealized() || ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isRefined();
  }
  
  private boolean addedNewNodesInTheModel() {
    return ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isConvertIntegrationPoint() || ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isRefined();
  }
  
//  public void execute() throws Exception {
//      
//    this.updateNewNodes();
//  
//    x = assembler.getXu();
//    initialX = x;
//    dx = new IVector(x.getSize());
//    dxp = new IVector(x.getSize());
//    dxq = new IVector(x.getSize());
//    
//    r = new IVector(getProportionalLoad());
//    r.scale(loadFactorTotal);
//    r.add2(getConstantLoad(), 0);
//  
//    f = new IVector(r.getSize());
//    q = new IVector(r.getSize());
//  
//    solverAdapter.setAssembler(assembler);
//    solverAdapter.setSolverType(this.solverType);
//    solverAdapter.initIterationSolverVariables();
//  
//    stepCount++;
//  
//    currentIteration = 1;
//    for (int j = 0; j < numMaxIterations; j++) {
//      
//      if (toleranceControl.isControled()) {
//        tolerance = toleranceControl.getTolerance(tolerance, j);
//      }
//      
//      if (equilibriumType == (byte) 1) {
//        this.cuu = assembler.getIncrementalCuu();
//      } else if (equilibriumType == (byte) 2) {
//        this.cuu = assembler.getTotalCuu();
//      } else if (equilibriumType == (byte) 3) {
//        this.cuu = assembler.getCuu();
//      } else {
//        this.cuu = assembler.getIncrementalCuu();
//      }
//  
//      // this.getXPXQ();
//      this.getXpAndXq();
//      
//      is.setIterationCounter(currentIteration);
//      double lf;
//      if (currentIteration == 1) {
//        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
//          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
//        } else {
//          lf = is.getPredictor();
//        }
//      } else {
//        lf = is.getCorrector();
//      }
//      
//      this.assignStepState(lf);
//  
//      this.f = assembler.getFp();
//  
//      q.sub(r, this.f);
//      
//      setConvergence();
//      this.hasChanged();
//      this.setChanged();
//      this.notifyObservers();
//      if (!convResult) {
//        currentIteration++;
//      } else {
//        this.initialLoadFactor = this.loadFactorTotal;
//        this.initialX = this.x;
//        return;
//      }
//    }
//  }
  
  
  /**
   * Update the equation values of the new nodes
   */
  private void updateEquationsAndResizeVectorsDueNewNodes() {
    if (((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isSubstitutionRealized() 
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
    
    x = this.assembler.getXu();
    initialX = x;
    
    IVector currentDx = this.getDx();
    IVector newDx = new IVector(this.assembler.getSizeOfXu());
    newDx.add2(currentDx, 0);
    this.setDx(newDx);
    
    IVector currentDxp = this.getDxp();
    IVector newDxp = new IVector(this.assembler.getSizeOfXu());
    newDxp.add2(currentDxp, 0);
    this.setDxp(newDxp);
    
    IVector currentDxq = this.getDxq();
    IVector newDxq = new IVector(this.assembler.getSizeOfXu());
    newDxq.add2(currentDxq, 0);
    this.setDxq(newDxq);
    
    IVector currentR = this.getR();
    IVector newR = new IVector(this.assembler.getSizeOfXu());
    newR.add2(currentR, 0);
    this.setR(newR);
    
    IVector currentF = this.getF();
    IVector newF = new IVector(this.assembler.getSizeOfXu());
    newF.add2(currentF, 0);
    this.setF(newF);
    
    IVector currentQ = this.getQ();
    IVector newQ = new IVector(this.assembler.getSizeOfXu());
    newQ.add2(currentQ, 0);
    this.setQ(newQ);
  }
  
  /**
   * This method adjust the constitutive variables based on larger damage between mapped and computed constitutive variables.
   */
  @SuppressWarnings("unchecked")
  private void adjustingConstitutiveVariables() {
    // Vector of string with the damage variable label    
    String[] damageKeys = {IsotropicConstitutiveModelFilter.SDAMAGE, MlfoCmFixedScPlaneStressFilter.W_1};
        
    for (IntegrationDomain intDom : ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).getIntegrationDomains()) {
      Representation rep = ((SmoothingDomain) intDom).getDg().getRepresentation();
      HashMap<Object, Object> computed = rep.getConstitutiveVariables();
      HashMap<Object, Object> mapped = rep.getMappedConstitutiveVariables();
      boolean aux = false;
      for (String damage : damageKeys) {
        if (rep.constitutiveContainsKey(damage)) {
          if ((double) mapped.get(damage) > (double) computed.get(damage)) {
            rep.setConstitutiveVariables((HashMap<Object, Object>) mapped.clone());
            mapped.clear();
          } else {
            mapped.clear();
          }
          aux = true;
          break;
        } 
        
        if (!aux){
          System.out.println("Necessary to include the damage variable for the respective constitutive model!!!");
        }
      }
    }
  }
  
}
