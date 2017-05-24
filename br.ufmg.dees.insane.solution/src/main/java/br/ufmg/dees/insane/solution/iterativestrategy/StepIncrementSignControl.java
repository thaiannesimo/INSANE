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

import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * StepIncrementSignControl class.
 * @author Samuel Penna, Roque Pitangueira
 */
public class StepIncrementSignControl implements SignControl {

  private static final long serialVersionUID = 1L;

  private double sign = 1.0;
  private Step step;
  private IVector stepIncX;

  /**
   * The Constructor method for this class.
   * @param step the step;
   * @param stepIncX the step increment vector.
   */
  public StepIncrementSignControl(Step step, IVector stepIncX) {
    this.step = step;
    this.stepIncX = stepIncX;
  }

  @Override
  public double getSign() {
    IVector xp = this.step.getDxp();
    if (step.getLabel() != 1) {
      double num = this.stepIncX.dot(xp);
      if (num < 0.0) {
        sign = -1.0;
      }
    }

    return sign;
  }

}