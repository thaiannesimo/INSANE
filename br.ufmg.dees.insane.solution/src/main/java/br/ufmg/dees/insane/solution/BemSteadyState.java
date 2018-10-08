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

package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

/**
 * A class representing a Linear Solver.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since October 2012.
 */
public class BemSteadyState extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private final LinearEquationSystems sel = new LinearEquationSystems();
  private BemAssembler assembler;
  private LoadCombination loadCombination;
  private int solverType;

  @Override
  public void execute() throws Exception {

    if (assembler.getSizeOfXu() != 0) {

      assembler.addLoading(loadCombination);

      sel.setBVector(getCupXp().add2(assembler.getNu()));
      sel.setAMatrix(assembler.getCuu());

      solve();

      assembler.setXu(sel.getXVector());

      assembler.evaluateVariables(1.0, 1.0);
      assembler.update();

    }

  }

  /**
   * Returns the Cup*Xp of the assembler.
   * @return The Cup*Xp of the assembler.
   * @throws Exception Exception
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = assembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, assembler.getXp());
    return (fed);
  }

  /** Solves linear system using the chosen solver. */
  private void solve() {

    switch (solverType) {
      case 1:
        sel.choleskySolver(sel.getAMatrix(), sel.getBVector());
        break;
      case 2:
        sel.croutSolver(sel.getAMatrix(), sel.getBVector());
        break;
      case 3:
        sel.preconditionedConjugateGradientsSolver(sel.getAMatrix(), sel.getBVector());
        break;
      case 4:
        sel.babuskaSolverWithPccgDiag(sel.getAMatrix(), sel.getBVector());
        break;
      default:
        sel.croutSolver();
        break;
    }

  }

  @Override
  public void setAssembler(Assembler asb) {
    assembler = (BemAssembler) asb;
    asb.init();
  }
  
  @Override
  public void setAssemblerWithoutInit(Assembler asb) {
    assembler = (BemAssembler) asb;
  }

  @Override
  public Assembler getAssembler() {
    return assembler;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof BemAnalysisModel) {
      return true;
    }
    return false;
  }

  /**
   * Returns SolverType.
   * @return SolverType
   **/
  public int getSolverType() {
    return solverType;
  }

  /**
   * Sets SolverType.
   * @param solverType SolverType
   **/
  public void setSolverType(int solverType) {
    this.solverType = solverType;
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination lc) {
    getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    loadCombination = lc;
  }

  /**
   * update method.
   * @param o o
   * @param arg arg
   */
  public void update(Observable o, Object arg) {
    hasChanged();
    setChanged();
    this.notifyObservers(this);
  }

  @Override
  public void addObserver(Observer arg0) {
    super.addObserver(arg0);
  }

  @Override
  public ValueCombination getRestraintCombination() {
    return null;
  }

  @Override
  public void setRestraintCombination(ValueCombination rc) {
  }
  
  public String getOutputFileIdentifier() {
    return "-LOAD_COMBINATION-";
  }
  
  public int getOutputSeqNumber() {
    return ((this.getAssembler().getModel().getLoadCombinationsList()
        .indexOf(this.loadCombination)) + 1);
  }


  

}