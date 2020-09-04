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

import java.util.Observer;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

/**
 * A class defining a Step.
 * 
 * @author Jamile Fuina, Roque Pitangueira, Samuel Silva Penna
 * @since March 2005, modified august 2012
 */
public interface Step {

  /**
   * Returns Xp.
   * 
   * @return Xp
   */
  public IVector getXP();

  /**
   * Returns X.
   * 
   * @return X
   */
  public IVector getX();

  /**
   * Returns current iteration.
   * 
   * @return current iteration.
   */
  public int getCurrentIteration();

  /**
   * Returns num max iterations.
   * 
   * @return num max iterations
   */
  public int getNumMaxIterations();

  /**
   * Sets num max iterations.
   * 
   * @param numMI num max iterations
   */
  public void setNumMaxIterations(int numMI);

  /**
   * Returns unbalanced X.
   * 
   * @return unbalanced X
   * @throws Exception An Exception can be thrown
   */
  public IVector getXQ() throws Exception;

  /**
   * Assigns step state.
   * 
   * @param lambda lambda
   */
  public void assignStepState(double lambda);

  /**
   * Returns convergence.
   * 
   * @return convergence
   */
  public boolean getConvergence();

  /**
   * Sets convergence.
   */
  public void setConvergence();

  /**
   * Returns tolerance.
   * 
   * @return tolerance
   */
  public double getTolerance();

  /**
   * Returns current error.
   * 
   * @return current error
   */
  public double getCurrentError();

  /**
   * Sets tolerance.
   * 
   * @param tol tolerance
   */
  public void setTolerance(double tol);

  /**
   * Executes the step.
   * 
   * @throws Exception An Exception can be thrown
   */
  public void execute() throws Exception;

  /**
   * Sets iterative strategy.
   * 
   * @param itestr iterative strategy
   */
  public void setIterativeStrategy(IterativeStrategy itestr);

  /**
   * Returns iterative strategy.
   * 
   * @return iterative strategy
   */
  public IterativeStrategy getIterativeStrategy();

  /**
   * Sets assembler.
   * 
   * @param ass assembler
   */
  public void setAssembler(Assembler ass);

  /**
   * Returns assembler.
   * 
   * @return assembler
   */
  public Assembler getAssembler();

  /**
   * Returns proportional load.
   * 
   * @return proportional load.
   * @throws Exception An Exception can be thrown
   */
  public IVector getProportionalLoad() throws Exception;

  /**
   * Returns constant load.
   * 
   * @return constant load.
   * @throws Exception An Exception can be thrown
   */
  public IVector getConstantLoad() throws Exception;

  /**
   * Returns label.
   * 
   * @return label
   */
  public int getLabel();

  /**
   * @return Load Factor
   */
  public abstract double getLoadFactorTotal();

  /**
   * Sets load factor total.
   * 
   * @param totalLoadFactor load factor total
   */
  public abstract void setLoadFactorTotal(double totalLoadFactor);

  /**
   * Returns Linear Equation System.
   * 
   * @return Linear Equation System
   */
  public LinearEquationSystems getLES();

  /**
   * @param lb the label of the step
   */
  public void setLabel(int lb);

  /**
   * @return Returns the convType.
   */
  public byte getConvType();

  /**
   * @return Returns the convType.
   */
  public byte getEquilibriumType();

  /**
   * @param convType The convType to set.
   */
  public void setConvType(byte convType);

  /**
   * @param eqlType The convType to set.
   */
  public void setEquilibriumType(byte eqlType);

  /**
   * @return Returns the initialLoadFactor.
   */
  public double getInitialLoadFactor();

  /**
   * @param initialLoadFactor The initialLoadFactor to set.
   */
  public void setInitialLoadFactor(double initialLoadFactor);

  /**
   * Adds an observer.
   * 
   * @param arg0 the observer to add
   */
  public abstract void addObserver(Observer arg0);

  /**
   * Updates this Step.
   */
  public abstract void update();

  /**
   * @param proportionalLoad the proportionalLoad to set
   */
  public void setProportionalLoad(IVector proportionalLoad);

  /**
   * @param constantLoad the constantLoad to set
   */
  public void setConstantLoad(IVector constantLoad);

  /**
   * @return the dxp
   */
  public IVector getDxp();

  /**
   * @return the dxq
   */
  public IVector getDxq();

  /**
   * @return the cuu
   */
  public IMatrix getCuu();

  /**
   * @return the dx
   */
  public IVector getDx();

  /**
   * @return the ToleranceControl.
   */
  public ToleranceControl getToleranceControl();

  /**
   * @param tolCtrl ToleranceControl.
   */
  public void setToleranceControl(ToleranceControl tolCtrl);

  /**
   * @return solverAdapter.
   */
  public SolverAdapter getSolverAdapter();

  /**
   * @param sA solver Adapter.
   */
  public void setSolverAdapter(SolverAdapter sA);

  /**
   * Gets the load factor multiplier for the first load step.
   * 
   * @return the loadFactorMultiplier the load factor multiplier for the first
   *         load step.
   */
  public double getLoadFactorMultiplier();

  /**
   * Sets the load factor multiplier for the first load step. This helps
   * skipping the linear elastic range when the load factor is tiny. Thus, the
   * analysis would start near the transition to the nonlinear range. The user
   * must assure the next load step starts undamged.
   * 
   * @param loadFactorMultiplier the load factor multiplier to set.
   */
  public void setLoadFactorMultiplier(double loadFactorMultiplier);
  
  /**
   * Gets the condition number at the end of the step
   * 
   * @return the Cuu condition number
   * 
   */
  public double getConditionNumber();

  /**
   * Sets the value of condition number of Cuu, at the end of the step
   * 
   * @param cN value of condition number.
   */
  public void setConditionNumber(double cN);
}
