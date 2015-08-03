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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.BEMDegenerationForCSDA;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** This class represents the three point bending by Petersson, 1981. */
public class BEM_CSDA_ex02 extends BEMModelInstance {

	private static double dE = 30000.0;
	private static double dNu = 0.2;
	
	private static double ft = 3.33;
	private static double gf = 0.124;

	private static Double l = 2000.0;
	private static Double h = 200.0;
	private static double w = 5.0;
	private static double a = 100.0;
	private static double b = 500.0;
	private static double t = 50.0;
	private static double notchTip = 1.0 * w;
	private static double supSize = 0.2 * w;
	private static double loadSize = 1.0 * w;
	private static double crackEndMeshTransition = 0.5 * w;
	
	private static int neL = 5;
	private static int neH = 2;
	private static int neB = 20;
	private static int neA = 5;
	private static int neWv = 30;
	private static int neWh = 1;
	private static int neLoad = 2;

	private static double q = 1000.0;

	private static Double[] dispCtrlParameters = new Double[] { 85., 2., -1.0 };

	// ---------------------------------------------------------------------------------------------------------------
	// ---------------------------------------------------------------------------------------------------------------
	// ---------------------------------------------------------------------------------------------------------------

	@Override
	public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {
		
		// Instantiating geometry corners:

		ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
		
		GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, new IPoint3d(-0.5 * l, -0.5 * h)); cornersGeometryI.add(c01);
//		GeometryCorner s01 = new GeometryCorner("s01", Mesh.BPV_TT, new IPoint3d(-0.5 * l + supSize, -0.5 * h)); cornersGeometryI.add(s01);
		GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(-0.5 * w - b, -0.5 * h)); cornersGeometryI.add(c02);
		GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(-0.5 * w, -0.5 * h)); cornersGeometryI.add(c03);
		GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(-0.5 * notchTip, -0.5 * h + a)); cornersGeometryI.add(c04);
		GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(+0.5 * notchTip, -0.5 * h + a)); cornersGeometryI.add(c05);
		GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(+0.5 * w, -0.5 * h)); cornersGeometryI.add(c06);
		GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(+0.5 * w + b, -0.5 * h)); cornersGeometryI.add(c07);
//		GeometryCorner s02 = new GeometryCorner("s02", Mesh.BPV_FT, new IPoint3d(+0.5 * l - supSize, -0.5 * h)); cornersGeometryI.add(s02);
		GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FT, new IPoint3d(+0.5 * l, -0.5 * h)); cornersGeometryI.add(c08);
		GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(+0.5 * l, +0.5 * h)); cornersGeometryI.add(c09);
		GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(+0.5 * w + b, +0.5 * h)); cornersGeometryI.add(c10);
		GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d(+0.5 * loadSize, +0.5 * h)); cornersGeometryI.add(c11);
		GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(-0.5 * loadSize, +0.5 * h)); cornersGeometryI.add(c12);
		GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(-0.5 * w - b, +0.5 * h)); cornersGeometryI.add(c13);
		GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(-0.5 * l, +0.5 * h)); cornersGeometryI.add(c14);
		
		GeometryCorner c15 = new GeometryCorner("c15", new IPoint3d(-0.5 * w - b, -0.5 * h + a)); cornersGeometryI.add(c15);
		GeometryCorner c16 = new GeometryCorner("c16", new IPoint3d(+0.5 * w + b, -0.5 * h + a)); cornersGeometryI.add(c16);
		GeometryCorner c17 = new GeometryCorner("c17", new IPoint3d(-0.5 * w - b, +0.5 * h - crackEndMeshTransition)); cornersGeometryI.add(c17);
		GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d(-0.5 * notchTip, +0.5 * h - crackEndMeshTransition)); cornersGeometryI.add(c18);
		GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d(+0.5 * notchTip, +0.5 * h - crackEndMeshTransition)); cornersGeometryI.add(c19);
		GeometryCorner c20 = new GeometryCorner("c20", new IPoint3d(+0.5 * w + b, +0.5 * h - crackEndMeshTransition)); cornersGeometryI.add(c20);

		// Instantiating geometry edges:

		ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
		
//		GeometryEdge edgeSupp01 = new GeometryLine("edgeSupp01", Mesh.BPV_TT, c01, s01, 1, Shapes.LINEAR); edgesGeometryI.add(edgeSupp01);
//		GeometryEdge edgeSupp02 = new GeometryLine("edgeSupp02", Mesh.BPV_FT, s02, c08, 1, Shapes.LINEAR); edgesGeometryI.add(edgeSupp02);
		GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC01C02);
		GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC02C03);
		
		GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neA, Shapes.LINEAR); edgesGeometryI.add(edgeC03C04);
		GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neWh, Shapes.LINEAR); edgesGeometryI.add(edgeC04C05);
		GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neA, Shapes.LINEAR); edgesGeometryI.add(edgeC05C06);
//		GeometryEdge edgeC03C06 = new GeometryLine("edgeC03C06", Mesh.BPV_FF, c03, c06, neWh, Shapes.LINEAR); edgesGeometryI.add(edgeC03C06);
		
		GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC06C07);
		GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC07C08);
		GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neH, Shapes.LINEAR); edgesGeometryI.add(edgeC08C09);
		GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC09C10);
		GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC10C11);
		GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neLoad, Shapes.LINEAR); edgesGeometryI.add(edgeC11C12);
		GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC12C13);
		GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC13C14);
		GeometryEdge edgeC14C01 = new GeometryLine("edgeC14C01", Mesh.BPV_FF, c14, c01, neH, Shapes.LINEAR); edgesGeometryI.add(edgeC14C01);	
		
		GeometryEdge edgeC07C16 = new GeometryLine("edgeC07C16", c07, c16, neA, Shapes.LINEAR); edgesGeometryI.add(edgeC07C16);
		GeometryEdge edgeC16C05 = new GeometryLine("edgeC16C05", c16, c05, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC16C05);
		GeometryEdge edgeC04C15 = new GeometryLine("edgeC04C15", c04, c15, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC04C15);
		GeometryEdge edgeC15C02 = new GeometryLine("edgeC15C02", c15, c02, neA, Shapes.LINEAR); edgesGeometryI.add(edgeC15C02);
		GeometryEdge edgeC16C20 = new GeometryLine("edgeC16C20", c16, c20, neWv, Shapes.LINEAR); edgesGeometryI.add(edgeC16C20);
		GeometryEdge edgeC19C05 = new GeometryLine("edgeC19C05", c19, c05, neWv, Shapes.LINEAR); edgesGeometryI.add(edgeC19C05);
		GeometryEdge edgeC17C15 = new GeometryLine("edgeC17C15", c17, c15, neWv, Shapes.LINEAR); edgesGeometryI.add(edgeC17C15);
		GeometryEdge edgeC04C18 = new GeometryLine("edgeC04C18", c04, c18, neWv, Shapes.LINEAR); edgesGeometryI.add(edgeC04C18);
		GeometryEdge edgeC18C17 = new GeometryLine("edgeC18C17", c18, c17, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC18C17);
		GeometryEdge edgeC19C18 = new GeometryLine("edgeC19C18", c19, c18, neWh, Shapes.LINEAR); edgesGeometryI.add(edgeC19C18);
		GeometryEdge edgeC20C19 = new GeometryLine("edgeC20C19", c20, c19, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC20C19);
//		GeometryEdge edgeC20C10 = new GeometryLine("edgeC20C10", c20, c10, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC20C10);
//		GeometryEdge edgeC11C19 = new GeometryLine("edgeC11C19", c11, c19, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC11C19);
//		GeometryEdge edgeC18C12 = new GeometryLine("edgeC18C12", c18, c12, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC18C12);
//		GeometryEdge edgeC13C17 = new GeometryLine("edgeC13C17", c13, c17, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC13C17);
		
//		GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", c03, c04, neA, Shapes.LINEAR); edgesGeometryI.add(edgeC03C04);
//		GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", c04, c05, neWh, Shapes.LINEAR); edgesGeometryI.add(edgeC04C05);
//		GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", c05, c06, neA, Shapes.LINEAR); edgesGeometryI.add(edgeC05C06);
		
		// Instantiating geometry surfaces:

		ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
		
//		GeometrySurface sA = new GeometrySurface("sA", edgeC02C03, edgeC03C04, edgeC04C15, edgeC15C02, +1, +1, +1, +1); surfacesGeometryI.add(sA);
//		GeometrySurface sB = new GeometrySurface("sB", edgeC06C07, edgeC07C16, edgeC16C05, edgeC05C06, +1, +1, +1, +1); surfacesGeometryI.add(sB);
//		GeometrySurface sC = new GeometrySurface("sC", edgeC16C05, edgeC16C20, edgeC20C19, edgeC19C05, -1, +1, +1, +1); surfacesGeometryI.add(sC);
		GeometrySurface sD = new GeometrySurface("sD", edgeC04C05, edgeC19C05, edgeC19C18, edgeC04C18, +1, -1, +1, -1); surfacesGeometryI.add(sD);
//		GeometrySurface sE = new GeometrySurface("sE", edgeC04C15, edgeC04C18, edgeC18C17, edgeC17C15, -1, +1, +1, +1); surfacesGeometryI.add(sE);
//		GeometrySurface sF = new GeometrySurface("sF", edgeC20C19, edgeC20C10, edgeC10C11, edgeC11C19, -1, +1, +1, +1); surfacesGeometryI.add(sF);
//		GeometrySurface sG = new GeometrySurface("sG", edgeC19C18, edgeC11C19, edgeC11C12, edgeC18C12, -1, -1, +1, -1); surfacesGeometryI.add(sG);
//		GeometrySurface sH = new GeometrySurface("sH", edgeC18C17, edgeC18C12, edgeC12C13, edgeC13C17, -1, +1, +1, +1); surfacesGeometryI.add(sH);
//		GeometrySurface sI = new GeometrySurface("sI", edgeC03C06, edgeC05C06, edgeC04C05, edgeC03C04, +1, -1, -1, -1); surfacesGeometryI.add(sI);

		// Instantiating geometry to mesh:

		BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
		bemMesh.add(toMeshI);

	}
	
	@Override
	public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

		BemModel model = mesh.get(0).getModel();
//		BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, +0.5 * h), Mesh.BPV_TF);
		BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * l, -0.5 * h), Mesh.BPV_TT);
		BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * l, -0.5 * h), Mesh.BPV_FT);

	}

	@Override
	public void setUpLoadings(ArrayList<BemMesh> mesh) {

		BemModel model = mesh.get(0).getModel();
		
		double force = q / (loadSize * t);

		double[] dLoad = new double[] {0.0, -1.0 * force};

		BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC11C12", mesh.get(0).getEdgesGeometry()), model);

	}
	
//	@Override
//	public void activateParticularCells(BemModel model) {
//		
//		double tol = notchTip * 0.00001;
//		
//		for (int kA = 0; kA < neA; kA++) {
//			
//			double x1 = (-0.5 * (w / neWh)) - tol;
//			double x2 = (+0.5 * (w / neWh)) + tol;
//			double y1 = (-0.5 * h) + kA * (a / neA) - tol;
//			double y2 = (-0.5 * h) + kA * (a / neA) + tol;
//			
//			for (int i = 0; i < model.getElementsList().size(); i++) {
//				
//				BemElement elem = (BemElement) model.getElementsList().get(i);
//				
//				if (elem.isInternal() && !elem.isActive()) {
//					
//					int count = 0;
//					int lastInc = 0;
//				
//					for (int j = 0; j < elem.getIncidence().size(); j++) {					
//						IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();					
//						if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
//							count++;
//							lastInc = j;
//						}					
//					}
//					
//					if (count > 1) {
//						
//						elem.setActive(true);
//						for (int j = 0; j < elem.getIncidence().size(); j++) {
//							((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
//						}
//						
//						if (elem instanceof BemElementWithEmbeddedDiscont) {							
//								ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
//								if (lastInc == 0) {
//									initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
//								} else {
//									initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
//								}
//								initDiscontEdge.add(elem.getIncidence().get(lastInc));
//								((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
//								((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);						
//						}
//						
//					}
//					
//				}
//				
//			}
//			
//		}
//		
//		for (int kW = 0; kW < neWv; kW++) {
//			
//			double x1 = (-0.5 * (notchTip / neWh)) - tol;
//			double x2 = (+0.5 * (notchTip / neWh)) + tol;
//			double y1 = (-0.5 * h) + a + kW * ((h - a - crackEndMeshTransition) / neWv) - tol;
//			double y2 = (-0.5 * h) + a + kW * ((h - a - crackEndMeshTransition) / neWv) + tol;
//			
//			for (int i = 0; i < model.getElementsList().size(); i++) {
//				
//				BemElement elem = (BemElement) model.getElementsList().get(i);
//				
//				if (elem.isInternal() && !elem.isActive()) {
//					
//					int count = 0;
//					int lastInc = 0;
//				
//					for (int j = 0; j < elem.getIncidence().size(); j++) {					
//						IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();					
//						if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
//							count++;
//							lastInc = j;
//						}					
//					}
//					
//					if (count > 1) {
//						
//						elem.setActive(true);
//						for (int j = 0; j < elem.getIncidence().size(); j++) {
//							((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
//						}
//						
//						if (elem instanceof BemElementWithEmbeddedDiscont) {							
//								ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
//								if (lastInc == 0) {
//									initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
//								} else {
//									initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
//								}
//								initDiscontEdge.add(elem.getIncidence().get(lastInc));
//								((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
//								((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);						
//						}
//						
//					}
//					
//				}
//				
//			}
//			
//		}
//		
//	}
	
	@Override
	public void activateParticularCells(BemModel model) {
		
		double tol = notchTip * 0.00001;
		
		double x1 = (-0.5 * (notchTip / neWh)) - tol;
		double x2 = (+0.5 * (notchTip / neWh)) + tol;
		double y1 = (-0.5 * h) + a - tol;
		double y2 = (-0.5 * h) + a + tol;
//		double y1 = (-0.5 * h) + 0.0 - tol;
//		double y2 = (-0.5 * h) + 0.0 + tol;

		
		for (int i = 0; i < model.getElementsList().size(); i++) {
			
			BemElement elem = (BemElement) model.getElementsList().get(i);
			
			if (elem.isInternal() && !elem.isActive()) {
				
				int count = 0;
				int lastInc = 0;
			
				for (int j = 0; j < elem.getIncidence().size(); j++) {					
					IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();					
					if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
						count++;
						lastInc = j;
					}					
				}
				
				if (count > 1) {
					
					elem.setActive(true);
					for (int j = 0; j < elem.getIncidence().size(); j++) {
						((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
					}
					
					if (elem instanceof BemElementWithEmbeddedDiscont) {							
							ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
							if (lastInc == 0) {
								initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
							} else {
								initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
							}
							initDiscontEdge.add(elem.getIncidence().get(lastInc));
							((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
							((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);						
					}
					
				}
				
			}
			
		}
		
	}
	
	@Override
	public void setDifferentMaterialOnNodesDgn(BemModel model) {
		
//		double tol = notchTip * 0.00001;
//		
//		double x1 = (-0.5 * notchTip) - tol;
//		double x2 = (+0.5 * notchTip) + tol;
//		double y1 = (-0.5 * h) + 0.0 - tol;
//		double y2 = (-0.5 * h) + a + tol;
//		
//		for (int i = 0; i < model.getNodesList().size(); i++) {
//			
//			BemNode bn = (BemNode) model.getNodesList().get(i);			
//			IPoint3d p = bn.getPoint();
//			
//			if ((p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2)) {
//				
//				if (model.getMaterialsList().get(1) != null) {
//					
//					AnalysisModel am = model.getGlobalAnalysisModel();
//					Material mat = model.getMaterialsList().get(1);
//					ConstitutiveModel cm = model.getConstitutiveModelsList().get(0);
//					
//					BEMDegenerationForCSDA dgn = new BEMDegenerationForCSDA();
//					dgn.setOriginalLabel("BEMDegenerationForCSDA");
//					Representation rep = new Representation(cm, am);
//					dgn.setMaterial(mat);
//					rep.setCartesianCoords(p);
//					dgn.setRepresentation(rep);
//					dgn.init(1.0);
//
//					bn.setDgn(dgn);
//					
//				}
//				
//			}
//			
//		}
	
	}

	// ---------------------------------------------------------------------------------------------------------------
	// ---------------------------------------------------------------------------------------------------------------
	// ---------------------------------------------------------------------------------------------------------------

	@Override
	public void setModelIdentification(BemModel model) {

		model.setLabel(model.getLabel() + "_" + "l" + l.intValue() + "h" + h.intValue() + "w" + (int) w + "a" + (int) a);
		setFactorLessCode("");

	}

	@Override
	public void setUpModelParameters(BemModel model) {

		((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
		model.setGlobalAnalysisModel(new BemPlaneStress());
		model.setLabel(this.getClass().getSimpleName());

	}

	@Override
	public boolean setUpMaterialParameters(BemModel model) {

		if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
			MaterialSelector.setLinearElastic(model, 0, dE, dNu);
			return true;
		}
		if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
			double[] param = new double[] { 1e10, -0.10 * dE };
			MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
			return true;
		}
		if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
			double[] param = new double[] {(ft / Math.sqrt(dE)), 0.999, 15.0};			
			MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
			return true;
		}
		if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) || Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
			double[] param = new double[] {(ft / Math.sqrt(dE)), 0.0, gf};			
			MaterialSelector.setExponentialForCSDASimoJu(model, 0, dE, dNu, param);
			double[] notchParam = new double[] {0.01 * (ft / Math.sqrt(dE)), 0.0, gf};
			MaterialSelector.setExponentialForCSDASimoJu(model, 1, dE, dNu, notchParam);
			return true;
		}
		if (Solver.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
			double[] param = new double[] {gf, 40.0, 0.0, 10.0 * ft, ft, 0.0, 0.002};
			MaterialSelector.setCarreiaIngraffea(model, 0, dE, dNu, param);
			return true;
		}

		return false;

	}

	@Override
	public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

		if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
			IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
			return true;
		}
		return false;

	}

}


