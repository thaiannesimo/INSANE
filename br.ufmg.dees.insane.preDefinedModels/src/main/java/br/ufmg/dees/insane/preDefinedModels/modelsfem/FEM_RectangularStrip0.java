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
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.DamageLawExponential;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.FEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.LineMeshing;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingfem.FemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class FEM_RectangularStrip0 extends FEMModelInstance {

	private static double dE = 20000.0;
	private static double dNu = 0.2;

	// ----------------------------------------------

	private static Double length = 12000.0;
	private static Double height = 1000.0;

	private static Double q = 1.0;

	// ----------------------------------------------

	private static int nunFactorlessElementsL = 4;
	private static int nunFactorlessElementsH = 1;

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
		
		if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
			model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
			model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
			
			DamageLawExponential dLaw1 = new DamageLawExponential();
			dLaw1.setKappa(0.00011);
			dLaw1.setAlpha(0.99);
			dLaw1.setBetha(1500.0);
			((MazarsLemaitreMaterial) model.getMaterialsList().get(0)).setDamageLaw(dLaw1);
			
			model.getMaterialsList().get(1).setMaterialValues(Material.ELASTICITY, dE);
			model.getMaterialsList().get(1).setMaterialValues(Material.POISSON, dNu);
			
			DamageLawExponential dLaw2 = new DamageLawExponential();
			dLaw2.setKappa(0.00008);
			dLaw2.setAlpha(0.99);
			dLaw2.setBetha(1500.0);
			((MazarsLemaitreMaterial) model.getMaterialsList().get(1)).setDamageLaw(dLaw2);
			
			return true;
		}

		return false;

	}

	@Override
	public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh, Integer discretizationFactor) {

		ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

		GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TF, new IPoint3d(0.0, 0.0));
		GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(length, 0.0));
		GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(length, height));
		GeometryCorner d = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0, height));

		cornersGeometryI.add(a);
		cornersGeometryI.add(b);
		cornersGeometryI.add(c);
		cornersGeometryI.add(d);

		ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
		
		GeometryEdge edgeA = new GeometryLine("A", Mesh.BPV_TF, d, a, nunFactorlessElementsH, Shapes.LINEAR);
		GeometryEdge edgeB = new GeometryLine("B", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR);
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
	public void setUpLoadings(ArrayList<FemMesh> femMesh) {

		Model model = femMesh.get(0).getModel();

		// ------------------------------------

		double[] dLoad = new double[] {q, 0.0};
		FEMLoadings.dConstantLoad(dLoad, Geometry.getGeometryEdge("C", femMesh.get(0).getEdgesGeometry()), model);

		// ------------------------------------

	}

	
	@Override
	public void setDifferentMaterial(Model model) {
		
		double dx = 0.0323;
		
		double xi = (length / 2.0) - (length * dx);
		double xf = (length / 2.0) + (length * dx);
	
		ListIterator<Node> nodesList = model.getNodesList().listIterator();
		while (nodesList.hasNext()) {

			Node node = nodesList.next();
			
			if (node.getPoint().getX() > xi && node.getPoint().getX() < xf) {
			
				ArrayList<Element> ne = FemMesh.getNodeElements(model, node);
			
				for (Element e : ne) {

				if (model.getMaterialsList().get(1) != null) {

					PrescribedDegeneration dgn = new PrescribedDegeneration();
					dgn.setOriginalLabel("PrescribedDegeneration");
					dgn.setMaterial(model.getMaterialsList().get(1));
					e.getDegenerations().clear();
					e.addDegeneration(dgn);
					
				}
	
			}
			
			}
	
		}

	}
	
	@Override
	public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

		if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
			double dispTotalFactor = 6.0;
			String nodeControl = "2";
			int directionControl = 1;
			IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);
			return true;
		}

		return false;
	}
	
	@Override
	public void setParticularBoundaryConditions(ArrayList<FemMesh> femMesh) {

		FemMesh meshI = femMesh.get(0);
		Model model = meshI.getModel();

		FemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, height / 2), Mesh.BPV_TT);
		FemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(length, height / 2), Mesh.BPV_FT);

	}

}


