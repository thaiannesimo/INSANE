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

package br.ufmg.dees.insane.preDefinedModels.modelsbem;


import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshing.StrayNodes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class BEM_RectangularStrip1  extends BEMModelInstance {

	// ----------------------------------------------

	private static double a = 1000.0;

	private static double dE = 1000.0 * a;
	private static double dNu = 0.2;

	private static Double length = 3.0 * a;
	private static Double height = 1.0 * a;

	private static int nunFactorlessElementsL = 3;
	private static int nunFactorlessElementsH = 1;

	private static double q = 1.0 * a;

	private static double[] matvonParameters = new double[] { 0.5 * a, 0.1 * dE };

	private static String[] dispCtrlParameters = new String[] { "2", "2", "-0.0022" };

	// ----------------------------------------------

	private static BEM_RectangularStrip1Loads load = BEM_RectangularStrip1Loads.PURE_BENDING_I;

	// ----------------------------------------------
	// ----------------------------------------------

	/**  */
	public enum BEM_RectangularStrip1Loads {
		CUSTOMIZED, UNIFORM_TRACTION_I, PURE_BENDING_I, UNIFORM_DOMAIN_STRESS_I;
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
	public void setModelIdentification(BemModel model) {

		model.setLabel(model.getLabel() + "_"
				+ "b" + length.intValue()
				+ "h" + height.intValue());

		setFactorLessCode("" + nunFactorlessElementsL + nunFactorlessElementsH);

	}

	@Override
	public void setUpModelParameters(BemModel model) {

		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		pd.setFundamentalSolution(new Kelvin2DPlaneStress());
		model.setGlobalAnalysisModel(new BemPlaneStress());

		model.setLabel(this.getClass().getSimpleName());

	}

	@Override
	public boolean setUpMaterialParameters(BemModel model) {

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

			return true;

		}

		return false;

	}

	@Override
	public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

		// ---------------------------------------------------------------------------------------------------------------
		// ATTENTION: The essential boundary conditions should not be changed here.
		// If there is an interest in running a similar problem with different essential boundary conditions
		// it is recommended to duplicate this class and change the copy only.
		// ---------------------------------------------------------------------------------------------------------------

		// Instantiating geometry corners:

		ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
		GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FF, new IPoint3d(0.0 * length, 0.0 * height)); cornersGeometryI.add(a);
		GeometryCorner b = new GeometryCorner("b", Mesh.BPV_TF, new IPoint3d(0.5 * length, 0.0 * height)); cornersGeometryI.add(b);
		GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(1.0 * length, 0.0 * height)); cornersGeometryI.add(c);
		GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FT, new IPoint3d(1.0 * length, 0.5 * height)); cornersGeometryI.add(d);
		GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d(1.0 * length, 1.0 * height)); cornersGeometryI.add(e);
		GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.5 * length, 1.0 * height)); cornersGeometryI.add(f);
		GeometryCorner g = new GeometryCorner("g", Mesh.BPV_FF, new IPoint3d(0.0 * length, 1.0 * height)); cornersGeometryI.add(g);
		GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FT, new IPoint3d(0.0 * length, 0.5 * height)); cornersGeometryI.add(h);

		GeometryCorner i = new GeometryCorner("i", new IPoint3d(0.5 * length, 0.5 * height)); cornersGeometryI.add(i);

		// Instantiating geometry edges:

		ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
		GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR); edgesGeometryI.add(edgeAB);
		GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, nunFactorlessElementsL, Shapes.LINEAR); edgesGeometryI.add(edgeBC);
		GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, nunFactorlessElementsH, Shapes.LINEAR); edgesGeometryI.add(edgeCD);
		GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, nunFactorlessElementsH, Shapes.LINEAR); edgesGeometryI.add(edgeDE);
		GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_FF, e, f, nunFactorlessElementsL, Shapes.LINEAR); edgesGeometryI.add(edgeEF);
		GeometryEdge edgeFG = new GeometryLine("edgeFG", Mesh.BPV_FF, f, g, nunFactorlessElementsL, Shapes.LINEAR); edgesGeometryI.add(edgeFG);
		GeometryEdge edgeGH = new GeometryLine("edgeGH", Mesh.BPV_FF, g, h, nunFactorlessElementsH, Shapes.LINEAR); edgesGeometryI.add(edgeGH);
		GeometryEdge edgeHA = new GeometryLine("edgeHA", Mesh.BPV_FF, h, a, nunFactorlessElementsH, Shapes.LINEAR); edgesGeometryI.add(edgeHA);

		GeometryEdge iEdgeHI = new GeometryLine("iEdgeHI", h, i, nunFactorlessElementsL, Shapes.LINEAR); edgesGeometryI.add(iEdgeHI);
		GeometryEdge iEdgeID = new GeometryLine("iEdgeID", i, d, nunFactorlessElementsL, Shapes.LINEAR); edgesGeometryI.add(iEdgeID);
		GeometryEdge iEdgeBI = new GeometryLine("iEdgeBI", b, i, nunFactorlessElementsH, Shapes.LINEAR); edgesGeometryI.add(iEdgeBI);
		GeometryEdge iEdgeIF = new GeometryLine("iEdgeIF", i, f, nunFactorlessElementsH, Shapes.LINEAR); edgesGeometryI.add(iEdgeIF);

		// Instantiating geometry surfaces:

		ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
		GeometrySurface iSurfaceABIH = new GeometrySurface("iSurfaceABIH", edgeAB, iEdgeBI, iEdgeHI, edgeHA, +1, +1, -1, +1); surfacesGeometryI.add(iSurfaceABIH);
		GeometrySurface iSurfaceBCDI = new GeometrySurface("iSurfaceBCDI", edgeBC, edgeCD, iEdgeID, iEdgeBI, +1, +1, -1, -1); surfacesGeometryI.add(iSurfaceBCDI);
		GeometrySurface iSurfaceHIFG = new GeometrySurface("iSurfaceHIFG", iEdgeHI, iEdgeIF, edgeFG, edgeGH, +1, +1, +1, +1); surfacesGeometryI.add(iSurfaceHIFG);
		GeometrySurface iSurfaceIDEF = new GeometrySurface("iSurfaceIDEF", iEdgeID, edgeDE, edgeEF, iEdgeIF, +1, +1, +1, -1); surfacesGeometryI.add(iSurfaceIDEF);

		// Instantiating geometry to mesh:

		BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
		bemMesh.add(toMeshI);

	}

	@Override
	public void setParticularBoundaryConditions(ArrayList<BemMesh> boundaryMesh) {

		// ---------------------------------------------------------------------------------------------------------------
		// ATTENTION: The essential boundary conditions should not be changed here.
		// If there is an interest in running a similar problem with different essential boundary conditions
		// it is recommended to duplicate this class and change the copy only.
		// ---------------------------------------------------------------------------------------------------------------

		BemModel model = boundaryMesh.get(0).getModel();

		BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.5 * length, 0.0 * height), Mesh.BPV_TF);
		BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_FT);
		BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.5 * length, 1.0 * height), Mesh.BPV_TF);
		BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_FT);

	}

	@Override
	public void setUpLoadings(ArrayList<BemMesh> mesh) {

		BemModel model = mesh.get(0).getModel();

		switch (load) {

		case CUSTOMIZED: // Do all changes and tests in loading conditions here:

			// -----------------------------------------------------------------------------------
			// -----------------------------------------------------------------------------------

			break;

		case UNIFORM_TRACTION_I:  // ATTENTION: Should not be altered.

			double[] dLoadUTp = new double[] {+q, 0.0};
			double[] dLoadUTm = new double[] {-q, 0.0};

			BEMLoadings.applyConstantLoad(dLoadUTm, Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
			BEMLoadings.applyConstantLoad(dLoadUTm, Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
			BEMLoadings.applyConstantLoad(dLoadUTp, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
			BEMLoadings.applyConstantLoad(dLoadUTp, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

			break;

		case PURE_BENDING_I:  // ATTENTION: Should not be altered.

			double[] pbILoadPBp = new double[] {+q, 0.};
			double[] pbILoadPBn = new double[] {0., 0.};
			double[] pbILoadPBm = new double[] {-q, 0.};

			BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBp, pbILoadPBn, Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
			BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBn, pbILoadPBm, Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
			BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBp, pbILoadPBn, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
			BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBn, pbILoadPBm, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

			break;

		case UNIFORM_DOMAIN_STRESS_I: // ATTENTION: Should not be altered.

			double[] qLoadUDS = new double[] {q, 2. * q, 0.};
			BEMLoadings.intConstLoad(qLoadUDS, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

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

		return false;
	}

	@Override
	public void setUpInternalControlNodesForTests(BemModel model) {

		ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

		IPoint3d p1 = new IPoint3d(0.25 * length, height / 2.);
		IPoint3d p2 = new IPoint3d(0.75 * length, height / 2.);

		internalNodesGeometricElements.add(new GeometryLine("HL", p1, p2));

		StrayNodes.meshGeometricElementsForInternalControlPointsEvenly(2, model, internalNodesGeometricElements);

	}

}
