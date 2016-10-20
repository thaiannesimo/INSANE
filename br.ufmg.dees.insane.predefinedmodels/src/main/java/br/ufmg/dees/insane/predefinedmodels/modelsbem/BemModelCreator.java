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

package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ModelSelector;
import br.ufmg.dees.insane.solution.Solution;

/** */
public class BemModelCreator {

  /**
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall discretization
   *          factor.
   * @param sFactor An integer defining an overall size factor.
   * @return A Model.
   */
  public static BemModel create(Solution solution, int discretizationFactor, int sFactor) {

    BemModel model = new BemModel();

    long startTime = System.currentTimeMillis();
    BemModelInstance mI = null;

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_RECTANGULAR_PLATE)) {
      mI = new BemReissnerRectangularPlate();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEI)) {
      mI = new BemReissnerPseudoMushroomPlate1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEII)) {
      mI = new BemReissnerPseudoMushroomPlate2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII)) {
      mI = new BemReissnerPseudoMushroomPlate3();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV)) {
      mI = new BemReissnerPseudoMushroomPlate4();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_POTENTIAL_RECTANGULAR_STRIP)) {
      mI = new BemPotentialRectangularStrip();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_POTENTIAL_3D_BAR)) {
      mI = new BemPotential3DBar();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_1)) {
      mI = new BemPerfuratedStrip1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I)) {
      mI = new BemPerfuratedStrip2AreaMeshingType1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II)) {
      mI = new BemPerfuratedStrip2AreaMeshingType2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_4)) {
      mI = new BemPerfuratedStrip4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_1)) {
      mI = new BemRectangularStrip1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_2)) {
      mI = new BemRectangularStrip2();
    }

    if (Solver.getProblem().equals(ModelSelector.BEM_PRESSURIZED_CYLINDER_4)) {
      mI = new BemPressurizedCylinder4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_STRIP_MULTIPLE_HOLES_4)) {
      mI = new BemStripMultipleHoles4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_VNOTCHED_STRIP_2)) {
      mI = new BemVNotchedStrip2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_MODELVI)) {
      mI = new BemModel6();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_MODELIX)) {
      mI = new BemModel9();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_TENSION_TEST_SPECIMEN_4)) {
      mI = new BemTensionTestSpecimen4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_DAMAGED_BEAM)) {
      mI = new BemDamagedBeam();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_I_TUNNEL1)) {
      mI = new BemITunnel1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL)) {
      mI = new Bem4ICircularTunnel();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_4)) {
      mI = new BemICircularTunnel4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING)) {
      mI = new BemICircularTunnelRegionSwelling();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_3D_RECTANGULAR_STRIP_8)) {
      mI = new Bem3DRectangularStrip8();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_3D_PERFORATED_STRIP_8)) {
      mI = new Bem3DPerforatedStrip8();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_3D_PRESSURIZED_CYLINDER_4)) {
      mI = new Bem3DPressurizedCylinder4();
    }

    // ----------------------------------------------------------------

    if (mI == null) {
      throw new UnsupportedOperationException("\n\nUndefined model for BEM analysis. \n\n");
    }

    mI.create(model, solution, discretizationFactor, sFactor);

    // ----------------------------------------------------------------

    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    pd.setFirstBIE(Solver.getFirstBie().toString(), Solver.getFirstBieBoundaryFormulation().toString(),
        Solver.getFirstBieDomainFormulation().toString());
    pd.setSecondBIE(Solver.getSecondBie().toString(), Solver.getSecondBieBoundaryFormulation().toString(),
        Solver.getSecondBieDomainFormulation().toString());
    pd.setInitialFieldLabel(Solver.getNonLinearInitialField());

    String pdLabel = BemProblemDriver.class.getSimpleName() + "."
        + pd.getFundamentalSolution().getClass().getSimpleName() + "." + Solver.getFirstBie() + "."
        + Solver.getFirstBieBoundaryFormulation() + "." + Solver.getFirstBieDomainFormulation();

    if (!Solver.getSecondBie().equals(BemProblemDriver.NONE)) {
      pdLabel += "." + Solver.getSecondBie() + "." + Solver.getSecondBieBoundaryFormulation() + "."
          + Solver.getSecondBieDomainFormulation() + "." + Solver.getNonLinearInitialField();
    }

    pd.setLabel(pdLabel);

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
