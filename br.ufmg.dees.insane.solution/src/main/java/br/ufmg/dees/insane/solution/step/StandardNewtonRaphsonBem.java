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

import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.solution.iterativestrategy.ArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class defining a Standard Newton-Raphson.
 * 
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified August 2012
 */
public class StandardNewtonRaphsonBem extends StandardNewtonRaphson {

  private static final long serialVersionUID = 1L;

  /**
   * Constructor method.
   */
  public StandardNewtonRaphsonBem() {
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
  public StandardNewtonRaphsonBem(int numMaxIterations, double tolerance, byte convType) {
    super(numMaxIterations, tolerance, convType);
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    loadFactorMultiplier = 1.0;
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
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    currentIteration = 1;
    
    if (solverAdapter.updateAssemblerForNewNodes(loadFactorTotal)) {
      this.setProportionalLoad(this.getAssembler().setProportionalLoad());
      this.setConstantLoad(this.getAssembler().setConstantLoad());
      this.setR(p.scale2(loadFactorTotal));
      this.setX(assembler.getXu());
      if (r.getSize() != f.getSize()) {
        f.setSize(r.getSize());
      }
      if (r.getSize() != q.getSize()) {
        q.setSize(r.getSize());
      }
      if (x.getSize() != dx.getSize()) {
        dx.setSize(x.getSize());
      }
      if (x.getSize() != dxp.getSize()) {
        dxp.setSize(x.getSize());
      }
      if (x.getSize() != dxq.getSize()) {
        dxq.setSize(x.getSize());
      }
      if (is instanceof ArcLengthControl) {
        if (((ArcLengthControl) is).getIncX().getSize() != x.getSize()) {
          ((ArcLengthControl) is).getIncX().setSize(x.getSize());
        }
        if (((ArcLengthControl) is).getStepIncX().getSize() != x.getSize()) {
          ((ArcLengthControl) is).getStepIncX().setSize(x.getSize());
        }
      }
      
    }
    
    for (int j = 0; j < numMaxIterations; j++) {
      
      System.out.print(".");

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

      this.getXPXQ();
      // this.getXPandXQ();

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

//      if (solverAdapter.updateAssemblerForNewNodes(loadFactorTotal) ||
//          solverAdapter.updateAssemblerForNewNodesInTheCell(loadFactorTotal)) {
//        this.setProportionalLoad(this.getAssembler().setProportionalLoad());
//        this.setConstantLoad(this.getAssembler().setConstantLoad());
//        this.setR(p.scale2(loadFactorTotal));
//        this.setX(assembler.getXu());
//        if (r.getSize() != f.getSize()) {
//          f.setSize(r.getSize());
//        }
//        if (r.getSize() != q.getSize()) {
//          q.setSize(r.getSize());
//        }
//        if (x.getSize() != dx.getSize()) {
//          dx.setSize(x.getSize());
//        }
//        if (x.getSize() != dxp.getSize()) {
//          dxp.setSize(x.getSize());
//        }
//        if (x.getSize() != dxq.getSize()) {
//          dxq.setSize(x.getSize());
//        }
//        if (is instanceof ArcLengthControl) {
//          if (((ArcLengthControl) is).getIncX().getSize() != x.getSize()) {
//            ((ArcLengthControl) is).getIncX().setSize(x.getSize());
//          }
//          if (((ArcLengthControl) is).getStepIncX().getSize() != x.getSize()) {
//            ((ArcLengthControl) is).getStepIncX().setSize(x.getSize());
//          }
//        }
//        
//        this.f = assembler.getFp();
//        
//        if (solverAdapter.updateAssemblerForNewNodesInTheCell(loadFactorTotal)) {
//          this.setProportionalLoad(this.getAssembler().setProportionalLoad());
//          this.setConstantLoad(this.getAssembler().setConstantLoad());
//          this.setR(p.scale2(loadFactorTotal));
//          this.setX(assembler.getXu());
//          if (r.getSize() != f.getSize()) {
//            f.setSize(r.getSize());
//          }
//          if (r.getSize() != q.getSize()) {
//            q.setSize(r.getSize());
//          }
//          if (x.getSize() != dx.getSize()) {
//            dx.setSize(x.getSize());
//          }
//          if (x.getSize() != dxp.getSize()) {
//            dxp.setSize(x.getSize());
//          }
//          if (x.getSize() != dxq.getSize()) {
//            dxq.setSize(x.getSize());
//          }
//          if (is instanceof ArcLengthControl) {
//            if (((ArcLengthControl) is).getIncX().getSize() != x.getSize()) {
//              ((ArcLengthControl) is).getIncX().setSize(x.getSize());
//            }
//            if (((ArcLengthControl) is).getStepIncX().getSize() != x.getSize()) {
//              ((ArcLengthControl) is).getStepIncX().setSize(x.getSize());
//            }
//          }
//          
//          this.f = assembler.getFp();
//          
//        }
//        
//      }
      
      if (solverAdapter.updateAssemblerForNewNodesInTheCell(loadFactorTotal)) {
        this.setProportionalLoad(this.getAssembler().setProportionalLoad());
        this.setConstantLoad(this.getAssembler().setConstantLoad());
        this.setR(p.scale2(loadFactorTotal));
        this.setX(assembler.getXu());
        if (r.getSize() != f.getSize()) {
          f.setSize(r.getSize());
        }
        if (r.getSize() != q.getSize()) {
          q.setSize(r.getSize());
        }
        if (x.getSize() != dx.getSize()) {
          dx.setSize(x.getSize());
        }
        if (x.getSize() != dxp.getSize()) {
          dxp.setSize(x.getSize());
        }
        if (x.getSize() != dxq.getSize()) {
          dxq.setSize(x.getSize());
        }
        if (is instanceof ArcLengthControl) {
          if (((ArcLengthControl) is).getIncX().getSize() != x.getSize()) {
            ((ArcLengthControl) is).getIncX().setSize(x.getSize());
          }
          if (((ArcLengthControl) is).getStepIncX().getSize() != x.getSize()) {
            ((ArcLengthControl) is).getStepIncX().setSize(x.getSize());
          }
        }
        
        this.f = assembler.getFp();
        
      }

      //----------------------------------------------------------------------------------------------------- modified by tiago
      
      q.sub(r, this.f);

      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      
      if (!convResult) {
        if (tempCount == 50) {
          tempCount = 0;
          System.out.println("\nStep = " + stepCount + "; Iter. = " 
              + currentIteration + "; Error = " + currentError);
        }
        currentIteration++;
        tempCount++;
      } else {
        System.out.println("\nStep " + stepCount + " converged after " + currentIteration + " iter."
            + "\nLoad factor incr = " + (this.loadFactorTotal - this.initialLoadFactor) 
            + "\nTotal load factor = " + this.loadFactorTotal + "\n");
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        return;
      }
    }
  }

}
