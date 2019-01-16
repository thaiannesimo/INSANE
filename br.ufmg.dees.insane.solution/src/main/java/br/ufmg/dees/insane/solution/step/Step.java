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
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * A class defining a Step.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Silva Penna
 * @since March 2005, modified august 2012
 */
public interface Step {

  /**
   * Returns Xp.
   * @return Xp
   */
  public IVector getXp();

  /**
   * Returns X.
   * @return X
   */
  public IVector getX();

  /**
   * Returns current iteration.
   * @return current iteration.
   */
  public int getCurrentIteration();

  /**
   * Returns num max iterations.
   * @return num max iterations
   */
  public int getNumMaxIterations();

  /**
   * Sets num max iterations.
   * @param numMi num max iterations
   */
  public void setNumMaxIterations(int numMi);

  /**
   * Returns unbalanced X.
   * @return unbalanced X
   * @throws Exception An Exception can be thrown
   */
  public IVector getXq() throws Exception;

  /**
   * Assigns step state.
   * @param lambda lambda
   */
  public void assignStepState(double lambda);

  /**
   * Returns convergence.
   * @return convergence
   */
  public boolean getConvergence();

  /**
   * Sets convergence.
   */
  public void setConvergence();

  /**
   * Returns tolerance.
   * @return tolerance
   */
  public double getTolerance();

  /**
   * Returns current error.
   * @return current error
   */
  public double getCurrentError();
  
  /**
   * Returns the load combination
   */
  public LoadCombination getLoadCombination();

  /**
   * Sets tolerance.
   * @param tol tolerance
   */
  public void setTolerance(double tol);

  /**
   * Executes the step.
   * @throws Exception An Exception can be thrown
   */
  public void execute() throws Exception;
  
  
  /**
   * Sets the load combination
   * @param loadCombination the load combination
   */
  public void setLoadCombination(LoadCombination loadCombination);

  /**
   * Sets iterative strategy.
   * @param itestr iterative strategy
   */
  public void setIterativeStrategy(IterativeStrategy itestr);

  /**
   * Returns iterative strategy.
   * @return iterative strategy
   */
  public IterativeStrategy getIterativeStrategy();

  /**
   * Sets assembler.
   * @param ass assembler
   */
  public void setAssembler(Assembler ass);
  
  /**
   * Sets assembler without passing through all the init process.
   * This method is intended to be used when there are more than one solution objects
   * @param ass assembler
   */
  public void setAssemblerWithoutInit(Assembler ass);

  /**
   * Returns assembler.
   * @return assembler
   */
  public Assembler getAssembler();

  /**
   * Returns proportional load.
   * @return proportional load.
   * @throws Exception An Exception can be thrown
   */
  public IVector getProportionalLoad() throws Exception;

  /**
   * Returns constant load.
   * @return constant load.
   * @throws Exception An Exception can be thrown
   */
  public IVector getConstantLoad() throws Exception;

  /**
   * Returns label.
   * @return label
   */
  public int getLabel();

  /**
   * Returns Load Factor.
   * @return Load Factor
   */
  public abstract double getLoadFactorTotal();

  /**
   * Sets load factor total.
   * @param totalLoadFactor load factor total
   */
  public abstract void setLoadFactorTotal(double totalLoadFactor);

  /**
   * Returns Linear Equation System.
   * @return Linear Equation System
   */
  public LinearEquationSystems getLes();

  /**
   * Sets label.
   * @param lb the label of the step
   */
  public void setLabel(int lb);

  /**
   * Returns the convType.
   * @return the convType
   */
  public byte getConvType();

  /**
   * Returns the EquilibriumType.
   * @return the EquilibriumType
   */
  public byte getEquilibriumType();

  /**
   * Sets convType.
   * @param convType The convType to set
   */
  public void setConvType(byte convType);

  /**
   * Sets the EquilibriumType.
   * @param eqlType The EquilibriumType to set
   */
  public void setEquilibriumType(byte eqlType);

  /**
   * Returns the initialLoadFactor.
   * @return the initialLoadFactor
   */
  public double getInitialLoadFactor();

  /**
   * Sets the initialLoadFactor.
   * @param initialLoadFactor The initialLoadFactor to set
   */
  public void setInitialLoadFactor(double initialLoadFactor);

  /**
   * Adds an observer.
   * @param arg0 the observer to add
   */
  public abstract void addObserver(Observer arg0);

  /**
   * Updates this Step.
   */
  public abstract void update();

  /**
   * Sets ProportionalLoad.
   * @param proportionalLoad the proportionalLoad to set
   */
  public void setProportionalLoad(IVector proportionalLoad);

  /**
   * Sets ConstantLoad.
   * @param constantLoad the constantLoad to set
   */
  public void setConstantLoad(IVector constantLoad);

  /**
   * Returns the dxp.
   * @return the dxp
   */
  public IVector getDxp();

  /**
   * Returns the dxq.
   * @return the dxq
   */
  public IVector getDxq();

  /**
   * Returns the cuu.
   * @return the cuu
   */
  public IMatrix getCuu();

  /**
   * Returns the dx.
   * @return the dx
   */
  public IVector getDx();

  /**
   * Returns the ToleranceControl.
   * @return the ToleranceControl
   */
  public ToleranceControl getToleranceControl();

  /**
   * Sets the ToleranceControl.
   * @param tolCtrl ToleranceControl
   */
  public void setToleranceControl(ToleranceControl tolCtrl);

  /**
   * Returns solverAdapter.
   * @return solverAdapter
   */
  public SolverAdapter getSolverAdapter();

  /**
   * Sets solverAdapter.
   * @param sA solver Adapter
   */
  public void setSolverAdapter(SolverAdapter sA);

  /**
   * Gets the load factor multiplier for the first load step.
   * @return the loadFactorMultiplier the load factor multiplier for the first load step.
   */
  public double getLoadFactorMultiplier();

  /**
   * Sets the load factor multiplier for the first load step. This helps skipping the linear elastic range when the load
   * factor is tiny. Thus, the analysis would start near the transition to the nonlinear range. The user must assure the
   * next load step starts undamaged.
   * @param loadFactorMultiplier the load factor multiplier to set.
   */
  public void setLoadFactorMultiplier(double loadFactorMultiplier);
  
  /**
   * Resets the main variables to their default values.
   */
  public void resetStep();
}
