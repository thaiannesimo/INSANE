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

package br.ufmg.dees.insane.preDefinedModels.modelsfem;


import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.FMBMCarreiraIngraffea;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.FEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshingfem.FemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**  */
public class FEM_RectangularStrip4  extends FEMModelInstance {

	// ----------------------------------------------

	private static double a = 1.0;

	private static double dE = 20000.0 * a;
	private static double dNu = 0.2;

	private static Double length = 1.0 * a;
	private static Double height = 1.0 * a;

	private static int nunFactorlessElementsL = 1;
	private static int nunFactorlessElementsH = 1;

	private static double q = 1.0 * a;

	private static double[] matvonParameters = new double[] { 2. * a, -0.1 * dE };

	private static String[] dispCtrlParameters = new String[] { "2", "1", "0.001" };

	// ----------------------------------------------

	private static FEM_RectangularStrip4Loads load = FEM_RectangularStrip4Loads.UNIFORM_TRACTION_I;

	// ----------------------------------------------
	// ----------------------------------------------

	/**  */
	public enum FEM_RectangularStrip4Loads {
		UNIFORM_TRACTION_I, CUSTOMIZED;
	}

	/**@param pdE A double.
	 * @param pdNu A double.
	 * @param pmatvonParameters A double. */
	public static void setModelMaterialParameters(double pdE, double pdNu, double[] pmatvonParameters) {

		a = 1.0;
		dE = pdE;
		dNu = pdNu;
		matvonParameters = pmatvonParameters;

	}

	/**@param plength A double.
	 * @param pheight A double. */
	public static void setModelDimensionsParameters(double plength, double pheight) {

		a = 1.0;
		length = plength;
		height = pheight;

	}

	/** @param pnunFactorlessElementsL A int.
	 * @param pnunFactorlessElementsH A int. */
	public static void setModelDircretizationParameters(int pnunFactorlessElementsL, int pnunFactorlessElementsH) {

		a = 1.0;
		nunFactorlessElementsL = pnunFactorlessElementsL;
		nunFactorlessElementsH = pnunFactorlessElementsH;

	}

	/**@param node A double.
	 * @param direction A double.
	 * @param value A double. */
	public static void setModelDispCtrlParameters(String node, String direction, String value) {

		dispCtrlParameters = new String[] {node, direction, value};

	}

	// ----------------------------------------------
	// ----------------------------------------------

	@Override
	public void setModelIdentification(Model model) {

		model.setLabel(model.getLabel() + "_"
				+ "b" + length.intValue()
				+ "h" + height.intValue());

		setFactorLessCode("" + nunFactorlessElementsL + nunFactorlessElementsH);

	}

	@Override
	public void setUpModelParameters(Model model) {

		model.setGlobalAnalysisModel(new PlaneStress());
		model.setLabel(this.getClass().getSimpleName());

	}

	@Override
	public boolean setUpMaterialParameters(Model model) {

		if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
			model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
			model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
			return true;
		}

		if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {

			model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
			model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
			model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, matvonParameters[0]);

			HardeningLawLinear vlinear1 = new HardeningLawLinear();
			vlinear1.setInelaticModulus(matvonParameters[1]);
			((ElastoPlasticMaterial) model.getMaterialsList().get(0)).setInelasticLaw(vlinear1);

			//-------------------------------------------------

			model.getMaterialsList().get(1).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
			model.getMaterialsList().get(1).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
			model.getMaterialsList().get(1).setMaterialValues(ElastoPlasticMaterial.YIELDING, 0.5 * a);

			HardeningLawLinear vlinear2 = new HardeningLawLinear();
			vlinear2.setInelaticModulus(-0.09 * dE);
			((ElastoPlasticMaterial) model.getMaterialsList().get(1)).setInelasticLaw(vlinear2);

			return true;

		}

		if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS)) {
			model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
			model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
			model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.E0, dE);
			model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.ALPHA_T, 0.95);
			model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.BETHA_T, 10000.0);
			model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.ALPHA_C, 1.0);
			model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.BETHA_C, 3000.0);
			model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.KAPPA_0, 0.0001);
			return true;
		}

		if (Solver.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
			model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
			model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.E0, dE);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.F_C, 20.0);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.F_T, 2.0);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.E_T, 0.0);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.E_C, 0.02);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.GF, 0.00002);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.H, 0.05);
			model.getMaterialsList().get(0).setMaterialValues(FMBMCarreiraIngraffea.BTH, 0.05);
			return true;
		}

		return false;

	}

	@Override
	public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh, Integer discretizationFactor) {

		// ------------------------------------

		ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

		GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(0.0, 0.0));
		GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(length, 0.0));
		GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(length, height));
		GeometryCorner d = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0, height));

		cornersGeometryI.add(a);
		cornersGeometryI.add(b);
		cornersGeometryI.add(c);
		cornersGeometryI.add(d);

		ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

		GeometryEdge edgeA = new GeometryLine("A", Mesh.BPV_TF, d, a, nunFactorlessElementsH, Shapes.LINEAR);
		GeometryEdge edgeB = new GeometryLine("B", Mesh.BPV_FT, a, b, nunFactorlessElementsL, Shapes.LINEAR);
		GeometryEdge edgeC = new GeometryLine("C", Mesh.BPV_FF, b, c, nunFactorlessElementsH, Shapes.LINEAR);
		GeometryEdge edgeD = new GeometryLine("D", Mesh.BPV_FF, c, d, nunFactorlessElementsL, Shapes.LINEAR);

		edgesGeometryI.add(edgeA);
		edgesGeometryI.add(edgeB);
		edgesGeometryI.add(edgeC);
		edgesGeometryI.add(edgeD);

		ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

		GeometrySurface faceABCD = new GeometrySurface("ifaceABCD", Mesh.BPV_FF, edgeA, edgeB, edgeC, edgeD, +1, +1, +1, +1);

		surfacesGeometryI.add(faceABCD);

		FemMesh boundaryI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

		femMesh.add(boundaryI);

	}

	@Override
	public void setUpLoadings(ArrayList<FemMesh> mesh) {

		Model model = mesh.get(0).getModel();

		switch (load) {

		case CUSTOMIZED: // Do all changes and tests in loading conditions here:

			// -----------------------------------------------------------------------------------
			// -----------------------------------------------------------------------------------

			break;

		case UNIFORM_TRACTION_I:  // ATTENTION: The following code should not be altered. New loads should be implemented above in the CUSTOMIZED case.

			double[] dLoadUTp = new double[] {+q, 0.0};

			FEMLoadings.applyConstantLoadOnEdge(dLoadUTp, Geometry.getGeometryEdge("C", mesh.get(0).getEdgesGeometry()), model);

			break;

		default:
			break;
		}

	}

	@Override
	public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

		if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {

			String nodeControl = dispCtrlParameters[0];
			int directionControl = Integer.parseInt(dispCtrlParameters[1]);
			double dispTotalFactor = Double.parseDouble(dispCtrlParameters[2]) * a;

			IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);
			return true;

		}

		if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL)) {
			double strainTotalFactor = -0.1;
			String nodeControl = "2";
			IVector mC = new IVector(3);
			mC.setElement(1, 1.0);
			IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, nodeControl, mC, solution);
			return true;
		}

		if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_GENERALIZED_CONTROL)) {
			double loadFactor = 19.1 * a; //19.13425
			IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
			return true;
		}
		if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_CYLINDRICAL)) {
			double loadFactor = 0.0217 * a;
			IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
			return true;
		}
		if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_INITIAL_ORTHOGONAL)) {
			double loadFactor = 0.0188 * a;
			IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
			return true;
		}

		return false;
	}

}
