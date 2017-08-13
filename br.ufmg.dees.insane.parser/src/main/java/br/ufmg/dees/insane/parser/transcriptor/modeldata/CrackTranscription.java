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

package br.ufmg.dees.insane.parser.transcriptor.modeldata;

/**
 * A class that represents the model's GFEM crack information to be used when importing VTK files.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July 2017
 */
public class CrackTranscription {
  
  private boolean withCrackPropagation;
  private boolean onlyOneCrack;

  /**
  * The constructor of this class.
  */
  public CrackTranscription() {
    // TODO Auto-generated constructor stub
  }

  /**
   * Returns the withCrackPropagation.
   * @return the withCrackPropagation
   */
  public boolean isWithCrackPropagation() {
    return withCrackPropagation;
  }

  /**
   * Sets the withCrackPropagation.
   * @param withCrackPropagation the withCrackPropagation to set
   */
  public void setWithCrackPropagation(boolean withCrackPropagation) {
    this.withCrackPropagation = withCrackPropagation;
  }

  /**
   * Returns the onlyOneCrack.
   * @return the onlyOneCrack
   */
  public boolean isOnlyOneCrack() {
    return onlyOneCrack;
  }

  /**
   * Sets the onlyOneCrack.
   * @param onlyOneCrack the onlyOneCrack to set
   */
  public void setOnlyOneCrack(boolean onlyOneCrack) {
    this.onlyOneCrack = onlyOneCrack;
  }

}
