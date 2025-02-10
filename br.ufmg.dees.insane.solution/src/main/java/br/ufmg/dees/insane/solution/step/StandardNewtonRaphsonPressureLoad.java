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
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.assembler.GFemAssembler;

/**
 * A Standard Newton-Raphson class for nonlinear cracks problems with a pressure load within the crack. 
 * First implemented for analyzes with micromorphic media associated to GFEM.
 * @author Pamela Reges, Roque Pitangueira, Leandro Lopes
 * @since January 2025
 *
 */
public class StandardNewtonRaphsonPressureLoad extends StandardNewtonRaphson {

  private static final long serialVersionUID = 1L;
  
  protected IVector aux;
  
  protected IVector pressureLoad;

  @Override
  public void execute() throws Exception {
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    
    this.setProportionalLoad(this.getAssembler().setProportionalLoad()); //retorna ao carregamento inicial, eliminando a pressão anterior

    r = new IVector(getProportionalLoad());
    
//    System.out.println("Initial proportional load " + r);
    
    pressureLoad = new IVector(((GFemAssembler) assembler).getPressureLoad());
    
//    System.out.println("Pressure load " + pressureLoad);
    
    r.add(pressureLoad); //adds pressure load (for GFemMicromorphicMediaParametric)
   
    aux = new IVector(getProportionalLoad());
    aux.add(pressureLoad);
    
    this.setProportionalLoad(aux);
    
//    System.out.println("Proportional load " + aux);

    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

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
      
      //compute Q
      this.residue();
      
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        currentIteration = 1;
        return;
      }
    }
    
  }

}
