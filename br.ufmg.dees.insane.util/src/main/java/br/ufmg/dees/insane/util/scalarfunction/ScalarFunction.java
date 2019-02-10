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

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * A class representing a scalar function for dynamic loads.
 *
 * @author Leibnitz Germanio, Roque Pitangueira
 * @since April 2005
 */
public abstract class ScalarFunction implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The label of this function. */
  private String label;

  /** The phase angle of this function. */
  private double phaseAngle;

  /** The amplitude of this function. */
  private double amplitude;

  /** The period of this function. */
  private double period = 0;

  /** The start of the interval in which this function is valid. */
  private double start = 0;

  /**
   * The end of the interval in which this function is valid. For time
   * functions, 0 mens its endless.
   */
  private double end = 0;

  /**
   * Gets the label of this function.
   * 
   * @return the label of this function
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this function.
   * 
   * @param aux
   *          the set label.
   */
  public void setLabel(String aux) {
    label = aux;
  }

  /**
   * Gets the phaseAngle of this function.
   * 
   * @return the phaseAngle of this function
   */
  public double getPhaseAngle() {
    return phaseAngle;
  }

  /**
   * Sets the phase Angle of this function.
   * 
   * @param aux
   *          the value to the phase angle
   */
  public void setPhaseAngle(double aux) {
    phaseAngle = aux;
  }

  /**
   * Gets the Amplitude of this function.
   * 
   * @return the Amplitude of this function
   */
  public double getAmplitude() {
    return amplitude;
  }

  /**
   * Sets the amplitude of this function.
   * 
   * @param aux
   *          the value to the amplitude.
   */
  public void setAmplitude(double aux) {
    amplitude = aux;
  }

  /**
   * Gets the period of this function.
   * 
   * @return the period of this function
   */
  public double getPeriod() {
    return period;
  }

  /**
   * Sets the end period of this function.
   * 
   * @param aux
   *          the value for period.
   */
  public void setPeriod(double aux) {
    period = aux;
  }

  /**
   * Calculates the function at the given point.
   * 
   * @param time
   *          the time in which the function must be evaluated
   * @return the values of this function in the specified time
   */
  public abstract double getValue(double time);

  /**
   * Returns the start.
   * @return the start
   */
  public double getStart() {
    return start;
  }

  /**
   * Sets the start.
   * @param start the start to set
   */
  public void setStart(double start) {
    this.start = start;
  }

  /**
   * Returns the end.
   * @return the end
   */
  public double getEnd() {
    return end;
  }

  /**
   * Sets the end.
   * @param end the end to set
   */
  public void setEnd(double end) {
    this.end = end;
  }
  
  /**Serialize scalar function in to bytes.
   * @param dS DataOutputStream
   * @throws IOException Exception in IO
   */
  public void serialize(DataOutputStream dS) throws IOException {
    //Writing Class Name
    dS.writeUTF(this.getClass().getSimpleName());
    
    //Writing ScalarFunction Label
    dS.writeUTF(this.getLabel());
    
    //Writing ScalarFunction Amplitude
    dS.writeDouble(this.getAmplitude());
    
    //Writing ScalarFunction Phase Angle
    dS.writeDouble(this.getPhaseAngle());
    
    //Writing ScalarFunction Period
    dS.writeDouble(this.getPeriod());
    
    //Writing ScalarFunction Start
    dS.writeDouble(this.getStart());
    
    //Writing ScalarFunction End
    dS.writeDouble(this.getEnd());

  }
  
  /**ScalarFunction deserialization.
   * @param dS DataInputStream
   * @return a new ScalarFunction
   * @throws IOException Exception in I/O
   */
  public static ScalarFunction deserialize(DataInputStream dS) throws IOException {
    ScalarFunction function = null;
    
    //Reading Class Name
    String className = dS.readUTF();
    
    if (className.equals(ConstantFunction.class.getSimpleName())) {
      function = new ConstantFunction();
    }
    
    //Reading Function Label
    String functionLabel = dS.readUTF();
    function.setLabel(functionLabel);
    
    //Reading ScalarFunction Amplitude
    double amplitude = dS.readDouble();
    function.setAmplitude(amplitude);
    
    //Reading ScalarFunction Phase Angle
    double phaseAngle = dS.readDouble();
    function.setPhaseAngle(phaseAngle);
    
    //Reading ScalarFunction Period
    double period = dS.readDouble();
    function.setPeriod(period);
    
    //Reading ScalarFunction Start
    double start = dS.readDouble();
    function.setStart(start);
    
    //Reading ScalarFunction End
    double end = dS.readDouble();
    function.setEnd(end);
    
    return function;    
  }

}
