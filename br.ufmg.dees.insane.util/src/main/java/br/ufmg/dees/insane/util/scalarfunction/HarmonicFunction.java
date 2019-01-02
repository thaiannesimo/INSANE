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

package br.ufmg.dees.insane.util.scalarfunction;

/**
 * A class representing a harmonic scalar function for dynamic loads.<br>
 * 
 * @author Leibnitz Germanio, Roque Pitangueira
 * @since April 2005
 */
public class HarmonicFunction extends ScalarFunction implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The frequency of this function. */
  private double frequency;

  @Override
  public double getValue(double aux) {
    boolean isInValidInterval = (aux >= this.getStart() && (aux <= this.getEnd() || this.getEnd() == 0));
    if (isInValidInterval) {
      return (this.getAmplitude() * Math.sin(frequency * aux + this.getPhaseAngle()));
    } else if (aux < this.getStart()) {
      return getValue(0.0);
    } else {
      return getValue(this.getEnd());
    }
  }

  /**
   * Gets the Frequency of this function.
   * 
   * @return the Frequency of this function
   */
  public double getFrequency() {
    return frequency;
  }

  /**
   * Sets the frequency of this function.
   * 
   * @param aux
   *          the value to the frequency.
   */
  public void setFrequency(double aux) {
    frequency = aux;
  }

}
