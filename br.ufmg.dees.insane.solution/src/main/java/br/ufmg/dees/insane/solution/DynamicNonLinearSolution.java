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

/**
 * An interface defining a modal solution.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since July 2008
 */
public interface DynamicNonLinearSolution {

  public static final String STANDARD_NEWTON_RAPHSON = "StandardNewtonRaphson";
  public static final String MODIFIED_NEWTON_RAPHSON = "ModifiedNewtonRaphson";

  public static final byte FORCE = 1;
  public static final byte DISPLACEMENT = 2;
  public static final byte BOTH = 3;

  /**
   * Returns the iterationMethod.
   * @return the iterationMethod
   */
  public String getIterationMethod();

  /**
   * Sets the iterationMethod.
   * @param iterationMethod the iterationMethod to set
   */
  public void setIterationMethod(String iterationMethod);

  /**
   * Returns the tolerance.
   * @return the tolerance
   */
  public double getTolerance();

  /**
   * Sets the tolerance.
   * @param tolerance the tolerance to set
   */
  public void setTolerance(double tolerance);

  /**
   * Returns the currentIteration.
   * @return the currentIteration
   */
  public int getCurrentIteration();

  /**
   * Sets the currentIteration.
   * @param currentIteration the currentIteration to set
   */
  public void setCurrentIteration(int currentIteration);

  /**
   * Returns the numMaxIterations.
   * @return the numMaxIterations
   */
  public int getNumMaxIterations();

  /**
   * Sets the numMaxIterations.
   * @param numMaxIterations the numMaxIterations to set
   */
  public void setNumMaxIterations(int numMaxIterations);

  /**
   * Returns if convergence was reached.
   * @return if convergence was reached
   */
  public boolean getConvergence();

  /**
   * Returns last iteration error.
   * @return last iteration error
   */
  public double getError();

  /**
   * Returns the convType.
   * @return the convType
   */
  public byte getConvType();

  /**
   * Sets the convType.
   * @param convType the convType to set
   */
  public void setConvType(byte convType);
  
}