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

package br.ufmg.dees.insane.predefinedmodels.modelsfem;

import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ModelSelector;
import br.ufmg.dees.insane.solution.Solution;

/** */
public class FEMModelCreator {

  /**
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall discretization
   *          factor.
   * @param sFactor An integer defining an overall size factor.
   * @return A Model.
   */
  public static FemModel create(Solution solution, int discretizationFactor, int sFactor) {

    FemModel model = new FemModel();

    long startTime = System.currentTimeMillis();
    FEMModelInstance mI = null;

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.FEM_PERFORATED_STRIP_4)) {
      mI = new FEM_PerfuratedStrip4();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_CIRCULAR_NOTCHED_STRIP_4)) {
      mI = new FEM_CircularNotchedStrip4();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_THREE_POINT_BENDING_2)) {
      mI = new FEM_ThreePointBending2();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_FOUR_POINT_BENDING_TYPE1)) {
      mI = new FEM_FourPointBendingType1();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_PRESSURIZED_CYLINDER_4)) {
      mI = new FEM_PressurizedCylinder4();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_TENSION_TEST_SPECIMEN_4)) {
      mI = new FEM_TensionTestSpecimen4();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_DAMAGED_BEAM)) {
      mI = new FEM_DamagedBeam();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_RECTANGULAR_STRIP_1)) {
      mI = new FEM_RectangularStrip1();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_RECTANGULAR_STRIP_2)) {
      mI = new FEM_RectangularStrip2();
    }
    if (Solver.getProblem().equals(ModelSelector.FEM_RECTANGULAR_STRIP_4)) {
      mI = new FEM_RectangularStrip4();
    }

    // ----------------------------------------------------------------

    if (mI == null) {
      throw new UnsupportedOperationException("\n\nUndefined model for FEM analysis. \n\n");
    }

    mI.create(model, solution, discretizationFactor, sFactor);

    // ----------------------------------------------------------------

    long endTime = System.currentTimeMillis();
    float seconds = (endTime - startTime) / 1000F;
    if (Solver.getPrint()) {
      System.out
          .print("\n\nModel with " + model.getNumberOfNodes() + " nodes generated in [ " + seconds + " seconds ]\n\n");
    }

    return model;

  }

}
