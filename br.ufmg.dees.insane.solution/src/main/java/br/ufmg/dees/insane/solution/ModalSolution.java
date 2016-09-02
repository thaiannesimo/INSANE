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

import br.ufmg.dees.insane.util.eigenvaluesolver.EigenvalueSolver;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * An interface defining a modal solution.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since October 2007
 */
public interface ModalSolution {

  /**
   * Returns the modal solver.
   * 
   * @return the modalSolver
   */
  public EigenvalueSolver getModalSolver();

  /**
   * Sets the modal solver.
   * 
   * @param modalSolver the modalSolver to set
   */
  public void setModalSolver(EigenvalueSolver modalSolver);

  /**
   * Returns the natural frequencies.
   * 
   * @return the naturalFrequencies
   */
  public IVector getNaturalFrequencies();

  /**
   * Returns the number of modes.
   * 
   * @return the numberOfModes
   */
  public int getNumberOfModes();

  /**
   * Sets the number of modes.
   * 
   * @param numberOfModes the numberOfModes to set
   */
  public void setNumberOfModes(int numberOfModes);

  /**
   * Returns the precision.
   * 
   * @return the precision
   */
  public double getPrecision();

  /**
   * Sets the precision.
   * 
   * @param precision the precision to set
   */
  public void setPrecision(double precision);

}
