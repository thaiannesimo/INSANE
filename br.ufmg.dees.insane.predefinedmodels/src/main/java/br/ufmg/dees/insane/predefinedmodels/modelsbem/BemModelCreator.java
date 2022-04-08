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
import br.ufmg.dees.insane.model.bemmodel.NonLocalBemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ConstModelType;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ModelSelector;
import br.ufmg.dees.insane.solution.Solution;

/**
 * A class to create a BEM model.
 */
public class BemModelCreator {

  /**
   * create.
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall discretization factor.
   * @param sfactor An integer defining an overall size factor.
   * @return A Model.
   */
  public static BemModel create(Solution solution, int discretizationFactor, int sfactor) {

    BemModelInstance modI = null;

    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_REISSNER_RECTANGULAR_PLATE)) {
      modI = new BemReissnerRectangularPlate();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEI)) {
      modI = new BemReissnerPseudoMushroomPlate1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEII)) {
      modI = new BemReissnerPseudoMushroomPlate2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII)) {
      modI = new BemReissnerPseudoMushroomPlate3();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV)) {
      modI = new BemReissnerPseudoMushroomPlate4();
    }

    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_POTENTIAL_RECTANGULAR_STRIP)) {
      modI = new BemPotentialRectangularStrip();  
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_POTENTIAL_CYLINDER)) {
      modI = new BemPotentialCylinder();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_POTENTIAL_3D_BAR)) {
      modI = new BemPotential3DBar();
    }

    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_1)) {
      modI = new BemPerfuratedStrip1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I)) {
      modI = new BemPerfuratedStrip2AreaMeshingType1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II)) {
      modI = new BemPerfuratedStrip2AreaMeshingType2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_PERFORATED_STRIP_4)) {
      modI = new BemPerfuratedStrip4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_1)) {
      modI = new BemRectangularStrip1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_2)) {
      modI = new BemRectangularStrip2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_RECTANGULAR_STRIP_4)) {
      modI = new BemRectangularStrip4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_NOTCHED_RECTANGULAR_STRIP_4)) {
      modI = new BemNotchedRectangularStrip4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_PRESSURIZED_CYLINDER_4)) {
      modI = new BemPressurizedCylinder4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_STRIP_MULTIPLE_HOLES_4)) {
      modI = new BemStripMultipleHoles4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_VNOTCHED_STRIP_2)) {
      modI = new BemVNotchedStrip2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_MODELVI)) {
      modI = new BemModel6();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_MODELIX)) {
      modI = new BemModel9();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_TENSION_TEST_SPECIMEN_4)) {
      modI = new BemTensionTestSpecimen4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_DAMAGED_BEAM)) {
      modI = new BemDamagedBeam();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_2D_BEAM1)) {
      modI = new Bem2DBeam1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_2D_BEAM2)) {
      modI = new Bem2DBeam2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3POINT_BENDING_BEAM)) {
      modI = new BemThreePointBending();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_L_PANEL)) {
      modI = new BemLPanel();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_SIMPLE_BEAM)) {
      modI = new BemSimpleBeam();
    }

    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_I_TUNNEL1)) {
      modI = new BemITunnel1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL)) {
      modI = new Bem4ICircularTunnel();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_4)) {
      modI = new BemICircularTunnel4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING)) {
      modI = new BemICircularTunnelRegionSwelling();
    }

    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_RECTANGULAR_STRIP_8)) {
      modI = new Bem3DRectangularStrip8();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_PERFORATED_STRIP_8)) {
      modI = new Bem3DPerforatedStrip8();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_PRESSURIZED_CYLINDER_4)) {
      modI = new Bem3DPressurizedCylinder4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_BAR)) {
      modI = new Bem3DBar();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_SIMPLE_BEAM_1)) {
      modI = new Bem3DSimpleBeam1();
    }
    
    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_PETERSSON1981)) {
      modI = new BemCsdaPetersson1981();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_ARREAINGRAFFEA1982)) {
      modI = new BemCsdaArreaIngraffea1982();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_SHI2000)) {
      modI = new BemCsdaShi2000();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_RECTANGULAR_STRIP_4)) {
      modI = new BemCsdaRectangularStrip4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_SIMPLE_BEAM_1)) {
      modI = new BemCsdaSimpleBeam1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_EX00)) {
      modI = new BEM_CSDA_ex00();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_RECTANGULAR_STRIP_8)) {
      modI = new BemCsda3DRectangularStrip8();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_BAR)) {
      modI = new BemCsda3DBar();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_BAR2)) {
      modI = new BemCsda3DBar2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_SIMPLE_BEAM_1)) {
      modI = new BemCsda3DSimpleBeam1();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_SIMPLE_BEAM_2)) {
      modI = new BemCsda3DSimpleBeam2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_PETERSSON_2)) {
      modI = new BemCsda3DPetersson2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_KORMELING)) {
      modI = new BemCsda3DKormeling();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_KORMELING2)) {
      modI = new BemCsda3DKormeling2();
    } 
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_KORMELING3)) {
      modI = new BemCsda3DKormeling3();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_KORMELING4)) {
      modI = new BemCsda3DKormeling4();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_KORMELING5)) {
      modI = new BemCsda3DKormeling5();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_CORNER_CRACK_2)) {
      modI = new BemCsda3DCornerCrack2();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_SURFACE_CRACK_1)) {
      modI = new BemCsda3DSurfaceCrack1();
    }    
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_ECHAVES2003)) {
      modI = new BemCsda3DEChaves2003();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_AREIAS_BELYTSCHKO2005)) {
      modI = new BemCsda3DAreiasBelytschko2005();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_AREIAS_BELYTSCHKO2005)) {
      modI = new BemCsdaAreiasBelytschko2005();
    }       
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_ECHAVES2003)) {
      modI = new BemCsdaEChaves2003();
    }       
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_PETERSSON_3)) {
      modI = new BemCsda3DPetersson3();
    }
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_SIMPLE_BAR)) {
      modI = new BemCsdaSimpleBar();
    }    
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_PRESSURIZED_CYLINDER_4)) {
      modI = new Bem3DPressurizedCylinder4();
    }    
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_THREE_POINT_BENDING)) {
      modI = new Bem3DThreePointBending();
    }    
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_CSDA_3D_SKEW_CRACK_BEND)) {
      modI = new BemCsda3DSkewCrack3ptBend();
    }   
    if (SolverPreDefinedModel.getProblem().equals(ModelSelector.BEM_3D_PERFORATED_STRIP_4)) {
      modI = new BemPerfuratedStrip4();
    }   
        
        
    // ----------------------------------------------------------------

    if (modI == null) {
      throw new UnsupportedOperationException("\n\nUndefined model for BEM analysis. \n\n");
    }

    long startTime = System.currentTimeMillis();
    
    BemModel model = null;
    
    if (SolverPreDefinedModel.getConstitutiveModelType().equals(ConstModelType.NON_LOCAL)) {
      model = new NonLocalBemModel();
    } else if (SolverPreDefinedModel.getConstitutiveModelType().equals(ConstModelType.LOCAL)) {
      model = new BemModel();
    }

    modI.create(model, solution, discretizationFactor, sfactor);

    long endTime = System.currentTimeMillis();
    float seconds = (endTime - startTime) / 1000F;

    // ----------------------------------------------------------------

    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    pd.setFirstBie(SolverPreDefinedModel.getFirstBie().toString(), SolverPreDefinedModel.getFirstBieBoundaryFormulation().toString(), SolverPreDefinedModel.getFirstBieDomainFormulation().toString());

    pd.setSecondBie(SolverPreDefinedModel.getSecondBie().toString(), SolverPreDefinedModel.getSecondBieBoundaryFormulation().toString(), SolverPreDefinedModel.getSecondBieDomainFormulation().toString());
    pd.setInitialFieldLabel(SolverPreDefinedModel.getNonLinearInitialField());

    String pdLabel = BemProblemDriver.class.getSimpleName() + "." + pd.getFundamentalSolution().getClass().getSimpleName() + "." + SolverPreDefinedModel.getFirstBie() + "." + SolverPreDefinedModel.getFirstBieBoundaryFormulation()
        + "." + SolverPreDefinedModel.getFirstBieDomainFormulation();

    if (!SolverPreDefinedModel.getSecondBie().equals(BemProblemDriver.NONE)) {
      pdLabel += "." + SolverPreDefinedModel.getSecondBie() + "." + SolverPreDefinedModel.getSecondBieBoundaryFormulation() + "." + SolverPreDefinedModel.getSecondBieDomainFormulation() + "." + SolverPreDefinedModel.getNonLinearInitialField();
    }

    pd.setLabel(pdLabel);

    // ----------------------------------------------------------------

    if (SolverPreDefinedModel.getPrint()) {
      System.out.print("\n\nModel with " + model.getNumberOfNodes() + " nodes generated in [ " + seconds + " seconds ]\n\n");
    }

    return model;

  }

}
