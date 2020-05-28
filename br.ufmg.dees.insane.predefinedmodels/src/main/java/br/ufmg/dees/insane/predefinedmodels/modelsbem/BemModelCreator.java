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

/**
 * A class to create a BEM model. 
 */
public class BemModelCreator {

  /**
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall 
   *        discretization factor.
   * @param sfactor An integer defining an overall size factor.
   * @return A Model.
   */
  public static BemModel create(Solution solution, int discretizationFactor, int sfactor) {

    BemModelInstance modI = null; 

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_RECTANGULAR_PLATE)) {
      modI = new BemReissnerRectangularPlate();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEI)) {
      modI = new BemReissnerPseudoMushroomPlate1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEII)) {
      modI = new BemReissnerPseudoMushroomPlate2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII)) {
      modI = new BemReissnerPseudoMushroomPlate3();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV)) {
      modI = new BemReissnerPseudoMushroomPlate4();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_POTENTIAL_RECTANGULAR_STRIP)) {
      modI = new BemPotentialRectangularStrip();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_POTENTIAL_3D_BAR)) {
      modI = new BemPotential3DBar();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_1)) {
      modI = new BemPerfuratedStrip1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I)) {
      modI = new BemPerfuratedStrip2AreaMeshingType1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II)) {
      modI = new BemPerfuratedStrip2AreaMeshingType2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_4)) {
      modI = new BemPerfuratedStrip4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_1)) {
      modI = new BemRectangularStrip1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_2)) {
      modI = new BemRectangularStrip2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_4)) {
      modI = new BemRectangularStrip4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_PRESSURIZED_CYLINDER_4)) {
      modI = new BemPressurizedCylinder4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_STRIP_MULTIPLE_HOLES_4)) {
      modI = new BemStripMultipleHoles4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_VNOTCHED_STRIP_2)) {
      modI = new BemVNotchedStrip2();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_MODELVI)) {
      modI = new BemModel6();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_MODELIX)) {
      modI = new BemModel9();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_TENSION_TEST_SPECIMEN_4)) {
      modI = new BemTensionTestSpecimen4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_DAMAGED_BEAM)) {
      modI = new BemDamagedBeam();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_I_TUNNEL1)) {
      modI = new BemITunnel1();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL)) {
      modI = new Bem4ICircularTunnel();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_4)) {
      modI = new BemICircularTunnel4();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING)) {
      modI = new BemICircularTunnelRegionSwelling();
    }

    // ----------------------------------------------------------------

    if (Solver.getProblem().equals(ModelSelector.BEM_3D_RECTANGULAR_STRIP_8)) {
      modI = new Bem3DRectangularStrip8();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_3D_PERFORATED_STRIP_8)) {
      modI = new Bem3DPerforatedStrip8();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_3D_PRESSURIZED_CYLINDER_4)) {
      modI = new Bem3DPressurizedCylinder4();
    }

    // ----------------------------------------------------------------
    
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_PETERSSON1981)) {
      modI = new BemCsdaPetersson1981();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_ARREAINGRAFFEA1982)) {
      modI = new BemCsdaArreaIngraffea1982();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_SHI2000)) {
      modI = new BemCsdaShi2000();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_SIMPLE_AXIAL_TEST)) {
      modI = new BemCsdaSimpleAxialTest();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_SIMPLE_BENDING_TEST)) {
      modI = new BemCsdaSimpleBendingTest();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_SIMPLE_OPEN_TEST)) {
      modI = new BemCsdaSimpleOpenTest();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_GARCIAALVAREZETAL2012)) {
      modI = new BemCsdaGarciaAlvarezetal2012();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_BENDING_TEST)) {
      modI = new BemCsdaBendingTest();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_L_PANEL)) {
      modI = new BemCsdaLPanel();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_GARCIAALVAREZETAL2012_WITH_INCLINED_CELL)) {
      modI = new BemCsdaGarciaAlvarezetal2012WithInclinedCell();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_BOCCA1990)) {
      modI = new BemCsdaBocca1990();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_GALVEZ1998)) {
      modI = new BemCsdaGalvez1998();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_INGRAFFEAGRIGORIU1990)) {
      modI = new BemCsdaIngraffeaGrigoriu1990();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_SALEHALIABADI1995)) {
      modI = new BemCsdaSalehAliabadi1995();
    }
    if (Solver.getProblem().equals(ModelSelector.BEM_CSDA_BENDING_TRACTION_TEST)) {
      modI = new BemCsdaBendingAndTractionTest();
    }

    // ----------------------------------------------------------------

    if (modI == null) {
      throw new UnsupportedOperationException("\n\nUndefined model for BEM analysis. \n\n");
    }
    
    long startTime = System.currentTimeMillis();
    
    BemModel model = new BemModel();

    modI.create(model, solution, discretizationFactor, sfactor);
    
    long endTime = System.currentTimeMillis();
    float seconds = (endTime - startTime) / 1000F;

    // ----------------------------------------------------------------

    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    pd.setFirstBIE(Solver.getFirstBie().toString(), 
        Solver.getFirstBieBoundaryFormulation().toString(),
        Solver.getFirstBieDomainFormulation().toString());
    
    pd.setSecondBIE(Solver.getSecondBie().toString(), 
        Solver.getSecondBieBoundaryFormulation().toString(),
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

    if (Solver.getPrint()) {
      System.out
          .print("\n\nModel with " + model.getNumberOfNodes() 
          + " nodes generated in [ " + seconds + " seconds ]\n\n");
    }

    return model;

  }

}
