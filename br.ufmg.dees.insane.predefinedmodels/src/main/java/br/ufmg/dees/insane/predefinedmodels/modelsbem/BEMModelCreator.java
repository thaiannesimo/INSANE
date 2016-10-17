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
public class BEMModelCreator {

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
    BEMModelInstance mI = null;

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_RECTANGULAR_PLATE)) {
      mI = new BEM_Reissner_RectangularPlate();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEI)) {
      mI = new BEM_Reissner_PseudoMushroom_PlateI();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEII)) {
      mI = new BEM_Reissner_PseudoMushroom_PlateII();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII)) {
      mI = new BEM_Reissner_PseudoMushroom_PlateIII();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV)) {
      mI = new BEM_Reissner_PseudoMushroom_PlateIV();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_POTENTIAL_RECTANGULAR_STRIP)) {
      mI = new BEM_Potential_RectangularStrip();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_POTENTIAL_3D_BAR)) {
      mI = new BEM_Potential_3D_Bar();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_1)) {
      mI = new BEM_PerfuratedStrip1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I)) {
      mI = new BEM_PerfuratedStrip2AreaMeshingTypeI();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II)) {
      mI = new BEM_PerfuratedStrip2AreaMeshingTypeII();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_4)) {
      mI = new BEM_PerfuratedStrip4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_1)) {
      mI = new BEM_RectangularStrip1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_2)) {
      mI = new BEM_RectangularStrip2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_4)) {
      mI = new BEM_RectangularStrip4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PRESSURIZED_CYLINDER_4)) {
      mI = new BEM_PressurizedCylinder4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_STRIP_MULTIPLE_HOLES_4)) {
      mI = new BEM_StripMultipleHoles4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_VNOTCHED_STRIP_2)) {
      mI = new BEM_VNotchedStrip2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_MODELVI)) {
      mI = new BEM_ModelVI();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_MODELIX)) {
      mI = new BEM_ModelIX();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_TENSION_TEST_SPECIMEN_4)) {
      mI = new BEM_TensionTestSpecimen4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_DAMAGED_BEAM)) {
      mI = new BEM_DamagedBeam();
    }
    // if (Solver.getProblem().equals(ModelSelector.BEM_DIAMETRAL_COMPRESSION))
    // { mI = new BEM_DiametralCompression(); }
    if (Solver.getProblem().equals(ModelSelector.BEM_TWO_NOTCHED_STRIP)) {
      mI = new BEM_TwoNotchedStrip();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_TWO_NOTCHED_STRIP_2)) {
      mI = new BEM_TwoNotchedStrip2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CRACK_OPENING_TYPE_I)) {
      mI = new BEM_CrackOpeningTypeI();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_NOTCHED_STRIP)) {
      mI = new BEM_RectangNotchedStrip();
    }
    // if
    // (Solver.getProblem().equals(ModelSelector.BEM_STRAIN_LOC_BENDING_BEAM)) {
    // mI = new BEM_StrainLoc_BendingBeam(); }
    // if
    // (Solver.getProblem().equals(ModelSelector.BEM_STRAIN_LOC_NOTCHED_3P_BENDING_BEAM))
    // { mI = new BEM_StrainLoc_Notched3PointBendingBeam(); }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX00)) {
      mI = new BEM_CSDA_ex00();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX01)) {
      mI = new BEM_CSDA_ex01();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX02)) {
      mI = new BEM_CSDA_ex02();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX03)) {
      mI = new BEM_CSDA_ex03();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX04)) {
      mI = new BEM_CSDA_ex04();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX05)) {
      mI = new BEM_CSDA_ex05();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX06)) {
      mI = new BEM_CSDA_ex06();
    }
    // if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_EX06_b)) { mI = new
    // BEM_CSDA_ex06_b(); }
    // if (Solver.getProblem().equals(ModelSelector.BEM_L_PANEL)) { mI = new
    // BEM_LPanel(); }
    // if
    // (Solver.getProblem().equals(ModelSelector.BEM_BENDING_WITH_PRE_STRESS)) {
    // mI = new BEM_BendingWithPreStress(); }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_I_TUNNEL1)) {
      mI = new BEM_ITunnel1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL)) {
      mI = new BEM_ICircularTunnel();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_4)) {
      mI = new BEM_ICircularTunnel4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING)) {
      mI = new BEM_ICircularTunnelRegionSwelling();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_3D_RECTANGULAR_STRIP_8)) {
      mI = new BEM_3D_RectangularStrip8();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_3D_PERFORATED_STRIP_8)) {
      mI = new BEM_3D_PerforatedStrip8();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_3D_PRESSURIZED_CYLINDER_4)) {
      mI = new BEM_3D_PressurizedCylinder4();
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
