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

package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.util.io.IConsole;

/**
 * A class defining a iterative strategy.
 * @author Samuel Silva Penna
 * @since September 2019
 */
public abstract class IterativeStrategyAdapter implements IterativeStrategy{
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  
  private boolean isControlOn = false;
  
  private int iterationCounter;
  private int innerCounter=0;
  
  private double scaleS = 0.01;
  private double scaleI = 0.5;
  private double scaleF = 0.25;
  
  /**
   * @return the scale of the load factor control
   */
  public double getLoadFactorControl() {
    double control = 1.0;
    if (isControlOn) {
      if (this.getIterationCounter() > 15) {
        control = scaleS;
        StaticCyclicEquilibriumPath.aditionalSteps += 1;
        if (innerCounter > 20) {
          control = scaleI;
        }
        if (innerCounter > 35) {
          control = scaleF;
          if (innerCounter > 50) {
            innerCounter = 0;
          }
        }
        innerCounter++;
        IConsole.println("Scale: "+control);
      }
     
      
    }
    return control;
  }

  /**
   * @return the itertation counter
   */
  public int getIterationCounter() {
    return iterationCounter;
  }

  /**
   * @param iterationCounter set the iteration counter
   */
  public void setIterationCounter(int iterationCounter) {
    this.iterationCounter = iterationCounter;
  }
  

}