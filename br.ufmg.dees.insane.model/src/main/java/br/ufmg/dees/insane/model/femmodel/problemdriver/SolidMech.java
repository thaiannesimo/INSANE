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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import java.io.Serializable;

/**
 * Class representing a solid mech problem driver.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007
 */
public abstract class SolidMech extends ProblemDriver implements Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getStateVariableLabel() {
    return "Displacements";
  }

  @Override
  public String getDerivedStateVariableLabel() {
    return "Velocities";
  }

  @Override
  public String getSecondDerivedStateVariableLabel() {
    return "Accelerations";
  }

  @Override
  public String getDualVariableLabel() {
    return "Force";
  }

  @Override
  public String getUnknownDualVariableLabel() {
    return "Reactions";
  }

  @Override
  public String getInternalVariableLabel() {
    return "GeneralizedStrains";
  }

  @Override
  public String getInternalDualVariableLabel() {
    return "GeneralizedStresses";
  }

  @Override
  public String getMpInternalVariableLabel() {
    return "Strain";
  }

  @Override
  public String getMpInternalDualVariableLabel() {
    return "Stress";
  }

  @Override
  public String getCoefficientALabel() {
    return "Mass";
  }

  @Override
  public String getCoefficientBLabel() {
    return "Damping";
  }

  @Override
  public String getCoefficientCLabel() {
    return "Stiffness";
  }
  
  @Override
  public String getNodalVectorLabel() {
    return "NodalVector";
  }

}