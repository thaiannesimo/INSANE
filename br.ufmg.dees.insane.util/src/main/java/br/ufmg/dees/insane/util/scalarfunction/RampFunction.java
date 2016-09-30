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
public class RampFunction extends ScalarFunction implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The EndAmplitude of this function. */
  private double endAmplitude;

  /** The amplitude of this function. */
  private double duration;

  /** {@inheritDoc} */
  @Override
  public double getValue(double aux) {
    boolean isInValidInterval = (aux >= this.getStart() && (aux <= this.getEnd() || this.getEnd() == 0));
    if (isInValidInterval && aux >= this.getPhaseAngle() && aux < this.getPhaseAngle() + duration) {
      return (endAmplitude - this.getAmplitude()) / duration * (aux - this.getPhaseAngle()) + this.getAmplitude();
    } else {
      return 0;
    }
  }

  /**
   * Gets the duration of this function.
   * 
   * @return the duration of this function
   */
  public double getDuration() {
    return duration;
  }

  /**
   * Sets the end duration of this function.
   * 
   * @param aux
   *          the value for duration.
   */
  public void setDuration(double aux) {
    duration = aux;
  }

  /**
   * Gets the end amplitude of this function.
   * 
   * @return the end amplitude of this function
   */
  public double getEndAmplitude() {
    return endAmplitude;
  }

  /**
   * Sets the end amplitude of this function.
   * 
   * @param aux
   *          the value for endAmplitude.
   */
  public void setEndAmplitude(double aux) {
    endAmplitude = aux;
  }

}
