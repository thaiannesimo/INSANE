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

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.HeatTransfer;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public abstract class TimeDependentHeatTransfer extends EquilibriumPath {

  protected static final long serialVersionUID = 1L;

  /** The assembler for this solution. */
  private Assembler assembler;

  
  /** The current load combination. */
  private LoadCombination loadCombination;

  /** The current state variable BC combination. */
  private StateVariableBoundaryConditionCombination stateVarBcCombination;  

  /**
   * Get the combination of values prescribed on the state variables
   * @return
   */
  public StateVariableBoundaryConditionCombination getStateVarBcCombination() {
    return stateVarBcCombination;
  }

  /**
   * Set the combination of values prescribed on the state variables
   * @param stateVarBcCombination
   */
  public void setStateVarBcCombination(StateVariableBoundaryConditionCombination stateVarBcCombination) {
    this.stateVarBcCombination = stateVarBcCombination;
  }
  

  @Override
  public Assembler getAssembler() {
    return assembler;
  }

  @Override
  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
    assembler.init();
  }

  @Override
  public void setAssemblerWithoutInit(Assembler assembler) {
    this.assembler = assembler;
  }
  
  
  
  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
    this.loadCombination = loadCombination;
  }
  

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof HeatTransfer) {
      return true;
    }
    return false;
  }

  
}