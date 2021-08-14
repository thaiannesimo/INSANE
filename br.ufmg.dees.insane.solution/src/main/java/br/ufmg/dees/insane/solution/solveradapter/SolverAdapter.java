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

package br.ufmg.dees.insane.solution.solveradapter;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

/**
 * A class defining a solution form for Newton Raphson Scheme.
 * @author Samuel Silva Penna
 * @since August 2012
 */
public abstract class SolverAdapter {

  private Assembler assembler;
  private SolverType solverType;

  /**
   * Evaluates and returns the xp vector.
   * @param c The current equation system matrix.
   * @param p The vector p.
   * @return The xp vector.
   */
  public abstract IVector getXp(IMatrix c, IVector p);

  /**
   * Evaluates and returns the dxq vector.
   * @param c The current equation system matrix.
   * @param q The current vector q.
   * @return The dxq vector.
   */
  public abstract IVector getXq(IMatrix c, IVector q);

  /**
   * Initializes the solver adaptor variables.
   */
  public void initIterationSolverVariables() {
  }

  /**
   * Assigns and updates the solver adaptor variables.
   * @param lambda The control variable.
   */
  public void assignAndUpdateSolverVariables(double lambda) {
  }

  /**
   * Updates the solver adaptor variables for new active nodes in the model.
   * @param factor A double.
   * @return A boolean indicating if new nodes were activated.
   */
  public boolean updateAssemblerForNewNodes(double factor) {
    return false;
  }

  /**
   * Returns the assembler.
   * @return the assembler
   **/
  public Assembler getAssembler() {
    return assembler;
  }

  /**
   * Sets the assembler.
   * @param assembler the assembler to set
   **/
  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
  }
  
  /**Sets the Solver Type.
   * @param solverType an instance of SolverType
   */
  public void setSolverType(SolverType solverType) {
    this.solverType = solverType;
  }

  /**Gets the Solver Type.
   * @return an instance of SolverType
   */
  public SolverType getSolverType() {
    return this.solverType;
  }

  /**
   * Evaluates and returns both xp and xq vectors when solving simultaneously for 2 right hand sides by using <b>libFlame</b>.
   * The caller method knows this beforehand. <b>-rps</b>
   * @param c The current equation system matrix.
   * @param p The vector p.
   * @param q The vector q.
   * @return The xpxq vector (xp | xq).
   */
  public abstract IVector getXpXq(IMatrix c, IVector p, IVector q);
  
}