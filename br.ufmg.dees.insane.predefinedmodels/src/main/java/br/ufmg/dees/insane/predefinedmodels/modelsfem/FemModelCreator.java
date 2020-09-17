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
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ModelSelector;
import br.ufmg.dees.insane.solution.Solution;

/**
 * FemModelCreator class.
 **/
public class FemModelCreator {

  /**
   * create.
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall discretization factor.
   * @param sFactor An integer defining an overall size factor.
   * @return A Model.
   */
  public static FemModel create(Solution solution, int discretizationFactor, int sFactor) {

    final long startTime = System.currentTimeMillis();
    FemModelInstance mI = null;

    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_PERFORATED_STRIP_4)) {
      mI = new FemPerfuratedStrip4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_CIRCULAR_NOTCHED_STRIP_4)) {
      mI = new FemCircularNotchedStrip4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_THREE_POINT_BENDING_2)) {
      mI = new FemThreePointBending2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_FOUR_POINT_BENDING_TYPE1)) {
      mI = new FemFourPointBendingType1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_PRESSURIZED_CYLINDER_4)) {
      mI = new FemPressurizedCylinder4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_TENSION_TEST_SPECIMEN_4)) {
      mI = new FemTensionTestSpecimen4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_DAMAGED_BEAM)) {
      mI = new FemDamagedBeam();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_RECTANGULAR_STRIP_1)) {
      mI = new FemRectangularStrip1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_RECTANGULAR_STRIP_2)) {
      mI = new FemRectangularStrip2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.FEM_RECTANGULAR_STRIP_4)) {
      mI = new FemRectangularStrip4();
    }

    // ----------------------------------------------------------------

    if (mI == null) {
      throw new UnsupportedOperationException("\n\nUndefined model for FEM analysis. \n\n");
    }

    FemModel model = new FemModel();
    mI.create(model, solution, discretizationFactor, sFactor);

    // ----------------------------------------------------------------

    long endTime = System.currentTimeMillis();
    float seconds = (endTime - startTime) / 1000F;
    if (SolverPreDefinedModel.getPrint()) {
      System.out.print("\n\nModel with " + model.getNumberOfNodes() + " nodes generated in [ " + seconds + " seconds ]\n\n");
    }

    return model;

  }

}