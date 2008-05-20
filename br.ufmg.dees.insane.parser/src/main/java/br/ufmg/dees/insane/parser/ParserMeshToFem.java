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
package br.ufmg.dees.insane.parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.KirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelOzbolt;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.PolarVonMisesConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.VonMisesConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.BilinearPlasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCarreira;
import br.ufmg.dees.insane.materialMedia.material.ConcreteEC2;
import br.ufmg.dees.insane.materialMedia.material.ConcreteIzzudin2002;
import br.ufmg.dees.insane.materialMedia.material.ConcreteNB1;
import br.ufmg.dees.insane.materialMedia.material.ConcreteSun1993;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticOrthotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearPlasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.Ozbolt;
import br.ufmg.dees.insane.materialMedia.material.PolarLinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Bar;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.element.Hexahedral;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femModel.element.ThinPlateElement;
import br.ufmg.dees.insane.model.femModel.element.Triangular;
import br.ufmg.dees.insane.model.femModel.element.TriangularThinPlate;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femModel.load.LoadCase;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.model.femModel.load.Loading;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.FluidFlow;
import br.ufmg.dees.insane.model.femModel.problemDriver.Frame;
import br.ufmg.dees.insane.model.femModel.problemDriver.FrameGeometricallyNonLinear;
import br.ufmg.dees.insane.model.femModel.problemDriver.GeometricallyNonLinearTL;
import br.ufmg.dees.insane.model.femModel.problemDriver.GeometricallyNonLinearUL;
import br.ufmg.dees.insane.model.femModel.problemDriver.KirchhoffThinPlate;
import br.ufmg.dees.insane.model.femModel.problemDriver.NonLinearHeatTransfer;
import br.ufmg.dees.insane.model.femModel.problemDriver.Parametric;
import br.ufmg.dees.insane.model.femModel.problemDriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.problemDriver.RMThinPlateSubstituteShearStrain;
import br.ufmg.dees.insane.model.femModel.problemDriver.ReissnerMindlinThinPlate;
import br.ufmg.dees.insane.model.femModel.shape.BFS;
import br.ufmg.dees.insane.model.femModel.shape.CKZ;
import br.ufmg.dees.insane.model.femModel.shape.Cowper;
import br.ufmg.dees.insane.model.femModel.shape.HermiteL2;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.L3;
import br.ufmg.dees.insane.model.femModel.shape.L4;
import br.ufmg.dees.insane.model.femModel.shape.LinearCubic1DCart;
import br.ufmg.dees.insane.model.femModel.shape.MZC;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8;
import br.ufmg.dees.insane.model.femModel.shape.Q9;
import br.ufmg.dees.insane.model.femModel.shape.Q9H;
import br.ufmg.dees.insane.model.femModel.shape.RMCIQ4;
import br.ufmg.dees.insane.model.femModel.shape.RMCIQ8;
import br.ufmg.dees.insane.model.femModel.shape.RMCIQ9;
import br.ufmg.dees.insane.model.femModel.shape.RMCIT6;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.T10;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.model.femModel.shape.T6;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.analysis.MeshAnalysisModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshElementLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshInitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCase;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshConcrete;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMicroplaneMaterial;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshPolarMaterial;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshVonMises;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshMicroplaneSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshThicknessSection;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * This class represents a parser between MeshPrepModel and FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/01/2008
 * @version 12/05/2008
 */
public class ParserMeshToFem {

	private MeshPrepModel meshModel;
	private FemModel femModel;
	private final ResourceBundle bundle;
	private int parserErrorCont = 0;
	private final MeshAnalysisModel meshAnalisysModel;

//  ****************************************************************************
	
	/**
	 * Default constructor.
	 * @param model The mesh model.
	 * @param bundle The ResourceBundle;
	 */
	public ParserMeshToFem(ResourceBundle bundle, MeshPrepModel model) {
		this.bundle = bundle;
		this.meshModel = model;
		this.femModel = new FemModel();
		this.meshAnalisysModel = new MeshAnalysisModel(bundle);

		this.setProblemDriver();
		this.setAnalysisModel();
		this.setShapes();
		this.setConstitutiveModel();
		this.makeMaterialList();
		this.makeDegenerationList();
		this.makeNodesList();
		this.makeElementslist();
		this.makeLoadingsList();
		this.makeCombinationList();
	}
	
//  ****************************************************************************

	/**
	 * Sets the ProblemDriver.
	 */
	private void setProblemDriver() {
		this.printLineSeparator();
		System.out.println("\nParser Step [1]: ProblemDriver");
		this.printLineSeparator();
		System.out.println();
		
		ProblemDriver probDriver = null;
		
		String text = meshModel.getProblemDriver();
		
		if (text.equals("Parametric")) {
			probDriver = new Parametric();
			
		} else if (text.equals("Frame")) {
			probDriver = new Frame();			
			
		} else if (text.equals("ReissnerMindlinThinPlate")) {
			probDriver = new ReissnerMindlinThinPlate();
			
		} else if (text.equals("RMThinPlateSubstituteShearStrain")) {
			probDriver = new RMThinPlateSubstituteShearStrain();
			
		} else if (text.equals("KirchhoffThinPlate")) {
			probDriver = new KirchhoffThinPlate();			
		
		} else if (text.equals("PhysicallyNonLinear")) {
			probDriver = new PhysicallyNonLinear();
			
		} else if (text.equals("FrameGeometricallyNonLinear")) {
			probDriver = new FrameGeometricallyNonLinear();
			
		} else if (text.equals("GeometricallyNonLinearUL")) {
			probDriver = new GeometricallyNonLinearUL();
			
		} else if (text.equals("GeometricallyNonLinearTL")) {
			probDriver = new GeometricallyNonLinearTL();
		}
		
		if (probDriver != null) {
			this.femModel.setProblemDriver(probDriver);
			System.out.println("\tProblemDriver = " + femModel.getProblemDriver());
		} else {
			String msg = "PARSER ERROR: ProblemDriver not defined !";
			JOptionPane.showMessageDialog(null, msg, "PARSER Mesh To Fem", JOptionPane.ERROR_MESSAGE);
			parserErrorCont++;	
		}
	}


//  ****************************************************************************

	/**
	 * Sets the global analysis model.
	 */
	private void setAnalysisModel() {
		this.printLineSeparator();
		System.out.println("\nParser Step [2]: GlobalAnalysisModel");
		this.printLineSeparator();
		System.out.println();
		
		String gAnModelId = meshModel.getGlobalAnTypeId();
		meshAnalisysModel.makeAnalysisModel(gAnModelId);
		
		AnalysisModel gAnModel = meshAnalisysModel.getGlobalAnalysisModel();

		if (gAnModel != null) {
			this.femModel.setGlobalAnalysisModel(gAnModel);
			this.femModel.add(gAnModel);
			System.out.println("\tGlobalAnalysisModel = " + femModel.getGlobalAnalysisModel());
		} else {
			String msg = "PARSER ERROR: Global Analysis Model not defined !";
			JOptionPane.showMessageDialog(null, msg, "PARSER Mesh To Fem", JOptionPane.ERROR_MESSAGE);
			parserErrorCont++;	
		}
	}
		

//		AnalysisModel gAnModel = AnalysisModel.createInstance(meshModel.getGlobalAnTypeId());
//
//		if (gAnModel != null) {
//			this.femModel.setGlobalAnalysisModel(gAnModel);
//			this.femModel.add(gAnModel);
//			System.out.println("\tGlobalAnalysisModel = " + femModel.getGlobalAnalysisModel());
//		} else {
//			String msg = "PARSER ERROR: Global Analysis Model not defined !";
//			JOptionPane.showMessageDialog(null, msg, "PARSER Mesh To Fem", JOptionPane.ERROR_MESSAGE);
//			parserErrorCont++;	
//		}
//	}	
	
//  ****************************************************************************
	
	/**
	 * Sets the ConstitutiveModel list.
	 */
	private void setConstitutiveModel() {
		LinkedList<Face> faceList = this.meshModel.getDataStructure().getFacesList();
		for (int i = 0; i < faceList.size(); i++) {
			Face face = faceList.get(i);
		    String cmModelTxt = (String) face.getValue("CONSTMODEL");
		    ConstitutiveModel cm = femModel.getConstitutiveModel(cmModelTxt);
		     
		    if (cm == null) {
		    	ConstitutiveModel constModel = null;
				
		    	if (cmModelTxt.equals("LinearElasticConstModel")) {
					constModel = new LinearElasticConstModel();
				
		    	} else if (cmModelTxt.equals("OnePointConstModel")) {
					constModel = new OnePointConstModel();
				
		    	} else if (cmModelTxt.equals("PolarVonMisesConstModel")) {	
					constModel = new PolarVonMisesConstModel();
				
		    	} else if (cmModelTxt.equals("VonMisesConstModel")) {
					constModel = new VonMisesConstModel();
					
		    	} else if (cmModelTxt.equals("MicroplaneConstModelOzbolt")) {
					constModel = new MicroplaneConstModelOzbolt();					
				}
		    	femModel.getConstitutiveModelsList().add(constModel);
		    }
		}
		
		for (int i = 0; i < femModel.getConstitutiveModelsList().size(); i++) {
			System.out.println("\tConstModel = " + femModel.getConstitutiveModelsList().get(i));
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Sets the model's shape list.
	 */
	private void setShapes() {
		
		
		LinkedList<Face> faceList = this.meshModel.getDataStructure().getFacesList();
		for (int i = 0; i < faceList.size(); i++) {
			Face face = faceList.get(i);

			String shapeTxt = (String) face.getValue("SHAPE");
			
			Shape sh = this.femModel.getShape(shapeTxt);

			if (sh == null) {
				Shape shape = null;

				if (shapeTxt.equals("LinearCubic1DCart")) {
					shape = new LinearCubic1DCart();					
				
				} else if (shapeTxt.equals("Q4")) {
					shape = new Q4();
				
				} else if (shapeTxt.equals("Q8")) {
					shape = new Q8();
				
				} else if (shapeTxt.equals("Q9")) {
					shape = new Q9();
				
				} else if (shapeTxt.equals("T3")) {
					shape = new T3();
				
				} else if (shapeTxt.equals("T6")) {
					shape = new T6();
				
				} else if (shapeTxt.equals("T10")) {
					shape = new T10();
				
				} else if (shapeTxt.equals("L2")) {
					shape = new L2();
					
				} else if (shapeTxt.equals("L3")) {
					shape = new L3();	
					
				} else if (shapeTxt.equals("L4")) {
					shape = new L4();		
					
				} else if (shapeTxt.equals("HermiteL2")) {
					shape = new HermiteL2();					
				}
				femModel.getShapesList().add(shape);
			}
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes the material list.
	 */
	private void makeMaterialList() {
		this.printLineSeparator();
		System.out.println("\nParser Step [3]: Material");
		this.printLineSeparator();
		System.out.println();
		
		ArrayList<MeshMaterial> materialList = this.meshModel.getMaterialsList();
		
		for (int i = 0; i < materialList.size(); i++) {
			MeshMaterial meshMat = materialList.get(i);
			String meshMatMedia  = meshMat.getMaterialMedia();
			Material mat = null;
			
			if (meshMatMedia.equals("LinearElasticIsotropic")) {
				double elast 		= meshMat.getMaterialValues(MeshMaterial.ELASTICITY);  
				double shearmod 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_MODULUS);  
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);  
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.THERMAL_COEFF);  
				double thermalcoeff = meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR); 
				mat = new LinearElasticIsotropic(elast, shearmod, ni, shearfactor, thermalcoeff);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("PolarLinearElasticIsotropic")) {
				double elast 		= meshMat.getMaterialValues(MeshMaterial.ELASTICITY);
				double shearmod 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_MODULUS);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double thermalcoeff = meshMat.getMaterialValues(MeshMaterial.THERMAL_COEFF);
				double alpha 		= meshMat.getMaterialValues(MeshPolarMaterial.ALPHA);
				double eta 			= meshMat.getMaterialValues(MeshPolarMaterial.ETA);
				double lf 			= meshMat.getMaterialValues(MeshPolarMaterial.LENGTH_BENDING);
				double lt 			= meshMat.getMaterialValues(MeshPolarMaterial.LENGTH_TORSION);
				mat = new PolarLinearElasticIsotropic(elast, shearmod, ni, thermalcoeff, alpha, eta, lf, lt);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("LinearElasticOrthotropic")) {
				double e1 			= meshMat.getMaterialValues(MeshMaterial.ELASTICITY);
				double e2 			= meshMat.getMaterialValues(MeshMaterial.ELASTICITY22);
				double e3 			= meshMat.getMaterialValues(MeshMaterial.ELASTICITY33);
				double nu12 		= meshMat.getMaterialValues(MeshMaterial.POISSON12);
				double nu13 		= meshMat.getMaterialValues(MeshMaterial.POISSON13);
				double nu23 		= meshMat.getMaterialValues(MeshMaterial.POISSON23);
				double g12 			= meshMat.getMaterialValues(MeshMaterial.SHEAR_MODULUS);
				double g13 			= meshMat.getMaterialValues(MeshMaterial.SHEAR_MODULUS13);
				double g23 			= meshMat.getMaterialValues(MeshMaterial.SHEAR_MODULUS23);
				double thermalcoeff = meshMat.getMaterialValues(MeshMaterial.THERMAL_COEFF);
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR);
				mat = new LinearElasticOrthotropic(e1, e2, e3, nu12, nu13, nu23, g12, g13, g23, thermalcoeff, shearfactor);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("LinearPlasticIsotropic")) {
				double elast 		= meshMat.getMaterialValues(MeshMaterial.ELASTICITY);
				double shearmod 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_MODULUS);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double fy 			= meshMat.getMaterialValues(MeshMaterial.YIELDING);
				double thermalcoeff = meshMat.getMaterialValues(MeshMaterial.THERMAL_COEFF);
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR);
				mat = new LinearPlasticIsotropic(elast, shearmod, ni, fy, thermalcoeff, shearfactor);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("BilinearPlasticIsotropic")) {
				double elast 		= meshMat.getMaterialValues(MeshMaterial.ELASTICITY);
				double shearmod 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_MODULUS);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double fy 			= meshMat.getMaterialValues(MeshMaterial.YIELDING);
				double thermalcoeff = meshMat.getMaterialValues(MeshMaterial.THERMAL_COEFF);
				mat = new BilinearPlasticIsotropic(elast, shearmod, ni, fy, thermalcoeff);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("ConcreteNB1")) {
				double fck 			= meshMat.getMaterialValues(MeshConcrete.F_CK);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR);
				mat = new ConcreteNB1(fck, ni, shearfactor);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("ConcreteEC2")) {
				double ecm 			= meshMat.getMaterialValues(MeshConcrete.E_CM);
				double fcm 			= meshMat.getMaterialValues(MeshConcrete.F_CM);
				double dc1 			= meshMat.getMaterialValues(MeshConcrete.D_C1);
				double dcu 			= meshMat.getMaterialValues(MeshConcrete.D_CU);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR);
				mat = new ConcreteEC2(ecm, fcm, dc1, dcu, ni, shearfactor);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("ConcreteCarreira")) {
				double e0 			= meshMat.getMaterialValues(MeshConcrete.E0);
				double fc 			= meshMat.getMaterialValues(MeshConcrete.F_C);
				double ec 			= meshMat.getMaterialValues(MeshConcrete.E_C);
				double ft 			= meshMat.getMaterialValues(MeshConcrete.F_T);
				double et 			= meshMat.getMaterialValues(MeshConcrete.E_T);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR);
				mat = new ConcreteCarreira(e0, fc, ec, ft, et, ni, shearfactor);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("ConcreteIzzudin2002")) {
				double fc 			= meshMat.getMaterialValues(MeshConcrete.F_C);
				double ec0 			= meshMat.getMaterialValues(MeshConcrete.E_C0);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR);
				mat = new ConcreteIzzudin2002(fc, ec0, ni, shearfactor);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("ConcreteSun1993")) {
				double fc 			= meshMat.getMaterialValues(MeshConcrete.F_C);
				double ni 			= meshMat.getMaterialValues(MeshMaterial.POISSON);
				double shearfactor 	= meshMat.getMaterialValues(MeshMaterial.SHEAR_FACTOR);
				mat = new ConcreteSun1993(fc, ni, shearfactor);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("VonMises")) {
				double elast 		= meshMat.getMaterialValues(MeshVonMises.ELASTICITY);
				double hardening 	= meshMat.getMaterialValues(MeshVonMises.HARDENING_MODULUS);
				double ni 			= meshMat.getMaterialValues(MeshVonMises.POISSON);
				double fy 			= meshMat.getMaterialValues(MeshVonMises.YIELDING);
				mat = new VonMises(elast, hardening, ni, fy);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("PolarVonMises")) {
				double elast 		= meshMat.getMaterialValues(MeshVonMises.ELASTICITY);
				double hardening 	= meshMat.getMaterialValues(MeshVonMises.HARDENING_MODULUS);
				double ni 			= meshMat.getMaterialValues(MeshVonMises.POISSON);
				double fy 			= meshMat.getMaterialValues(MeshVonMises.YIELDING);
				double alpha 		= meshMat.getMaterialValues(MeshPolarMaterial.ALPHA);
				double eta 			= meshMat.getMaterialValues(MeshPolarMaterial.ETA);
				double lf 			= meshMat.getMaterialValues(MeshPolarMaterial.LENGTH_BENDING);
				double lt 			= meshMat.getMaterialValues(MeshPolarMaterial.LENGTH_TORSION);
				mat = new PolarVonMises(elast, hardening, ni, fy, alpha, eta, lf, lt);
				mat.setLabel(meshMat.getLabel());
				
			} else if (meshMatMedia.equals("Ozbolt")) {
				double a1           = meshMat.getMaterialValues(MeshMicroplaneMaterial.A1);
				double p1 			= meshMat.getMaterialValues(MeshMicroplaneMaterial.P1);
				double a			= meshMat.getMaterialValues(MeshMicroplaneMaterial.A);
				double b			= meshMat.getMaterialValues(MeshMicroplaneMaterial.B);
				double p			= meshMat.getMaterialValues(MeshMicroplaneMaterial.P);
				double q			= meshMat.getMaterialValues(MeshMicroplaneMaterial.Q);
				double a2			= meshMat.getMaterialValues(MeshMicroplaneMaterial.A2);
				double p2			= meshMat.getMaterialValues(MeshMicroplaneMaterial.P2);
				double p3			= meshMat.getMaterialValues(MeshMicroplaneMaterial.P3);
				double etaO			= meshMat.getMaterialValues(MeshMicroplaneMaterial.ETAO);
				double ka			= meshMat.getMaterialValues(MeshMicroplaneMaterial.KA);
				double a30			= meshMat.getMaterialValues(MeshMicroplaneMaterial.A30);
				double nu           = meshMat.getMaterialValues(MeshVonMises.POISSON);
				double elast        = meshMat.getMaterialValues(MeshVonMises.ELASTICITY);
				double a3           = 1.0;
				mat = new Ozbolt(elast, nu, a1, p1, a, b, p, q, a2, p2, a3, p3, etaO, ka, a30);
				mat.setLabel(meshMat.getLabel());
			}
			
			if (mat != null) {
				femModel.getMaterialsList().add(mat);
				System.out.println("\tMaterial[" + i + "]= " + femModel.getMaterialsList().get(i).getLabel());
			} else {
				String msg = "Material definition error on position [ i= " + i + " ].";
				JOptionPane.showMessageDialog(null, msg, "PARSER Mesh To Fem", JOptionPane.ERROR_MESSAGE);
				parserErrorCont++;
			}

		} // end of for
	}
	
//  ****************************************************************************
	
	/**
	 * Makes the degeneration list.
	 */
	private void makeDegenerationList() {
		this.printLineSeparator();
		System.out.println("\nParser Step [4]: Degeneration");
		this.printLineSeparator();
		System.out.println();
		
		
		ArrayList<MeshSection> sectionList = this.meshModel.getSectionsList();
		
		for (int i = 0; i < sectionList.size(); i++) {
			MeshSection meshSection = sectionList.get(i);
			String type = meshSection.getType();
			
			if (type.equals(bundle.getString("dlgCrossSec_msg10"))) { // Generic
				PrescribedDegeneration pd = new PrescribedDegeneration();
				pd.setLabel(meshSection.getLabel());
				pd.setOriginalLabel(meshSection.getLabel());
				pd.setArea(meshSection.getArea());
				pd.setIx(meshSection.getIx());
				pd.setIy(meshSection.getIy());
				pd.setIz(meshSection.getIz());
				pd.setFormFactorY(meshSection.getFormFactorY());
				pd.setFormFactorZ(meshSection.getFormFactorZ());
				pd.setHeight(meshSection.getHeight());
				pd.setMaterial(femModel.getMaterial(meshSection.getMaterial().getLabel()));
				//pd.setRepresentation(representation)
				femModel.getDegenerationsList().add(pd);
				
			} else if (type.equals(bundle.getString("dlgCrossSec_msg11"))) { // Rectangular
				PrescribedDegeneration pd = new PrescribedDegeneration();
				pd.setLabel(meshSection.getLabel());
				pd.setOriginalLabel(meshSection.getLabel());
				pd.setArea(meshSection.getArea());
				pd.setIx(meshSection.getIx());
				pd.setIy(meshSection.getIy());
				pd.setIz(meshSection.getIz());
				pd.setFormFactorY(meshSection.getFormFactorY());
				pd.setFormFactorZ(meshSection.getFormFactorZ());
				pd.setMaterial(femModel.getMaterial(meshSection.getMaterial().getLabel()));
				femModel.getDegenerationsList().add(pd);
			
				
				
			// >>> It's been developed	<<<
//			} else if (type.equals(bundle.getString("dlgCrossSec_msg12"))) { // Discrete
//				Representation representation = new Representation();
//				
//				CrossSection csd = new CrossSection();
//				csd.setLabel(meshSection.getLabel());
//				csd.setOriginalLabel(meshSection.getLabel());
//				csd.setRepresentation(representation);
//				femModel.getDegenerationsList().add(csd);
//				
//				Thickness thd = new Thickness();
//				thd.setLabel(meshSection.getLabel());
//				thd.setOriginalLabel(meshSection.getLabel());
//				thd.setRepresentation(representation);
//				femModel.getDegenerationsList().add(thd);
				
				
				
				
			} else if (type.equals(bundle.getString("dlgCrossSec_msg13"))) { // Thickness
				PrescribedDegeneration pd = new PrescribedDegeneration();
				pd.setLabel(meshSection.getLabel());
				pd.setOriginalLabel(meshSection.getLabel());
				pd.setThickness(((MeshThicknessSection) meshSection).getThickness());
				pd.setMaterial(femModel.getMaterial(meshSection.getMaterial().getLabel()));
				femModel.getDegenerationsList().add(pd);
				
			// >>> VER COM ROQUE <<<				
			} else if (type.equals(bundle.getString("dlgCrossSec_msg14"))) { // Layers
				String msg = "Section of the type [ " + bundle.getString("dlgCrossSec_msg14") + " ] is'nt possible yet.";
				JOptionPane.showMessageDialog(null, msg, "PARSER Mesh To Fem", JOptionPane.INFORMATION_MESSAGE);
				parserErrorCont++;
				
			} else if (type.equals(bundle.getString("dlgCrossSec_msg24"))) { // Circular
				PrescribedDegeneration pd = new PrescribedDegeneration();
				pd.setLabel(meshSection.getLabel());
				pd.setOriginalLabel(meshSection.getLabel());
				pd.setArea(meshSection.getArea());
				pd.setIx(meshSection.getIx());
				pd.setIy(meshSection.getIy());
				pd.setIz(meshSection.getIz());
				pd.setFormFactorY(meshSection.getFormFactorY());
				pd.setFormFactorZ(meshSection.getFormFactorZ());
				pd.setMaterial(femModel.getMaterial(meshSection.getMaterial().getLabel()));
				femModel.getDegenerationsList().add(pd);
				
			} else if (type.equals(bundle.getString("dlgCrossSec_msg25"))) { // Shape I
				PrescribedDegeneration pd = new PrescribedDegeneration();
				pd.setLabel(meshSection.getLabel());
				pd.setOriginalLabel(meshSection.getLabel());
				pd.setArea(meshSection.getArea());
				pd.setIx(meshSection.getIx());
				pd.setIy(meshSection.getIy());
				pd.setIz(meshSection.getIz());
				pd.setFormFactorY(meshSection.getFormFactorY());
				pd.setFormFactorZ(meshSection.getFormFactorZ());
				pd.setMaterial(femModel.getMaterial(meshSection.getMaterial().getLabel()));
				femModel.getDegenerationsList().add(pd);
				
			} else if (type.equals(bundle.getString("dlgCrossSec_msg30"))) { // Microplane
				MicroplaneDegeneration mpd = new MicroplaneDegenerationOzbolt();
				mpd.setLabel(meshSection.getLabel());
				mpd.setOriginalLabel(meshSection.getLabel());
				mpd.setNumMaxMicroplanes(((MeshMicroplaneSection) meshSection).getNumMicroplanes());
				mpd.setRadius(((MeshMicroplaneSection) meshSection).getRadius());
				mpd.setThickness(((MeshMicroplaneSection) meshSection).getThickness());
				mpd.setMaterial(femModel.getMaterial(meshSection.getMaterial().getLabel()));
				femModel.getDegenerationsList().add(mpd);
			}
			System.out.println("\tDegeneration[" + i + "]= " + femModel.getDegenerationsList().get(i).getLabel());
		} // end of for
	}
	
//  ****************************************************************************
	
	/** 
	 * Makes the nodes list.
	 */
	private void makeNodesList() {
		this.printLineSeparator();
		System.out.println("\nParser Step [5]: Nodes");
		this.printLineSeparator();
		System.out.println();
		
		LinkedList<Vertex> vertexList = this.meshModel.getDataStructure().getVerticesList();
		for (int i = 0; i < vertexList.size(); i++) {
			Vertex v = vertexList.get(i);
			Node no = new Node();
			no.setLabel(v.getId());
			no.setPoint(v.getCoords());
			
			double angle = 0.0;
			DoublePointValues angles = (DoublePointValues) v.getValue("ANGLE");
			if (angles != null) {
				angle = angles.getDoublePointValue(0);
			} 
			no.setAngle(angle);

			StringPointValues  dofLabels   = (StringPointValues)  v.getValue("DOF_LABELS");
			BooleanPointValues restr       = (BooleanPointValues) v.getValue("RESTRAINTS");
			DoublePointValues  preStateVar = (DoublePointValues)  v.getValue("PRE_STATE_VARIABLE");
			DoublePointValues  coefA       = (DoublePointValues)  v.getValue("COEFFICIENTS_A");
			DoublePointValues  coefB       = (DoublePointValues)  v.getValue("COEFFICIENTS_B");
			DoublePointValues  coefC       = (DoublePointValues)  v.getValue("COEFFICIENTS_C");
			
			BooleanPointValues bpvRestr		  = new BooleanPointValues();
			DoublePointValues  dpvPreStateVar = new DoublePointValues();
			DoublePointValues  dpvCoefA 	  = new DoublePointValues();
			DoublePointValues  dpvCoefB       = new DoublePointValues();
			DoublePointValues  dpvCoefC       = new DoublePointValues();
			
			ArrayList<Integer> validDOFs = MeshAnalysisModel.getvalidDOFs(femModel.getGlobalAnalysisModel());
			
			for (int j = 0; j < validDOFs.size(); j++) {
				int pos = validDOFs.get(j);
				bpvRestr.addPointValue(restr.getBooleanPointValue(pos));
				dpvPreStateVar.addPointValue(preStateVar.getDoublePointValue(pos));
				dpvCoefA.addPointValue(coefA.getDoublePointValue(pos));
				dpvCoefB.addPointValue(coefB.getDoublePointValue(pos));
				dpvCoefC.addPointValue(coefC.getDoublePointValue(pos));
			}
				
			// Setting the values to the node's map.
			no.setNodeValues(Node.DOF_LABELS, dofLabels);
			no.setNodeValues(Node.RESTRAINTS, bpvRestr); // Restraints
			no.setNodeValues(Node.PRE_STATE_VARIABLE, dpvPreStateVar); // PreDisplacements
			no.setNodeValues(Node.COEFFICIENTS_A, dpvCoefA); // Mass
			no.setNodeValues(Node.COEFFICIENTS_B, dpvCoefB); // Damping
			no.setNodeValues(Node.COEFFICIENTS_C, dpvCoefC); // Stiffness
			femModel.add(no);
			
			String restrTxt = "";
			BooleanPointValues bpv = (BooleanPointValues) no.getNodeValues("RESTRAINTS");
			for (int j = 0; j < bpv.getSize(); j++) {
				restrTxt += "" + bpv.getBooleanPointValue(j) + " | ";
			}
			System.out.println("\tNode [" + no.getLabel() + "] restraints: " + restrTxt);
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes the elements list.
	 */
	private void makeElementslist() {
		this.printLineSeparator();
		System.out.println("\nParser Step [6]: Elements");
		this.printLineSeparator();
		System.out.println();
		
		LinkedList<Face> faceList = this.meshModel.getDataStructure().getFacesList();
		for (int i = 0; i < faceList.size(); i++) {
			Face face = faceList.get(i);
			
			String elementType  	= (String) face.getValue("ELEMENT");
			String elAnModelId		= (String) face.getValue("ANALYSISMODEL");
			
			Element elem = null;
			
		    AnalysisModel elemAnModel = AnalysisModel.createInstance(elAnModelId);
		    AnalysisModel an = this.femModel.getAnalysisModel(elemAnModel.getLabel());
			if (an == null) {
				this.femModel.getAnalysisModelsList().add(elemAnModel);
			}
			

			if (elementType.equals("FrameElement")) {
				elem = (this.makeElemTypeFrame(face, elemAnModel));
								
			} else if (elementType.equals("ParametricElement")) {
				elem = (this.makeElemTypeParametric(face, elemAnModel));
			
			} else if (elementType.equals("BarElement")) {
				elem = ((Element) this.makeElemTypeBar(face, elemAnModel));
			
			} else if (elementType.equals("SolidElement")) {
				elem = ((Element) this.makeElemTypeSolid(face, elemAnModel));
			
			} else if ((elementType.equals("PlateRMRI")) 
					|| (elementType.equals("PlateRMSI")) 
					|| (elementType.equals("PlateRMSSS"))
					|| (elementType.equals("PlateRMH"))  
					|| (elementType.equals("PlateRMHRI"))) {
				elem = ((Element) this.makeElemTypeRMThinPlate(face, elemAnModel, elementType));

			} else if ((elementType.equals("PlateKMZC_NI")) 
					|| (elementType.equals("PlateKMZC_AI")) 
					|| (elementType.equals("PlateKBFS_NI"))
					|| (elementType.equals("PlateKBFS_AI")) 
					|| (elementType.equals("PlateKCKZ_NI")) 
					|| (elementType.equals("PlateKCKZ_AI"))
					|| (elementType.equals("PlateKCowper_NI")) 
					|| (elementType.equals("PlateKCowper_AI"))) {
				elem = ((Element) this.makeElemTypeKirchhofThinPlate(face, elemAnModel, elementType));
			}
			
			if (elem != null) {
				femModel.add(elem);
			}
		}
		
		System.out.println("\tTotal = " + femModel.getNumberOfElements());
		
		for (int i = 0; i < femModel.getAnalysisModelsList().size(); i++) {
			System.out.println("\tAnalysisModel = " + femModel.getAnalysisModelsList().get(i));
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Returns a FrameElement.
	 * @param anModel The AnalysisModel
	 * @param face The face that represents the element
	 * @return elem
	 */
	@SuppressWarnings("unchecked")
	private FrameElement makeElemTypeFrame(Face face, AnalysisModel anModel) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		String elProbDriverId			= (String) face.getValue("PROBLEMDRIVER");
		
		ProblemDriver probDriver = this.createPDriverInstance(elProbDriverId);
		
	    FrameElement frameElem = new FrameElement();

	    for (int j = 0; j < incidList.size(); j++) {
	    	frameElem.addNode(femModel.getNode(incidList.get(j)));
	    }

	    frameElem.setLabel(face.getId());

	    System.out.println("Elem " + face.getId() + " AnModel= " + femModel.getAnalysisModel(anModel.getLabel())
	    		+ " CmModel= " + femModel.getConstitutiveModel(cmTxt));

	    frameElem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
	    frameElem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
	    frameElem.setShape(femModel.getShape(shapeTxt));
	    frameElem.setProblemDriver(probDriver);
	    frameElem.addDegeneration(femModel.getDegeneration(degenTxt));


	    ArrayList<Integer> validDOFs = MeshAnalysisModel.getvalidDOFs(femModel.getGlobalAnalysisModel());

		//......................................................................
	    //                          END RELEASES
	    //......................................................................
	    BooleanPointValues bpvNoI = (BooleanPointValues) face.getValue("ENDRELEASE-I");
	    if (bpvNoI != null) {
	    	BooleanPointValues newBpvNoI = new BooleanPointValues();
			for (int j = 0; j < validDOFs.size(); j++) {
				int pos = validDOFs.get(j);
				newBpvNoI.addPointValue(bpvNoI.getBooleanPointValue(pos));
			}
			ElementNode elmNode = frameElem.getNode(0);
	    	elmNode.getElementNodeValues().put(ElementNode.LIBERATIONS, newBpvNoI);
	    }
	    
	    BooleanPointValues bpvNoJ = (BooleanPointValues) face.getValue("ENDRELEASE-J");
	    if (bpvNoJ != null) {
	    	BooleanPointValues newBpvNoJ = new BooleanPointValues();
			for (int j = 0; j < validDOFs.size(); j++) {
				int pos = validDOFs.get(j);
				newBpvNoJ.addPointValue(bpvNoJ.getBooleanPointValue(pos));
			}
	    	ElementNode elmNode = frameElem.getNode(1);
	    	elmNode.getElementNodeValues().put(ElementNode.LIBERATIONS, newBpvNoJ);
	    }

		//......................................................................
	    //                          PRE-DISPLACEMENTS
	    //......................................................................
	    DoublePointValues dpvPSNoI = (DoublePointValues) face.getValue("PRE-DISPLACEMENTS-I");
	    if (dpvPSNoI != null) {
	    	DoublePointValues newDpvPSNoI = new DoublePointValues();
			for (int j = 0; j < validDOFs.size(); j++) {
				int pos = validDOFs.get(j);
				newDpvPSNoI.addPointValue(dpvPSNoI.getDoublePointValue(pos));
			}
	    	ElementNode elmNode = frameElem.getNode(0);
	    	elmNode.getElementNodeValues().put(ElementNode.ELEMENT_PRE_STATE_VARIABLE, newDpvPSNoI);
	    }
	    
	    DoublePointValues dpvPSNoJ = (DoublePointValues) face.getValue("PRE-DISPLACEMENTS-J");
	    if (dpvPSNoJ != null) {
	    	DoublePointValues newDpvPSNoJ = new DoublePointValues();
			for (int j = 0; j < validDOFs.size(); j++) {
				int pos = validDOFs.get(j);
				newDpvPSNoJ.addPointValue(dpvPSNoJ.getDoublePointValue(pos));
			}
	    	ElementNode elmNode = frameElem.getNode(1);
	    	elmNode.getElementNodeValues().put(ElementNode.ELEMENT_PRE_STATE_VARIABLE, newDpvPSNoJ);
	    }		

		return frameElem;
	}
	
//  ****************************************************************************
	
	/**
	 * Returns a ParametricElement.
	 * @param face The face that represents the element
	 * @param anModel The AnalysisModel
	 * @return parElem
	 */
	@SuppressWarnings({ "unchecked", "unused" })
	private ParametricElement makeElemTypeParametric(Face face, AnalysisModel anModel) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		String intOrderType             = ((String) face.getValue("INTEGRATION"));
		String elProbDriverId			= (String) face.getValue("PROBLEMDRIVER");
		
		ProblemDriver probDriver = this.createPDriverInstance(elProbDriverId);

		ParametricElement parElem = null;			
		
		if (shapeTxt.equals("Q4") || shapeTxt.equals("Q8") || shapeTxt.equals("Q9")) {
			parElem = new Quadrilateral();
			parElem.setShape(femModel.getShape(shapeTxt));

		} else if (shapeTxt.equals("T3") || shapeTxt.equals("T6") || shapeTxt.equals("T10")) {
			parElem = new Triangular();
			parElem.setShape(femModel.getShape(shapeTxt));
		} 
		
		for (int j = 0; j < incidList.size(); j++) {
			parElem.addNode(femModel.getNode(incidList.get(j)));
		}
		
		parElem.setLabel(face.getId());
		parElem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
		parElem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
		parElem.setProblemDriver(probDriver);
		parElem.addDegeneration(femModel.getDegeneration(degenTxt));
		
		// Setting the Integration Order
		this.setIntegrationOrder(parElem, intOrderType);
		
	    System.out.println("Elem " + face.getId() + " AnModel= " + femModel.getAnalysisModel(anModel.getLabel())
	    		+ " CmModel= " + femModel.getConstitutiveModel(cmTxt));
	    
		return parElem;
	}
	
//  ****************************************************************************
	
	/**
	 * Returns a BarElement.
	 * @param face The face that represents the element
	 * @param anModel The AnalysisModel
	 * @return parElem
	 */
	@SuppressWarnings({ "unchecked", "unused" })
	private ParametricElement makeElemTypeBar(Face face, AnalysisModel anModel) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		String intOrderType             = ((String) face.getValue("INTEGRATION"));
		String elProbDriverId			= (String) face.getValue("PROBLEMDRIVER");
		
		ProblemDriver probDriver = this.createPDriverInstance(elProbDriverId);

		ParametricElement barElem = null;			
		
		if ((shapeTxt.equals("L2")) || (shapeTxt.equals("L3")) 
		 || (shapeTxt.equals("L4")) || (shapeTxt.equals("HermiteL2"))) {
			barElem = new Bar();
			barElem.setShape(femModel.getShape(shapeTxt));
		}
		
		int nVertex = 2;
		
		if (shapeTxt.equals("L3")) {
			nVertex = 3;
		} else if (shapeTxt.equals("L4")) {
			nVertex = 4;
		}
			
		for (int j = 0; j < nVertex; j++) {
			barElem.addNode(femModel.getNode(incidList.get(j)));
		}
		
		barElem.setLabel(face.getId());
		barElem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
		barElem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
		barElem.setProblemDriver(probDriver);
		barElem.addDegeneration(femModel.getDegeneration(degenTxt));
		
		// Setting the Integration Order
		this.setIntegrationOrder(barElem, intOrderType);
	    
		return barElem;
	}
	
//  ****************************************************************************
	
	/**
	 * Returns a SolidElement.
	 * @param face The face that represents the element
	 * @param anModel The AnalysisModel
	 * @return parElem
	 */
	@SuppressWarnings("unchecked")
	private ParametricElement makeElemTypeSolid(Face face, AnalysisModel anModel) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		String intOrderType             = ((String) face.getValue("INTEGRATION"));
		String elProbDriverId			= (String) face.getValue("PROBLEMDRIVER");
		
		ProblemDriver probDriver = this.createPDriverInstance(elProbDriverId);

		ParametricElement solidElem = null;			
		
		if ((shapeTxt.equals("H8")) || (shapeTxt.equals("H20"))) {
			solidElem = new Hexahedral();
			solidElem.setShape(femModel.getShape(shapeTxt));
		
		} else if ((shapeTxt.equals("Tetra4")) || (shapeTxt.equals("Tetra10"))) {
			solidElem = new Tetrahedral();
			solidElem.setShape(femModel.getShape(shapeTxt));
		}
		
		for (int j = 0; j < incidList.size(); j++) {
			solidElem.addNode(femModel.getNode(incidList.get(j)));
		}
		
		solidElem.setLabel(face.getId());
		solidElem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
		solidElem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
		solidElem.setProblemDriver(probDriver);
		solidElem.addDegeneration(femModel.getDegeneration(degenTxt));
		
		// Setting the Integration Order
		int[] io = new int[3];
		
		if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg17"))) { // Linear
			io[0] = 1;   io[1] = 1;   io[2] = 1;
			solidElem.setIntegrationOrder(io);
		
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg18"))) { // Quadratic
			io[0] = 2;   io[1] = 2;   io[2] = 1;
			solidElem.setIntegrationOrder(io);
			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg19"))) { // Cubic
			io[0] = 2;   io[1] = 2;   io[2] = 1;
			solidElem.setIntegrationOrder(io);

			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg19"))) { // Quartic
			io[0] = 3;   io[1] = 3;   io[2] = 1;
			solidElem.setIntegrationOrder(io);
		}
	    
		return solidElem;
	}	
	
//  ****************************************************************************
	
	/**
	 * Returns a PlateRMRI_Element.
	 * @param face The face that represents the element
	 * @param anModel The AnalysisModel
	 * @param elementType The String
	 * @return parElem
	 */
	@SuppressWarnings({ "unchecked", "unused" })
	private ParametricElement makeElemTypeRMThinPlate(Face face, AnalysisModel anModel, String elementType) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		String intOrderType             = ((String) face.getValue("INTEGRATION"));
		String elProbDriverId			= (String) face.getValue("PROBLEMDRIVER");
		
		ProblemDriver probDriver = this.createPDriverInstance(elProbDriverId);

		ParametricElement parElem = null;			
		
	    // Reissner Mindlin Thin Plate with Reduced Integration
		if (elementType.equals("PlateRMRI")) { 
			if (shapeTxt.equals("Q4") || shapeTxt.equals("Q8") || shapeTxt.equals("Q9")) {
				parElem = new Quadrilateral();
				parElem.setShape(femModel.getShape(shapeTxt));
				parElem.setProblemDriver(probDriver); // new Parametric()
			}  
		}
		
		
		// Reissner Mindlin Thin Plate with Seletive Integration
		if (elementType.equals("PlateRMSI")) {
			if (shapeTxt.equals("Q4") || shapeTxt.equals("Q8") || shapeTxt.equals("Q9")) {
				parElem = new Quadrilateral();
				parElem.setShape(femModel.getShape(shapeTxt));
				parElem.setProblemDriver(probDriver); // new ReissnerMindlinThinPlate();
			} 
		}
		
		
		// Reissner Mindlin Thin Plate with Substitutive Shear Strain
		if (elementType.equals("PlateRMSSS")) {
			Shape plateShape = null;
			
			if (shapeTxt.equals("Q4")) {
				parElem = new Quadrilateral();
				Shape sh = femModel.getShape("RMCIQ4");
				if (sh == null) {
					femModel.getShapesList().add(new RMCIQ4());	
				}
				parElem.setShape(femModel.getShape("RMCIQ4"));
				parElem.setProblemDriver(probDriver); //  RMThinPlateSubstituteShearStrain()
				
			} else if (shapeTxt.equals("Q8")) {
				parElem = new Quadrilateral();
				Shape sh = femModel.getShape("RMCIQ8");
				if (sh == null) {
					femModel.getShapesList().add(new RMCIQ8());	
				}
				parElem.setShape(femModel.getShape("RMCIQ8"));
				parElem.setProblemDriver(probDriver); // RMThinPlateSubstituteShearStrain()
				
			} else if (shapeTxt.equals("Q9")) {
				parElem = new Quadrilateral();
				Shape sh = femModel.getShape("RMCIQ9");
				if (sh == null) {
					femModel.getShapesList().add(new RMCIQ9());	
				}
				parElem.setShape(femModel.getShape("RMCIQ9"));
				parElem.setProblemDriver(probDriver); // RMThinPlateSubstituteShearStrain()
				
			} else if (shapeTxt.equals("T6")) {
				parElem = new Triangular();
				Shape sh = femModel.getShape("RMCIT6");
				if (sh == null) {
					femModel.getShapesList().add(new RMCIT6());	
				}
				parElem.setShape(femModel.getShape("RMCIT6"));
				parElem.setProblemDriver(probDriver); // RMThinPlateSubstituteShearStrain()
			}
		}
		
		
		// Reissner Mindlin Heterosis Thin Plate
		if (elementType.equals("PlateRMH")) {
			if (shapeTxt.equals("Q9")) {
				parElem = new Quadrilateral();
				Shape sh = femModel.getShape("Q9H");
				if (sh == null) {
					femModel.getShapesList().add(new Q9H());	
				}
				parElem.setShape(femModel.getShape("Q9H"));
				parElem.setProblemDriver(probDriver); // new Parametric();
			} 
		}
		
		
		// Reissner Mindlin Heterosis Thin Plate with Reduced Integration
		if (elementType.equals("PlateRMHRI")) {
			if (shapeTxt.equals("Q9")) {
				parElem = new Quadrilateral();
				Shape sh = femModel.getShape("Q9H");
				if (sh == null) {
					femModel.getShapesList().add(new Q9H());	
				}
				parElem.setShape(femModel.getShape("Q9H"));
				parElem.setProblemDriver(probDriver); // new ReissnerMindlinThinPlate();
			} 
		}
		
		
		for (int j = 0; j < incidList.size(); j++) {
			parElem.addNode(femModel.getNode(incidList.get(j)));
		}
		
		parElem.setLabel(face.getId());
		parElem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
		parElem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
		parElem.addDegeneration(femModel.getDegeneration(degenTxt));
		
		// Setting the Integration Order
		this.setIntegrationOrder(parElem, intOrderType);
	    
		return parElem;
	}
	
//  ****************************************************************************
	
	/**
	 * Returns a PlateRMRI_Element.
	 * @param face The face that represents the element
	 * @param anModel The AnalysisModel
	 * @param elementType The String
	 * @return parElem
	 */
	@SuppressWarnings({ "unchecked", "unused" })
	private Element makeElemTypeKirchhofThinPlate(Face face, AnalysisModel anModel, String elementType) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		String intOrderType             = ((String) face.getValue("INTEGRATION"));
		String elProbDriverId			= (String) face.getValue("PROBLEMDRIVER");
		
		ProblemDriver probDriver = this.createPDriverInstance(elProbDriverId);

		Element elem = null;			
		
		// Kirchhoff MZC Thin Plate with Numeric Integration
		if (elementType.equals("PlateKMZC_NI")) {
			if (shapeTxt.equals("Q4")) {
				elem = new Quadrilateral();
				Shape sh = femModel.getShape("MZC");
				if (sh == null) {
					femModel.getShapesList().add(new MZC());	
				}
				elem.setShape(femModel.getShape("MZC"));
				elem.setProblemDriver(probDriver); // new Parametric()
			} 
			this.setIntegrationOrder((ParametricElement) elem, intOrderType);
		}
		
		
		// Kirchhoff MZC Thin Plate with Analytic Integration
		if (elementType.equals("PlateKMZC_AI")) {
			if (shapeTxt.equals("Q4")) {
				elem = new ThinPlateElement();
				Shape sh = femModel.getShape("MZC");
				if (sh == null) {
					femModel.getShapesList().add(new MZC());	
				}
				elem.setShape(femModel.getShape("MZC"));
				elem.setProblemDriver(probDriver); // KirchhoffThinPlate()
			} 
		}
		
		
		// Kirchhoff BFS Thin Plate with Numeric Integration
		if (elementType.equals("PlateKBFS_NI")) {
			if (shapeTxt.equals("Q4")) {
				elem = new Quadrilateral();
				Shape sh = femModel.getShape("BFS");
				if (sh == null) {
					femModel.getShapesList().add(new BFS());	
				}
				elem.setShape(femModel.getShape("BFS"));
				elem.setProblemDriver(probDriver); // new Parametric()
			} 
			this.setIntegrationOrder((ParametricElement) elem, intOrderType);
		}
		
		
		// Kirchhoff BFS Thin Plate with Analytic Integration
		if (elementType.equals("PlateKBFS_AI")) {
			if (shapeTxt.equals("Q4")) {
				elem = new ThinPlateElement();
				Shape sh = femModel.getShape("BFS");
				if (sh == null) {
					femModel.getShapesList().add(new BFS());	
				}
				elem.setShape(femModel.getShape("BFS"));
				elem.setProblemDriver(probDriver); // KirchhoffThinPlate();
			} 
		}
		
		
		// Kirchhoff CKZ Thin Plate with Numeric Integration
		if (elementType.equals("PlateKCKZ_NI")) {
			if (shapeTxt.equals("T3")) {
				elem = new Triangular();
				Shape sh = femModel.getShape("CKZ");
				if (sh == null) {
					femModel.getShapesList().add(new CKZ());	
				}
				elem.setShape(femModel.getShape("CKZ"));
				elem.setProblemDriver(probDriver); // new Parametric()
			} 
			this.setIntegrationOrder((ParametricElement) elem, intOrderType);
		}
		
		
		// Kirchhoff CKZ Thin Plate with Analytic Integration
		if (elementType.equals("PlateKCKZ_AI")) {
			if (shapeTxt.equals("T3")) {
				elem = new TriangularThinPlate();
				Shape sh = femModel.getShape("CKZ");
				if (sh == null) {
					femModel.getShapesList().add(new CKZ());	
				}
				elem.setShape(femModel.getShape("CKZ"));
				elem.setProblemDriver(probDriver); // KirchhoffThinPlate()
			} 
		}

		
		// Kirchhoff Cowper Thin Plate with Numeric Integration
		if (elementType.equals("PlateKCowper_NI")) {
			if (shapeTxt.equals("T3")) {
				elem = new Triangular();
				Shape sh = femModel.getShape("Cowper");
				if (sh == null) {
					femModel.getShapesList().add(new Cowper());	
				}
				elem.setShape(femModel.getShape("Cowper"));
				elem.setProblemDriver(probDriver); // new Parametric()
			} 
			this.setIntegrationOrder((ParametricElement) elem, intOrderType);
		}
	
		
		// Kirchhoff Cowper Thin Plate with Analytic Integration
		if (elementType.equals("PlateKCowper_AI")) {
			if (shapeTxt.equals("T3")) {
				elem = new TriangularThinPlate();
				Shape sh = femModel.getShape("Cowper");
				if (sh == null) {
					femModel.getShapesList().add(new Cowper());	
				}
				elem.setShape(femModel.getShape("Cowper"));
				elem.setProblemDriver(probDriver); // KirchhoffThinPlate();
			} 
		}
		
		
		for (int j = 0; j < incidList.size(); j++) {
			elem.addNode(femModel.getNode(incidList.get(j)));
		}
		
		elem.setLabel(face.getId());
		elem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
		elem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
		elem.addDegeneration(femModel.getDegeneration(degenTxt));
		
		return elem;
	}	
	
//  ****************************************************************************
	
	
	/**
	 * Sets the Integration Order to the element.
	 * @param parElem The ParametricElement
	 * @param intOrderType The String that represents the intOrderType
	 */
	private void setIntegrationOrder(ParametricElement parElem, String intOrderType) {

		int[] io = new int[3];
		
		if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg17"))) { // Linear
			if ((parElem instanceof Bar) 
			 || (parElem instanceof Quadrilateral)
			 || (parElem instanceof Triangular)) {
				io[0] = 1;   io[1] = 1;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			}
			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg18"))) { // Quadratic
			if ((parElem instanceof Quadrilateral) || (parElem instanceof Bar)) {
				io[0] = 2;   io[1] = 2;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			} else if (parElem instanceof Triangular) {
				io[0] = 3;   io[1] = 0;   io[2] = 0;
				parElem.setIntegrationOrder(io);
			}
			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg19"))) { // Cubic
			if ((parElem instanceof Quadrilateral) || (parElem instanceof Bar)) {
				io[0] = 2;   io[1] = 2;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			} else if (parElem instanceof Triangular) {
				io[0] = 4;   io[1] = 0;   io[2] = 0;
				parElem.setIntegrationOrder(io);
			}
			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg19"))) { // Quartic
			if ((parElem instanceof Quadrilateral) || (parElem instanceof Bar)) {
				io[0] = 3;   io[1] = 3;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			} else if (parElem instanceof Triangular) {
				io[0] = 6;   io[1] = 0;   io[2] = 0;
				parElem.setIntegrationOrder(io);
			}
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes the loadings list.
	 */
	private void makeLoadingsList() {
		this.printLineSeparator();
		System.out.println("\nParser Step [7]: Loadings");
		this.printLineSeparator();
		System.out.println();
		
		ArrayList<MeshLoading> meshLoadings = this.meshModel.getLoadingList();
		
		for (int i = 0; i < meshLoadings.size(); i++) {
			MeshLoading meshLoading = meshLoadings.get(i);
			
			System.out.println("Loading[" + i + "]: " + meshLoading.getLabel());
			
			Loading femLoading = new Loading();
			femLoading.setLabel(meshLoading.getLabel());
			femLoading.setNodalValues(this.buildNodalLoadsMap(meshLoading));
			femLoading.setElmPointLoads(this.buildElemPointLoadsMap(meshLoading));
			femLoading.setElmLineLoads(this.buildLineLoadsMap(meshLoading));
			femLoading.setElmAreaLoads(this.buildAreaLoadsMap(meshLoading));
			femLoading.setElmThermalLoad(this.builtElmThermalLoad(meshLoading));
			femLoading.setIniEqNodalLoad(this.builtIniEqNodalLoads(meshLoading));
			
			this.femModel.add(femLoading);
			System.out.println("FEM Loading[" + i + "]: " + femModel.getLoadingList().get(i).getLabel() + "\n");
		}
		
	}
	
//  ****************************************************************************
	
	/**
	 * Makes the loading combination list.
	 */
	private void makeCombinationList() {
		this.printLineSeparator();
		System.out.println("\nParser Step [8]: Combinations");
		this.printLineSeparator();
		System.out.println();
		
		ArrayList<MeshLoadCombination> meshCombList = this.meshModel.getLoadCombinationsList();
		
		for (int i = 0; i < meshCombList.size(); i++) {
			MeshLoadCombination meshComb = meshCombList.get(i);

			LoadCombination femComb = new LoadCombination();
			femComb.setLabel(meshComb.getLabel());
			
			ArrayList<MeshLoadCase> meshCasesList = meshComb.getLoadCasesList();
			for (int j = 0; j < meshCasesList.size(); j++) {
				MeshLoadCase mlc = meshCasesList.get(j);
				
				LoadCase loadCase = new LoadCase();
				loadCase.setLabel(mlc.getLabel());
				loadCase.setIsIncremental(mlc.isIncremental());
				
				ScalarFunction function = mlc.getScalarFunction();
				loadCase.setScalarFunction(function);
				
				femComb.getLoadCasesList().add(loadCase);
				
				String sfId = function.getLabel();
				ScalarFunction temp = this.femModel.getScalarFunction(sfId);
				if (temp == null) {
					this.femModel.add(function);
				}
			}
			this.femModel.add(femComb);
			
			
			LoadCombination comb = femModel.getLoadCombinationsList().get(i);
			ArrayList<LoadCase> combLoadCases = comb.getLoadCasesList();
			String loadCasesTxt = "";
			for (int k = 0; k < combLoadCases.size(); k++) {
				loadCasesTxt += combLoadCases.get(k).getLabel() + " + ";
			}
			System.out.println("\tCombination[" + i + "]= " + comb.getLabel() + " >> LoadCases: " + loadCasesTxt);
		}
		LoadCombination firstCombination = this.femModel.getLoadCombinationsList().get(0);
		this.femModel.setCurrentLoadCombination(firstCombination.getLabel());
		
		this.printLineSeparator();
		System.out.println();
	}
	
//  ****************************************************************************
	
	/**
	 * Builds a HashMap to the node loads.
	 * @param meshLoading The MeshLoading
	 * @return mapNodalLoads
	 */
	private HashMap<Node, PointValues> buildNodalLoadsMap(MeshLoading meshLoading) {
		System.out.println("\n\tNodal Loads:");
		
		HashMap<Node, PointValues> newMap = new HashMap<Node, PointValues>();
		
		HashMap<Vertex, PointValues> meshNodalLoads = meshLoading.getNodalValues();
		ArrayList<Vertex> keysList = new ArrayList<Vertex>();
		
		Iterator<Vertex> itr = meshNodalLoads.keySet().iterator();
		while (itr.hasNext()) {
			keysList.add(itr.next());
		}
		for (int i = 0; i < keysList.size(); i++) {
			Vertex v = keysList.get(i);
			Node no = femModel.getNode(v.getId());
			DoublePointValues dpv = (DoublePointValues) meshLoading.getNodalValues(v);
			
			DoublePointValues loadValues = new DoublePointValues();
			
			// Verifying the plates and changing the attributes
			if ((meshAnalisysModel.getGlobalAnalysisModel() instanceof ReissnerMindlinPlate) 
			 || (meshAnalisysModel.getGlobalAnalysisModel() instanceof KirchhoffPlate)) {	
				loadValues = this.changePlateMoment(dpv);
			} else {
				loadValues = dpv;
			}
			
			String pvTxt = "";
			for (int j = 0; j < dpv.getSize(); j++) {
				pvTxt += "" + loadValues.getDoublePointValue(j) + " | ";
			}
			System.out.println("\tNo [" + no.getLabel() + "]  forces: " + pvTxt);
			
			newMap.put(no, loadValues);

		}
		
		return newMap;
	}
	
//  ****************************************************************************
	
	/**
	 * Builds a HashMap to the element point loads.
	 * @param meshLoading The MeshLoading
	 * @return mapNodalLoads
	 */
	private HashMap<Element, ArrayList<PointLoad>> buildElemPointLoadsMap(MeshLoading meshLoading) {
		System.out.println("\n\tElement Point Loads:");
		
		HashMap<Element, ArrayList<PointLoad>> newMap = new HashMap<Element, ArrayList<PointLoad>>();
		
		HashMap<String, ArrayList<MeshPointLoad>> meshElmPointLoads = meshLoading.getElmPointLoads();
		ArrayList<String> keysList = new ArrayList<String>();
		
		Iterator<String> itr = meshElmPointLoads.keySet().iterator();
		while (itr.hasNext()) {
			keysList.add(itr.next());
		}
		
		for (int i = 0; i < keysList.size(); i++) {
			String key = keysList.get(i);
			Element elem = femModel.getElement(key);
			
			ArrayList<PointLoad> newPointLoadList = new ArrayList<PointLoad>();
			
			ArrayList<MeshPointLoad> mplList = meshElmPointLoads.get(key);
			for (int j = 0; j < mplList.size(); j++) {
				MeshPointLoad mpl = mplList.get(j);
				PointLoad pl = new PointLoad();
				pl.setCoord(mpl.getCoord());
				
				DoublePointValues dpv = mpl.getLoads();
				DoublePointValues loadValues = new DoublePointValues();
				
				// Verifying the plates and changing the attributes
				if ((meshAnalisysModel.getGlobalAnalysisModel() instanceof ReissnerMindlinPlate) 
				 || (meshAnalisysModel.getGlobalAnalysisModel() instanceof KirchhoffPlate)) {	
					loadValues = this.changePlateMoment(dpv);
				} else {
					loadValues = dpv;
				}
				pl.setLoad(loadValues);
				newPointLoadList.add(pl);
				
				String pvTxt = "";
				for (int k = 0; k < mpl.getLoads().getSize(); k++) {
					pvTxt += "" + mpl.getLoads().getDoublePointValue(k) + " | ";
				}
				System.out.println("\tElem [" + elem.getLabel() + "]  forces: " + pvTxt);
			}
			newMap.put(elem, newPointLoadList);
		}
		
		return newMap;
	}	
	
//  ****************************************************************************
	
	/**
	 * Builds a HashMap to the line loads.
	 * @param meshLoading The MeshLoading
	 * @return mapNodalLoads
	 */
	private HashMap<Element, ArrayList<ElementLoad>> buildLineLoadsMap(MeshLoading meshLoading) {
		System.out.println("\n\tElement Line Loads:");
		
		HashMap<Element, ArrayList<ElementLoad>> newMap = new HashMap<Element, ArrayList<ElementLoad>>();
		
		HashMap<String, ArrayList<MeshElementLoad>> meshLineLoads = meshLoading.getElmLineLoads();
		ArrayList<String> keysList = new ArrayList<String>();
		
		Iterator<String> itr = meshLineLoads.keySet().iterator();
		while (itr.hasNext()) {
			keysList.add(itr.next());
		}
		
		for (int i = 0; i < keysList.size(); i++) {
			String key = keysList.get(i);
			
			ArrayList<ElementLoad> elemLineLoadList = new ArrayList<ElementLoad>();
			
			ArrayList<MeshElementLoad> meshElemLoadList = meshLineLoads.get(key);
			for (int j = 0; j < meshElemLoadList.size(); j++) {
            	ElementLoad elemLineLoad = new ElementLineLoad();
            	
            	MeshElementLoad mel = meshElemLoadList.get(j);
            	ArrayList<MeshPointLoad> mplList = mel.getPointLoadsList();
            	for (int k = 0; k < mplList.size(); k++) {
            		MeshPointLoad mpl = mplList.get(k);
            		PointLoad pl = new PointLoad();
            		pl.setCoord(mpl.getCoord());
            		
    				DoublePointValues dpv = mpl.getLoads();
    				DoublePointValues loadValues = new DoublePointValues();
    				
    				// Verifying the plates and changing the attributes
    				if ((meshAnalisysModel.getGlobalAnalysisModel() instanceof ReissnerMindlinPlate) 
    				 || (meshAnalisysModel.getGlobalAnalysisModel() instanceof KirchhoffPlate)) {	
    					loadValues = this.changePlateMoment(dpv);
    				} else {
    					loadValues = dpv;
    				}
    				pl.setLoad(loadValues);
            		elemLineLoad.add(pl);
            	}
            	elemLineLoad.initShape();
            	elemLineLoadList.add(elemLineLoad);
        	}
			Element elem = femModel.getElement(key);
			newMap.put(elem, elemLineLoadList);
		}
		
		return newMap;
	}
	
//  ****************************************************************************
	
	/**
	 * Builds a HashMap to the area loads.
	 * @param meshLoading The MeshLoading
	 * @return mapNodalLoads
	 */
	private HashMap<Element, ArrayList<ElementLoad>> buildAreaLoadsMap(MeshLoading meshLoading) {
		System.out.println("\n\tElement Area Loads:");
		
		HashMap<Element, ArrayList<ElementLoad>> newMap = new HashMap<Element, ArrayList<ElementLoad>>();
		
		HashMap<String, ArrayList<MeshElementLoad>> meshAreaLoads = meshLoading.getElmAreaLoads();
		ArrayList<String> keysList = new ArrayList<String>();
		
		Iterator<String> itr = meshAreaLoads.keySet().iterator();
		while (itr.hasNext()) {
			keysList.add(itr.next());
		}
		
		for (int i = 0; i < keysList.size(); i++) {
			String key = keysList.get(i);
			
			ArrayList<ElementLoad> elemAreaLoadList = new ArrayList<ElementLoad>();
			
			ArrayList<MeshElementLoad> meshElemLoadList = meshAreaLoads.get(key);
			for (int j = 0; j < meshElemLoadList.size(); j++) {
            	ElementLoad elemAreaLoad = new ElementAreaLoad();
            	
            	MeshElementLoad mel = meshElemLoadList.get(j);
            	ArrayList<MeshPointLoad> mplList = mel.getPointLoadsList();
            	for (int k = 0; k < mplList.size(); k++) {
            		MeshPointLoad mpl = mplList.get(k);
            		PointLoad pl = new PointLoad();
            		pl.setCoord(mpl.getCoord());
    				
            		DoublePointValues dpv = mpl.getLoads();
    				DoublePointValues loadValues = new DoublePointValues();
    				
    				// Verifying the plates and changing the attributes
    				if ((meshAnalisysModel.getGlobalAnalysisModel() instanceof ReissnerMindlinPlate) 
    				 || (meshAnalisysModel.getGlobalAnalysisModel() instanceof KirchhoffPlate)) {	
    					loadValues = this.changePlateMoment(dpv);
    				} else {
    					loadValues = dpv;
    				}
    				pl.setLoad(loadValues);
            		elemAreaLoad.add(pl);
            	}
            	elemAreaLoad.initShape();
            	elemAreaLoadList.add(elemAreaLoad);
        	}
			Element elem = femModel.getElement(key);
			newMap.put(elem, elemAreaLoadList);
		}
		
		return newMap;
	}	
	
//  ****************************************************************************
	
	/**
	 * Builds a HashMap to the thermal loads.
	 * @param meshLoading The MeshLoading
	 * @return mapThermalLoads
	 */
	private HashMap<Element, DoublePointValues> builtElmThermalLoad(MeshLoading meshLoading) {
		System.out.println("\n\tElement Thermal Loads:");
		
		HashMap<Element, DoublePointValues> newMapThermalLoads = new HashMap<Element, DoublePointValues>();
		
		HashMap<String, DoublePointValues> meshTempLoads = meshLoading.getThermalLoads();
		ArrayList<String> keysList = new ArrayList<String>();
		
		Iterator<String> itr = meshTempLoads.keySet().iterator();
		while (itr.hasNext()) {
			keysList.add(itr.next());
		}
		
		for (int i = 0; i < keysList.size(); i++) {
			String key = keysList.get(i);
			
			Element elem = femModel.getElement(key);
			DoublePointValues dpvTemp = meshTempLoads.get(key);
			newMapThermalLoads.put(elem, dpvTemp);
		}
		
		return newMapThermalLoads;
	}
	
//  ****************************************************************************
	
	/**
	 * Builds a ArrayList to the Initial Equivalent Nodal Loads.
	 * @param meshLoading The MeshLoading
	 * @return newIniEqLoadList
	 */
	private ArrayList<InitialEquivalentNodalLoad> builtIniEqNodalLoads(MeshLoading meshLoading) {
		System.out.println("\n\tElement Initial Equivalent Nodal Loads:");
		

		
		ArrayList<InitialEquivalentNodalLoad> newIniEqLoadList = new ArrayList<InitialEquivalentNodalLoad>();
		
		ArrayList<MeshInitialEquivalentNodalLoad> meshIniEqLoadList = meshLoading.getIniEqNodalLoad();
		
		if (!meshIniEqLoadList.isEmpty()) {
			for (int i = 0; i < meshIniEqLoadList.size(); i++) {
				MeshInitialEquivalentNodalLoad meshEqLoad1 = meshIniEqLoadList.get(i);
				MeshInitialEquivalentNodalLoad meshEqLoad2 = meshIniEqLoadList.get(i + 1);
				
				ArrayList<Integer> validDOFs = MeshAnalysisModel.getvalidDOFs(femModel.getGlobalAnalysisModel());
				DoublePointValues dpv1 = new DoublePointValues();
				DoublePointValues dpv2 = new DoublePointValues();

				for (int j = 0; j < validDOFs.size(); j++) {
					int pos = validDOFs.get(j);
					dpv1.addPointValue(meshEqLoad1.getLoads().getDoublePointValue(pos));
					dpv2.addPointValue(meshEqLoad2.getLoads().getDoublePointValue(pos));
				}
				
				InitialEquivalentNodalLoad eqnl1 = new InitialEquivalentNodalLoad();
				eqnl1.setElement(femModel.getElement(meshEqLoad1.getElement()));
				eqnl1.setNodeLabel(meshEqLoad1.getNodeLabel());
				eqnl1.setLoad(dpv1);
				newIniEqLoadList.add(eqnl1);
			
				InitialEquivalentNodalLoad eqnl2 = new InitialEquivalentNodalLoad();
				eqnl2.setElement(femModel.getElement(meshEqLoad2.getElement()));
				eqnl2.setNodeLabel(meshEqLoad2.getNodeLabel());
				eqnl2.setLoad(dpv2);
				newIniEqLoadList.add(eqnl2);
				
				i = i + 1;
			}
		}

		return newIniEqLoadList;
	}
	
//  ****************************************************************************
	
	/**
	 * This method is used only for plates. 
	 * It changes the fields Mx and My.
	 * @param dpv The DoublePointValues
	 * @return newValues
	 */
	private DoublePointValues changePlateMoment(DoublePointValues dpv) {
		
		System.out.println("\n\tPlate: changing loads...");
		double fz = dpv.getDoublePointValue(0);
		double mx = dpv.getDoublePointValue(1);
		double my = dpv.getDoublePointValue(2);
		System.out.println("\tPlate current load values: Fz: " + fz + "  Mx: " + mx + "  My: " + my);
		
		DoublePointValues newValues = new DoublePointValues();
		newValues.getDoublePointValue().add(fz);
		newValues.getDoublePointValue().add(my);
		newValues.getDoublePointValue().add(-1 * mx);
		
		double nfz = newValues.getDoublePointValue(0);
		double nmx = newValues.getDoublePointValue(1);
		double nmy = newValues.getDoublePointValue(2);
		
		System.out.println("\tPlate changed load values: Fz: " + nfz + "  Mx: " + nmx + "  My: " + nmy);
		
		return newValues;
	}
	
//  ****************************************************************************
	
	/**
	 * @param text The String that identifies the ProblemDriver
	 * @return probDriver
	 */
	private ProblemDriver createPDriverInstance(String text) {
		
		ProblemDriver probDriver = null;
		
		if (text.equals("Parametric")) {
			probDriver = new Parametric();
			
		} else if (text.equals("Frame")) {
			probDriver = new Frame();			
			
		} else if (text.equals("ReissnerMindlinThinPlate")) {
			probDriver = new ReissnerMindlinThinPlate();
			
		} else if (text.equals("RMThinPlateSubstituteShearStrain")) {
			probDriver = new RMThinPlateSubstituteShearStrain();
			
		} else if (text.equals("KirchhoffThinPlate")) {
			probDriver = new KirchhoffThinPlate();			
		
		} else if (text.equals("PhysicallyNonLinear")) {
			probDriver = new PhysicallyNonLinear();
			
		} else if (text.equals("FrameGeometricallyNonLinear")) {
			probDriver = new FrameGeometricallyNonLinear();
			
		} else if (text.equals("GeometricallyNonLinearUL")) {
			probDriver = new GeometricallyNonLinearUL();
			
		} else if (text.equals("GeometricallyNonLinearTL")) {
			probDriver = new GeometricallyNonLinearTL();
			
		} else if (text.equals("FluidFlow")) {
			probDriver = new FluidFlow();

		} else if (text.equals("NonLinearHeatTransfer")) {
			probDriver = new NonLinearHeatTransfer();
			
		}

		return probDriver;
	}
	
//  ****************************************************************************
	
	/**
	 * Prints a line separator.
	 */
	private void printLineSeparator() {
		for (int i = 0; i < 8; i++) {
			System.out.print("----------");
		}
	}
	
//  ****************************************************************************
	
	/**
	 * @return the meshModel
	 */
	public MeshPrepModel getMeshModel() {
		return meshModel;
	}

	/**
	 * @param meshModel the meshModel to set
	 */
	public void setMeshModel(MeshPrepModel meshModel) {
		this.meshModel = meshModel;
	}

	/**
	 * @return the femModel
	 */
	public FemModel getFemModel() {
		return femModel;
	}

	/**
	 * @param femModel the femModel to set
	 */
	public void setFemModel(FemModel femModel) {
		this.femModel = femModel;
	}

	/**
	 * @return the parserErrorCont
	 */
	public int getParserErrorCont() {
		return parserErrorCont;
	}

}
