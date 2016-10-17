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

package br.ufmg.dees.insane.commons.view;

/**
 * A class representing the settings panel.
 * 
 * @author Samuel Penna
 * @since January 2008
 */
public class ImportSettings {

  private boolean internalVariableOn = true;
  private boolean internalDualVariableOn = true;
  private boolean extrapolatedInternalVariableOn = false;
  private boolean extrapolatedInternalDualVariableOn = false;
  private boolean diagramsOn = true;

  /**
   * The constructor of this class.
   */
  public ImportSettings() {

  }

  /**
   * The method return the internalVariableOn.
   * 
   * @return the internalVariableOn.
   */
  public boolean isInternalVariableOn() {
    return internalVariableOn;
  }

  /**
   * Set the internalVariableOn to internalVariableOn.
   * 
   * @param internalVariableOn the internalVariableOn to set
   */
  public void setInternalVariableOn(boolean internalVariableOn) {
    this.internalVariableOn = internalVariableOn;
  }

  /**
   * The method return the internalDualVariableOn.
   * 
   * @return the internalDualVariableOn.
   */
  public boolean isInternalDualVariableOn() {
    return internalDualVariableOn;
  }

  /**
   * Set the internalDualVariableOn to internalDualVariableOn.
   * 
   * @param internalDualVariableOn the internalDualVariableOn to set
   */
  public void setInternalDualVariableOn(boolean internalDualVariableOn) {
    this.internalDualVariableOn = internalDualVariableOn;
  }

  /**
   * The method return the extrapolatedInternalVariableOn.
   * 
   * @return the extrapolatedInternalVariableOn.
   */
  public boolean isExtrapolatedInternalVariableOn() {
    return extrapolatedInternalVariableOn;
  }

  /**
   * Set the extrapolatedInternalVariableOn to extrapolatedInternalVariableOn.
   * 
   * @param extrapolatedInternalVariableOn the extrapolatedInternalVariableOn to
   *          set
   */
  public void setExtrapolatedInternalVariableOn(boolean extrapolatedInternalVariableOn) {
    this.extrapolatedInternalVariableOn = extrapolatedInternalVariableOn;
  }

  /**
   * The method return the extrapolatedInternalDualVariableOn.
   * 
   * @return the extrapolatedInternalDualVariableOn.
   */
  public boolean isExtrapolatedInternalDualVariableOn() {
    return extrapolatedInternalDualVariableOn;
  }

  /**
   * Set the extrapolatedInternalDualVariableOn to
   * extrapolatedInternalDualVariableOn.
   * 
   * @param extrapolatedInternalDualVariableOn the
   *          extrapolatedInternalDualVariableOn to set
   */
  public void setExtrapolatedInternalDualVariableOn(boolean extrapolatedInternalDualVariableOn) {
    this.extrapolatedInternalDualVariableOn = extrapolatedInternalDualVariableOn;
  }

  /**
   * @return the diagramsOn
   */
  public boolean isDiagramsOn() {
    return diagramsOn;
  }

  /**
   * @param diagramsOn the diagramsOn to set
   */
  public void setDiagramsOn(boolean diagramsOn) {
    this.diagramsOn = diagramsOn;
  }

}
