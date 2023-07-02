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

import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.solution.iterativestrategy.ArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.Iterator;

/**
 * A class defining a Standard Newton-Raphson.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified August 2012
 */
public class StandardNewtonRaphsonBem extends StandardNewtonRaphson {

  private static final long serialVersionUID = 1L;
  
  /** Temporary. For timing tests. */
  private boolean print = false;

  /** Temporary. For timing tests. */
  private long startingTime;
  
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
  //print = true;

    BemModel bm = (BemModel) assembler.getModel();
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
//      if (j != 0 && j % 100 == 0) {System.out.print(j+"\n");}
//      if (j % 1 == 0) {System.out.print(".");}
//      if (j == 10) {
//        System.in.read();
//        System.out.print("iter " + j);
//        }
      
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      
      startTimer("assembler.getIncrementalCuu()");
      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }
      endTimer();
      
      startTimer("this.getXpXq()");
      this.getXpXq();
      endTimer();
      // this.getXpAndXq();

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
      
      startTimer("this.assignStepState(lf)");
      this.assignStepState(lf);
      endTimer();
      
      startTimer("assembler.getFp()");
      this.f = assembler.getFp();
      endTimer();
      
      boolean newDiscontinuityActivationAfterUpdateAssembler = false;

      do {
        
        startTimer("solverAdapter.updateAssemblerForNewNodes(loadFactorTotal)");
        boolean updatedAssembler = false;
        if (bm.isNewCellDiscontActivated() ) {
          updatedAssembler = solverAdapter.updateAssemblerForNewNodes(loadFactorTotal);  
        }
        endTimer();

        int numberOfActivatedDiscontinuity = this.getNumberOfCellsWithActivatedDiscontinuity();
        newDiscontinuityActivationAfterUpdateAssembler = false;

        if (updatedAssembler) {
          startTimer("160 ate 164");
          this.setProportionalLoad(this.getAssembler().setProportionalLoad());
          this.setConstantLoad(this.getAssembler().setConstantLoad());
          this.setR(p.scale2(loadFactorTotal));
          this.setX(assembler.getXu());
          endTimer();
          startTimer("ifs");
          if (r.getSize() != f.getSize()) {f.setSize(r.getSize());}
          if (r.getSize() != q.getSize()) {q.setSize(r.getSize());}
          if (x.getSize() != dx.getSize()) {dx.setSize(x.getSize());}
          if (x.getSize() != dxp.getSize()) {dxp.setSize(x.getSize());}
          if (x.getSize() != dxq.getSize()) {dxq.setSize(x.getSize());}
          endTimer();
          if (is instanceof ArcLengthControl) {
            if (((ArcLengthControl) is).getIncX().getSize() != x.getSize()) {
              ((ArcLengthControl) is).getIncX().setSize(x.getSize());
            }
            if (((ArcLengthControl) is).getStepIncX().getSize() != x.getSize()) {
              ((ArcLengthControl) is).getStepIncX().setSize(x.getSize());
            }
          }
          startTimer("assembler.getFp()");
          this.f = assembler.getFp();
          endTimer();
          startTimer("numberOfActivatedDiscontinuity < this.getNumberOfCellsWithActivatedDiscontinuity()");
          if (numberOfActivatedDiscontinuity < this.getNumberOfCellsWithActivatedDiscontinuity()) {
            newDiscontinuityActivationAfterUpdateAssembler = true;
          }
          endTimer();
        }
      } while (newDiscontinuityActivationAfterUpdateAssembler);
      startTimer("q.sub(r, this.f)");
      q.sub(r, this.f);
      endTimer();
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
     
      if (!convResult) {
        if (tempCount == 1000) { // == 100
          tempCount = 0;
          System.out.println(" Step " + stepCount + " not converged after " + currentIteration + " iterations; Error = " + currentError 
              + "\n Load factor incr = " + (this.loadFactorTotal - this.initialLoadFactor)
              + ";  Total load factor = " + this.loadFactorTotal + ";");
        }
        currentIteration++;
        tempCount++;
      } else {
        System.out.println(" Step " + stepCount + " converged after " + currentIteration + " iterations; Error = " + currentError 
            + "\n Load factor incr = " + (this.loadFactorTotal - this.initialLoadFactor)
            + ";  Total load factor = " + this.loadFactorTotal + ";");
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        return;
      }
    }
  }
    
  /**
   * Get the number of cells with activated discontinuity in the model.
   * @return An int
   */
  public int getNumberOfCellsWithActivatedDiscontinuity() {
    BemModel bm = (BemModel) assembler.getModel();
    int numActivatedDisc = 0;

//    for (Iterator<Element> el = this.getAssembler().getModel().getElementsList().iterator(); el.hasNext();) {
//      BemElement element = (BemElement) el.next();
//      if (element instanceof Bem3dCellWithEmbeddedDiscont 
//          && ((BemDegenerationForCsda) element.getDegenerations().get(0)).getDiscontActiveStatus()) {
//        numActivatedDisc++;
//      }
//    }

    for (int i = 0; i < bm.getCellsList().size(); i++) {
      BemElement element = (BemElement) bm.getCellsList().get(i);
      if (element instanceof Bem3dCellWithEmbeddedDiscont 
          && ((BemDegenerationForCsda) element.getDegenerations().get(0)).getDiscontActiveStatus()) {
        numActivatedDisc++;
      }
    }
    return numActivatedDisc;
  }

  /**
   * Start timer (and print a heading if variable print is true).
   * @param s A string containing the header to be printed.
   */
  public void startTimer(String s) {
    startingTime = System.currentTimeMillis();
    if (print) {
      System.out.print(s);
      System.out.flush();
    }
  }

  /**
   * End timer (and print the time spent (difference) if variable print is true).
   */
  public void endTimer() {
    long end = System.currentTimeMillis();
    float seconds = (end - startingTime) / 1000F;
    if (print) {
      // System.out.print(" [" + Float.toString(seconds) + " seconds]\n");
      System.out.print(" [" + String.valueOf(seconds) + " seconds]\n");
      System.out.flush();
    }
  }
  
  @Override
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);
    
//    if (print) {
//    
//      if (currentIteration % 1 == 0) {
//        System.out.println("                 q                      r             iter=" + currentIteration);
//        for (int i = 0; i < q.getSize(); i++) {
//          System.out.format("  %25.19f  %25.19f\n", q.getElement(i), r.getElement(i));
//        }
//        System.out.println();
//        
//        System.out.println("                dx                     x             iter=" + currentIteration);
//        for (int i = 0; i < dx.getSize(); i++) {
//          System.out.format("  %25.19f  %25.19f\n", dx.getElement(i), x.getElement(i));
//        }
//        System.out.println();
//      }
//
//    }
    
    
    if (convType == FORCE) {
      convResult = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
  }

}