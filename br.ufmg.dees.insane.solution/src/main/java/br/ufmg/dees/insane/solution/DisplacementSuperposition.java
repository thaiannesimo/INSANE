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

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.HashMap;

/**
 * A class representing a modal solution by displacement superposition.
 * 
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */

public class DisplacementSuperposition extends ModeSuperposition {

  private static final long serialVersionUID = 1L;

  public static final String END_TIME = "END_TIME";
  public static final String TIME_STEP_LENGTH = "TIME_STEP_LENGTH";
  public static final String DAMPING_TYPE = "DAMPING_TYPE";
  public static final String MODAL_SOLVER = "MODAL_SOLVER";
  public static final String PRECISION = "PRECISION";
  public static final String NUMBER_OF_MODES = "NUMBER_OF_MODES";

  /**
   * Initializes the solution from a map.
   * 
   * @param map map
   */
  public void setDynamicEquilibriumPath(HashMap<String, Object> map) {
    this.setEndTime((Double) map.get(DisplacementSuperposition.END_TIME));
    this.setTimeStepLength((Double) map.get(DisplacementSuperposition.TIME_STEP_LENGTH));
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.DynamicEquilibriumPath#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[4];
    keys[0] = DisplacementSuperposition.END_TIME;
    keys[1] = DisplacementSuperposition.TIME_STEP_LENGTH;
    keys[2] = DisplacementSuperposition.DAMPING_TYPE;
    keys[3] = DisplacementSuperposition.MODAL_SOLVER;
    keys[4] = DisplacementSuperposition.PRECISION;
    keys[5] = DisplacementSuperposition.NUMBER_OF_MODES;

    return keys;
  }

  /** {@inheritDoc} */
  @Override
  public void kinematicSolver() {

    // A temporary vector to store the displacements
    IVector disp;

    // Rigid Body Motion
    this.rigidBodyIntegral();
    disp = new IVector(this.globalDirectionProjector(this.getPrincipalDisplacements()));

    // Elastic Body Motion
    this.duhamel();
    for (int i = this.getMyModal().getNumOfNullEigenValues(); i < this.getMyModal()
        .getNumOfModes(); i++) {
      disp = new IVector(this.getMyModal().getEigenVectors().getColumn(i));
      disp.scale(this.getPrincipalDisplacements().getElement(i));
      this.getX().add(disp);
    }

    this.setDerivedX(new IVector(globalDirectionProjector(this.getPrincipalVelocities())));
    this.setSecondDerivedX(new IVector(globalDirectionProjector(this.getPrincipalAccelerations())));
  }

  @Override
  public ValueCombination getRestraintCombination() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setRestraintCombination(ValueCombination rc) {
    // TODO Auto-generated method stub

  }

}
