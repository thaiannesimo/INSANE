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

package br.ufmg.dees.insane.preDefinedModels.main;


import br.ufmg.dees.insane.analysisModel.BemHeatTransfer2D;
import br.ufmg.dees.insane.analysisModel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.selectors.AssemblerSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.ModelSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.SolutionSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.ThreeDimensionalElementsGeometrySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.TwoDimensionalElementsGeometrySelector;

/** */
public class Solver {

	public static final String MAIN_FOLDER = "D:\\INSANE\\ARQUIVOS\\";

	//-------------------------------------------------------------------------------

	public static final boolean SOLVE = true;

	public static final MethodSelector METHOD = MethodSelector.BEM;
	public static final String PROBLEM = ModelSelector.BEM_RECTANGULAR_STRIP_4;

	//-------------------------------------------------------------------------------

	public static final String SHAPE_TYPE_1D = ShapeTypeSelector.QUADRATIC;
	public static final String SHAPE_TYPE_2D = ShapeTypeSelector.QUADRATIC;
	public static final String SHAPE_TYPE_3D = ShapeTypeSelector.NONE;

	// OBS: Internal 2D elements generation code in need of revision
	// since the disassociation of 1D and 2D approximation order.
	// For it to work properly, in some cases it is needed to set the
	// same approximation.

	//-------------------------------------------------------------------------------

	public static final String ELEMENTS_2D_GEOMETRY = TwoDimensionalElementsGeometrySelector.QUADRILATERAL;
	public static final String ELEMENTS_3D_GEOMETRY = ThreeDimensionalElementsGeometrySelector.NONE;

	//-------------------------------------------------------------------------------

	public static final String MATERIAL = MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC;
	public static final String CONSTITUTIVE_MODEL = ConstitutiveModelSelector.CM_LINEAR_ELASTIC;
	public static final String ANALYSIS = SolutionSelector.STEADY_STATE;

	//-------------------------------------------------------------------------------

	public static final String ITERATIVE_STRATEGY = IterativeStrategySelector.DISPLACEMENT_CONTROL;
	public static final double CONVERGENCE_TOLERANCE = 1E-4;
	public static final int CONVERGENCE_TYPE = 1;

	//-------------------------------------------------------------------------------

	public static final Integer INITIAL_DISCRETIZATION_FACTOR = 2;
	public static final Integer FINAL_DISCRETIZATION_FACTOR = 2;
	public static final Integer DISCRETIZATION_FACTOR_STEP = 1;


	public static final Integer INITIAL_NUMBER_OF_STEPS = 30;
	public static final Integer FINAL_NUMBER_OF_STEPS = 30;

	public static final Integer NUMBER_OF_STEPS_STEP = 20;

	public static final Integer INITIAL_SIZE_FACTOR = 1;
	public static final Integer FINAL_SIZE_FACTOR = 1;
	public static final Integer SIZE_FACTOR_STEP = 1;

	//-------------------------------------------------------------------------------
	//-------------------------------------------------------------------------------
	//-------------------------------------------------------------------------------

	public static final int THREADS_ASSEMBLY = 4;

	public static final String ASSEMBLER = AssemblerSelector.EXPLICIT;

	public static final boolean DOMAIN_DISCRETIZATION = true;

	//-------------------------------------------------------------------------------

	public static final boolean JUMP_START_LOAD = false;
	//public static final boolean REDUCED_S_MATRIX = true;

	//-------------------------------------------------------------------------------

	public static final BoundaryContinuity BOUNDARY_ELEMENTS_CONTINUITY = BoundaryContinuity.IMPOSE_CONTINUITY;
	public static final Double BOUNDARY_LAMBDA = 0.7;
	public static final Double BOUNDARY_DELTA_THETA = Math.PI / 8.0;

	public static final DomainContinuity DOMAIN_ELEMENTS_CONTINUITY = DomainContinuity.IMPOSE_CONTINUITY;
	public static final Double DOMAIN_LAMBDA = 0.6;

	//-------------------------------------------------------------------------------

	public static final FirstBIESelector FIRST_BIE = FirstBIESelector.SBIE;
	public static final FirstBIEFormulation FIRST_BIE_BOUNDARY_FORMULATION = FirstBIEFormulation.SR;
	public static final FirstBIEFormulation FIRST_BIE_DOMAIN_FORMULATION = FirstBIEFormulation.SR;

	public static final SecondBIESelector SECOND_BIE = SecondBIESelector.DIVBIE;
	public static final SecondBIEFormulation SECOND_BIE_BOUNDARY_FORMULATION = SecondBIEFormulation.BR;
	public static final SecondBIEFormulation SECOND_BIE_DOMAIN_FORMULATION = SecondBIEFormulation.C;

	public static final String NON_LINEAR_INITIAL_FIELD = Degeneration.DIVAR;

	//-------------------------------------------------------------------------------

	public static final boolean ALLOW_STRAY_NODES = false;

	//-------------------------------------------------------------------------------
	//-------------------------------------------------------------------------------
	//-------------------------------------------------------------------------------

	public static final boolean PRINT = true;

	public static final boolean WRITE = true;
	public static final boolean FOLDER_WITH_MODEL_PARAMTERS = false;
	public static final boolean FOLDER_WITH_LOAD_PARAMETERS = false;

	//-------------------------------------------------------------------------------

	/**@param args The arguments. */
	public static void main(String[] args) {

		if (startUpConsistencyChecks()) {

			if (METHOD.equals(MethodSelector.BEM)) {
				BEMAnalysis analysis = new BEMAnalysis();
				analysis.execute();
			}

			if (METHOD.equals(MethodSelector.FEM)) {
				FEMAnalysis analysis = new FEMAnalysis();
				analysis.execute();
			}
		}

	}


	/**@return A boolean. */
	private static boolean startUpConsistencyChecks() {

		if (!FIRST_BIE_DOMAIN_FORMULATION.equals(FirstBIEFormulation.C) && !FIRST_BIE_DOMAIN_FORMULATION.equals(FirstBIEFormulation.SR)) {
			System.out.print("\nSelect an adequate first BIE formulation for domain evaluation (CLASSICAL or SELFREGULAR). \n\n");
			//throw new UnsupportedOperationException();
		}

		if (!SECOND_BIE_BOUNDARY_FORMULATION.equals(SecondBIEFormulation.BR)
				&& !SECOND_BIE_BOUNDARY_FORMULATION.equals(SecondBIEFormulation.SR)
				&& !SECOND_BIE_BOUNDARY_FORMULATION.equals(SecondBIEFormulation.NONE)) {
			System.out.print("\nSelect an adequate second BIE formulation for boundary evaluation (SELFREGULAR, BOUNDARY_RECOVERY or NONE). \n\n");
			throw new UnsupportedOperationException();
		}



		if (INITIAL_DISCRETIZATION_FACTOR > FINAL_DISCRETIZATION_FACTOR || INITIAL_DISCRETIZATION_FACTOR < 0 || DISCRETIZATION_FACTOR_STEP < 1) {
			System.out.print("\nDiscretization factor definitions are completly unacceptable. \n\n");
			throw new UnsupportedOperationException();
		}

		if (INITIAL_SIZE_FACTOR > FINAL_SIZE_FACTOR || INITIAL_SIZE_FACTOR < 0 || SIZE_FACTOR_STEP < 1) {
			System.out.print("\nSize factor definitions are completly unacceptable. \n\n");
			throw new UnsupportedOperationException();
		}

		if (INITIAL_NUMBER_OF_STEPS > FINAL_NUMBER_OF_STEPS || INITIAL_NUMBER_OF_STEPS < 0 || NUMBER_OF_STEPS_STEP < 1) {
			System.out.print("\nNon-linear step definitions are completly unacceptable. \n\n");
			throw new UnsupportedOperationException();
		}

		if (INITIAL_NUMBER_OF_STEPS != FINAL_NUMBER_OF_STEPS && ANALYSIS.equals(SolutionSelector.STEADY_STATE)) {
			System.out.print("\nSet equal number of initial and final steps when performing a linear analysis. \n\n");
			throw new UnsupportedOperationException();
		}



		if (SHAPE_TYPE_1D.equals(Mesh.QUADRATIC) && INITIAL_DISCRETIZATION_FACTOR == 0) {
			System.out.print("\n\nAn overall discretization factor equal to ZERO together with QUADRATIC\n"
					+ "SHAPES for models with geometric entities using number of factorless\n"
					+ "elements equal to ONE are incompatible. \n\n");
			throw new UnsupportedOperationException();
		}


		if (SHAPE_TYPE_2D.equals(Mesh.QUADRATIC) && INITIAL_DISCRETIZATION_FACTOR == 0) {
			System.out.print("\n\nAn overall discretization factor equal to ZERO together with QUADRATIC\n"
					+ "SHAPES for models with geometric entities using number of factorless\n"
					+ "elements equal to ONE are incompatible. \n\n");
			throw new UnsupportedOperationException();
		}


		if (SHAPE_TYPE_3D.equals(Mesh.QUADRATIC) && INITIAL_DISCRETIZATION_FACTOR == 0) {
			System.out.print("\n\nAn overall discretization factor equal to ZERO together with QUADRATIC\n"
					+ "SHAPES for models with geometric entities using number of factorless\n"
					+ "elements equal to ONE are incompatible. \n\n");
			throw new UnsupportedOperationException();
		}


		if (ASSEMBLER.equals(AssemblerSelector.IMPLICIT) && SECOND_BIE.equals(BemProblemDriver.NONE)) {
			System.out.print("\n\nA second BIE is needed for implicit assembly. \n\n");
			throw new UnsupportedOperationException();
		}


		if (DOMAIN_DISCRETIZATION) {

			if (ALLOW_STRAY_NODES) {
				System.out.print("\nAllowing domain and stray nodes discretization can cause problems.\n"
						+ "Set either DOMAIN_DISCRETIZATION or ALLOW_STRAY_NODES option to FALSE. \n\n");
				throw new UnsupportedOperationException();
			}

			if (!BOUNDARY_ELEMENTS_CONTINUITY.equals(BoundaryContinuity.IMPOSE_CONTINUITY)) {
				System.out.print("\nYou better not allow DOMAIN_DISCRETIZATION and BOUNDARY ELEMENTS DISCONTINUITY. \n\n");
				throw new UnsupportedOperationException();
			}

			if (DOMAIN_ELEMENTS_CONTINUITY.equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)	&& !SECOND_BIE_BOUNDARY_FORMULATION.equals(SecondBIEFormulation.NONE)) {
				System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY_ONLY_AT_BOUNDARIES and not select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
				throw new UnsupportedOperationException();
			}

			if (DOMAIN_ELEMENTS_CONTINUITY.equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)	&& SECOND_BIE_DOMAIN_FORMULATION.equals(SecondBIEFormulation.SR)) {
				System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY_ONLY_AT_BOUNDARIES and select SR as SECOND_BIE_DOMAIN_FORMULATION. \n\n");
				throw new UnsupportedOperationException();
			}

			if (DOMAIN_ELEMENTS_CONTINUITY.equals(DomainContinuity.IMPOSE_DISCONTINUITY) && !SECOND_BIE_BOUNDARY_FORMULATION.equals(SecondBIEFormulation.NONE)) {
				System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY and not select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
				throw new UnsupportedOperationException();
			}

			if (DOMAIN_ELEMENTS_CONTINUITY.equals(DomainContinuity.IMPOSE_DISCONTINUITY) && SECOND_BIE_DOMAIN_FORMULATION.equals(SecondBIEFormulation.SR)) {
				System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY and select SR as SECOND_BIE_DOMAIN_FORMULATION. \n\n");
				throw new UnsupportedOperationException();
			}

			if (DOMAIN_ELEMENTS_CONTINUITY.equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN) && SECOND_BIE_BOUNDARY_FORMULATION.equals(SecondBIEFormulation.NONE)) {
				System.out.print("\n You better not IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN and select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
				throw new UnsupportedOperationException();
			}



		}




		if (ANALYSIS.equals(SolutionSelector.STATIC_EQUILIBRIUM_PATH) && METHOD.equals(MethodSelector.BEM)) {

			if (!DOMAIN_DISCRETIZATION) {
				System.out.print("\nYou should allow domain discretization for non-linear analysis. \n\n");
				throw new UnsupportedOperationException();
			}

			if (ASSEMBLER.equals(AssemblerSelector.EXPLICIT)) {
				System.out.print("\nThe explicit assembler may not be ready for this non-linear analysis. \n\n");
				throw new UnsupportedOperationException();
			}

			if (ITERATIVE_STRATEGY.equals(IterativeStrategySelector.NONE)) {
				System.out.print("\nYou should choose an iterative strategy for non-linear analysis. \n\n");
				throw new UnsupportedOperationException();
			}

		}


		if (!NON_LINEAR_INITIAL_FIELD.equals(Degeneration.IVAR) && !NON_LINEAR_INITIAL_FIELD.equals(Degeneration.DIVAR)) {
			System.out.print("\nUnknown initial field for non-linear analysis. \n\n");
			throw new UnsupportedOperationException();
		}



		return true;

	}

	/**@param model A BemModel.
	 * @return A boolean. */
	public static boolean solveConsistencyChecks(Model model) {

		if (model.getGlobalAnalysisModel() instanceof BemHeatTransfer2D) {

			if (!SECOND_BIE.equals(BemProblemDriver.NONE)) {
				System.out.print("\n BemHeatTransfer2D supports NONE second BIE. \n\n");
				throw new UnsupportedOperationException();
			}

		}

		if (model.getGlobalAnalysisModel() instanceof BemPlateReissnerMindlin) {

			if (!SECOND_BIE.equals(SecondBIESelector.NONE) && !SECOND_BIE.equals(SecondBIESelector.DIVBIE)) {
				System.out.print("\n BemPlateReissnerMindlin, for now, should have NONE or DUAL_INTERNAL_VARIABLE as second BIE. \n\n");
				throw new UnsupportedOperationException();
			}

			if (!SECOND_BIE.equals(SecondBIESelector.NONE) && !SECOND_BIE_BOUNDARY_FORMULATION.equals(SecondBIEFormulation.NONE)) {
				System.out.print("\n BemPlateReissnerMindlin, for now, should have NONE as second BIE boundary formulation. \n\n");
				throw new UnsupportedOperationException();
			}

			if (!SECOND_BIE.equals(SecondBIESelector.NONE) && !SECOND_BIE_DOMAIN_FORMULATION.equals(SecondBIEFormulation.C)) {
				System.out.print("\n BemPlateReissnerMindlin, for now, should have CLASSICAL as second BIE domain formulation. \n\n");
				throw new UnsupportedOperationException();
			}

			if (!FIRST_BIE_BOUNDARY_FORMULATION.equals(BemProblemDriver.INDIRECTCPV)) {
				System.out.print("\n BemPlateReissnerMindlin, for now, should be solved only with INDIRECTCPV as first BIE formulation for boundary evaluation. \n\n");
				throw new UnsupportedOperationException();
			}

			if (!FIRST_BIE_DOMAIN_FORMULATION.equals(BemProblemDriver.CLASSICAL)) {
				System.out.print("\n BemPlateReissnerMindlin, for now, should be solved only with CLASSICAL as first BIE formulation for domain evaluation. \n\n");
				throw new UnsupportedOperationException();
			}
		}

		return true;

	}

	/**
	 * Inner class.
	 *
	 */
	public enum MethodSelector {
		BEM, FEM;
	}

	/**
	 * Inner class.
	 *
	 */
	public enum FirstBIEFormulation {
		C, ICPV, SR, NONE;
	}

	/**
	 * Inner class.
	 *
	 */
	public enum FirstBIESelector {
		SBIE;
	}

	/**
	 * Inner class.
	 *
	 */
	public enum SecondBIEFormulation {
		C, BR, SR, NONE;
	}

	/**
	 * Inner class.
	 *
	 */
	public enum SecondBIESelector {
		IVBIE, DIVBIE, NONE;
	}

	/**
	 * Inner class.
	 *
	 */
	public enum BoundaryContinuity {
		IMPOSE_CONTINUITY, IMPOSE_DISCONTINUITY, IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS, AS_DEFINED_BY_MODEL;
	}

	/**
	 * Inner class.
	 *
	 */
	public enum DomainContinuity {
		IMPOSE_CONTINUITY, IMPOSE_DISCONTINUITY, IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES, IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN, AS_DEFINED_BY_MODEL;
	}

}