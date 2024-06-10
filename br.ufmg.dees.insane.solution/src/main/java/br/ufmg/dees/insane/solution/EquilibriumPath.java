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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

/**
 * A class defining an Equilibrium Path.
 * 
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca
 * @since March 2005, last modified September 2007
 */
public abstract class EquilibriumPath extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;
  private int numMaxSteps;
  private int currentStep;

  /**
   * The constructor method.
   */
  public EquilibriumPath() {
  }

  /**
   * Returns the current step.
   * 
   * @return The current step.
   */
  public int getCurrentStep() {
    return currentStep;
  }

  /**
   * Returns the numMaxSteps.
   * 
   * @return the numMaxSteps
   */
  public int getNumMaxSteps() {
    return numMaxSteps;
  }

  /**
   * Sets the maximum number of steps.
   * 
   * @param numMs the maximum number of steps
   */
  public void setNumMaxSteps(int numMs) {
    numMaxSteps = numMs;
  }

  @Override
  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    //this.notifyObservers(this);
    this.notifyObservers(arg);
  }

  /**
   * Sets CurrentStep.
   * 
   * @param cStep the currentStep to set
   */
  public void setCurrentStep(int cStep) {
    this.currentStep = cStep;
  }

  /**
   * Returns the list of valid equilibrium types.
   * @return the list of valid equilibrium types.
   */
  public static ArrayList<String> getValidEquilibriumTypesFromInsane() {
    ArrayList<String> eqTypesId = new ArrayList<>();
    eqTypesId.add("Tangent");
    eqTypesId.add("Secant");
    eqTypesId.add("Elastic");
    return eqTypesId;
  }

  /**
   * Returns the valid equilibrium type associated to the specified label.
   * @param label the label associated to the valid equilibrium type.
   * @return the valid equilibrium type associated to the specified label
   */
  public static int getEquilibriumType(String label) {
    int eqType = 1;
    if (label.equals("Tangent")) {
      eqType = 1;
    }
    if (label.equals("Secant")) {
      eqType = 2;
    }
    if (label.equals("Elastic")) {
      eqType = 3;
    }
    return eqType;
  }
  
  public String getOutputFileIdentifier() {
    return "-STEP-";
  }
  
  public int getOutputSeqNumber() {
    return this.getCurrentStep();
  }

}