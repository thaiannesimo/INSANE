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
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.FMBMCarreiraIngraffea;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.preDefinedModels.meshing.LineMeshing;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshing.StrayNodes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**  */
public class BEM_RectangularStrip4  extends BEMModelInstance {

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

	private static BEM_RectangularStrip4Loads load = BEM_RectangularStrip4Loads.UNIFORM_DOMAIN_STRESS_I;

	// ----------------------------------------------

	/**  */
	public enum BEM_RectangularStrip4Loads {
		UNIFORM_TRACTION_I, UNIFORM_DOMAIN_STRESS_I, CUSTOMIZED;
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


	/**@param pload A Load.
	 * @param pq A double. */
	public static void setModelLoadParameters(BEM_RectangularStrip4Loads pload, double pq) {

		a = 1.0;
		load = pload;
		q = pq;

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
			model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, 0.5 * a);
			model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, matvonParameters[0]);

			HardeningLawLinear vlinear1 = new HardeningLawLinear();
			vlinear1.setInelaticModulus(matvonParameters[1]);
			((ElastoPlasticMaterial) model.getMaterialsList().get(0)).setInelasticLaw(vlinear1);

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
	public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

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

		edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_TF, d, a, nunFactorlessElementsH, Shapes.LINEAR));
		edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FT, a, b, nunFactorlessElementsL, Shapes.LINEAR));
		edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, b, c, nunFactorlessElementsH, Shapes.LINEAR));
		edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FF, c, d, nunFactorlessElementsL, Shapes.LINEAR));

		BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

		// ------------------------------------

		bemMesh.add(boundaryI);

	}

	@Override
	public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

		BemModel model = bemMesh.get(0).getModel();
		 ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

		switch (load) {

		case CUSTOMIZED:

			// -----------------------------------------------------------------------------------

			double[] dLoad1 = new double[] {q, 0.0};
			BEMLoadings.dLoad(dLoad1, Geometry.getGeometryEdge("C", edgesGeometryI), model);

			// -----------------------------------------------------------------------------------

			//double[] dLoad2 = new double[] {0.0, -175.0};
			//Loadings.dLoad(dLoad2, Geometry.getGeometryEdge("C", edgesGeometryI), model);

			// -----------------------------------------------------------------------------------

			//double[] dDisp1 = new double[] {2.0, 0.0};
			//Loadings.dDisp(dDisp1, Geometry.getGeometryEdge("C", edgesGeometryI), model);

			// -----------------------------------------------------------------------------------

			//double[] qLoad = new double[] { q, 2 * q, 0.0 };
			//BEMLoadings.intConstLoad(qLoad, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);


//		double [] qLoad = new double[] { q, 2*q, 0.0};
//		BEMLoadings.intConstLoad(qLoad, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

			// -----------------------------------------------------------------------------------


			//double [] qLoad = new double[] { 1.0, -0.2, 0.0};
			//BEMLoadings.intConstLoad(qLoad, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

			// -----------------------------------------------------------------------------------

			//double [] qLoad = new double[] { 1E1 * q, 0.0};
			//BEMLoadings.intConstLoad(qLoad, model, BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

			// -----------------------------------------------------------------------------------

			//		double xCenterCoord = 0.50 * length;
			//		double yCenterCoord = 0.50 * height;
			//
			//		Integer sizeFactor = this.getSizeFactor();
			//
			//		double qp = 5.0e5;

			// (* Changing size 4Q internal cell. *)

			//		double hql = 0.50 * length / sizeFactor.doubleValue();
			//		double lql = 0.50 * height / sizeFactor.doubleValue();
			//		double qql = qp / (lql * hql);
			//
			//		double [] qlLoad = new double[] { +qql, 0.0 };
			//		double [][] qlLoads = new double [][] { qlLoad, qlLoad, qlLoad, qlLoad };
			//
			//		IPoint3d qlp1 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord - hql / 2.0);
			//		IPoint3d qlp2 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord - hql / 2.0);
			//		IPoint3d qlp3 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord + hql / 2.0);
			//		IPoint3d qlp4 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord + hql / 2.0);
			//		IPoint3d[] qlCoords = new IPoint3d[] {qlp1, qlp2, qlp3, qlp4};
			//
			//		Loadings.intLoad(qlLoads, qlCoords, model, BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

			// (* Equivalent limiting state: BU1 internal cell. *)

			//		double [] pLoad = new double[] { qp, 0.0 };
			//		double [][] pLoads = new double [][] {pLoad};
			//
			//		IPoint3d p = new IPoint3d(xCenterCoord, yCenterCoord);
			//		IPoint3d[] pCoords = new IPoint3d[] {p};
			//		Loadings.intLoad(pLoads, pCoords, model, BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

			// -----------------------------------------------------------------------------------
			// -----------------------------------------------------------------------------------

			//model.setConstantDomainLoad(true);
			//model.setConstantDomainLoadValue(new IVector(new double[] { 1E1 * q, 0.0}));

			// -----------------------------------------------------------------------------------


			break;

		case UNIFORM_TRACTION_I:  // Must not be altered.

			double[] dLoad = new double[] {q, 0.0};
			BEMLoadings.dLoad(dLoad, Geometry.getGeometryEdge("C", edgesGeometryI), model);

			break;

		case UNIFORM_DOMAIN_STRESS_I: // Must not be altered.

			double[] qLoad = new double[] { q, 2 * q, 0.0 };
			BEMLoadings.intConstLoad(qLoad, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

			break;

		default:
			break;
		}

	}

	@Override
	public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

		ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
		ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

		// ------------------------------------

		GeometryEdge rA = Geometry.getGeometryEdge("A", edgesGeometryI);
		GeometryEdge rB = Geometry.getGeometryEdge("B", edgesGeometryI);
		GeometryEdge rC = Geometry.getGeometryEdge("C", edgesGeometryI);
		GeometryEdge rD = Geometry.getGeometryEdge("D", edgesGeometryI);

		AreaMeshingLayer initialLayer = new AreaMeshingLayer(rD.getElementsList());
		AreaMeshingLayer rightLayer = new AreaMeshingLayer(rA.getElementsList());
		AreaMeshingLayer finalLayer = new AreaMeshingLayer(rB.getElementsList());
		AreaMeshingLayer leftLayer = new AreaMeshingLayer(rC.getElementsList());

		GeometrySurface faceA = new GeometrySurface("sA", initialLayer, rightLayer, finalLayer, leftLayer, rA.getElementType());

		surfacesGeometryI.add(faceA);

		// ------------------------------------

	}

	@Override
	public void setUpInternalControlNodesForTests(BemModel model) {

		ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

		IPoint3d al = new IPoint3d(0.0,  height / 2.0);
		IPoint3d bm = new IPoint3d(length / 2.0, height / 2.0);
		IPoint3d ar = new IPoint3d(length,  height / 2.0);

		IPoint3d rd = new IPoint3d(length / 2.0, 0.0);
		IPoint3d sm = new IPoint3d(length / 2.0, height / 2.0);
		IPoint3d ru = new IPoint3d(length / 2.0, height);

		internalNodesGeometricElements.add(new GeometryLine("HL", al, bm));
		internalNodesGeometricElements.add(new GeometryLine("HR", ar, bm));
		internalNodesGeometricElements.add(new GeometryLine("VD", rd, sm));
		internalNodesGeometricElements.add(new GeometryLine("VU", ru, sm));

		StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);
		//StrayNodes.meshGeometricElementsForInternalControlPointsEvenly(10, model, internalNodesGeometricElements);

	}

	@Override
	public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

		ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

		LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("A", edgesGeometryI), Solver.getBoundaryLambda(), Solver.getBoundaryLambda(), 1.0);
		LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("B", edgesGeometryI), 1.0, Solver.getBoundaryLambda(), Solver.getBoundaryLambda());
		LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("C", edgesGeometryI), Solver.getBoundaryLambda());
		LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("D", edgesGeometryI), Solver.getBoundaryLambda());

	}

		@Override
		public void setDifferentMaterialOnNodesDgn(BemModel model) {
	
	
			IPoint3d c = new IPoint3d(0.5 * length, 0.5 * height);
			double radius = 0.25 * height;
	
	
	
			ListIterator<Node> nodesList = model.getNodesList().listIterator();
			while (nodesList.hasNext()) {
	
				BemNode node = (BemNode) nodesList.next();
	
	
				if (node.getPoint().distance(c) < radius) {
	
					if(model.getMaterialsList().get(1) != null) {
	
						AnalysisModel am = model.getGlobalAnalysisModel();
						Material mat = model.getMaterialsList().get(1);
	
						PrescribedDegeneration dgn = new PrescribedDegeneration();
						dgn.setOriginalLabel("PrescribedDegeneration");
						dgn.setMaterial(mat);
						Representation rep = new Representation(model.getConstitutiveModelsList().get(0), am);
						rep.init();
						rep.setCartesianCoords(node.getPoint());
						rep.getCm().init(rep.getPreviousVariables(), rep.getConstitutiveVariables(), am, mat);
						dgn.setRepresentation(rep);
	
						node.setDgn(dgn);
	
					}
	
	
				}
	
	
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
