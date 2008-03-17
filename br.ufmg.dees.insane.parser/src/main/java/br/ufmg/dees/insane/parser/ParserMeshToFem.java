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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelPTV;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.PolarVonMisesConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.VonMisesConstModel;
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
import br.ufmg.dees.insane.materialMedia.material.PolarLinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Bar;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.element.Triangular;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.LoadCase;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.model.femModel.load.Loading;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.BFSThinPlate;
import br.ufmg.dees.insane.model.femModel.problemDriver.CKZThinPlate;
import br.ufmg.dees.insane.model.femModel.problemDriver.CowperThinPlate;
import br.ufmg.dees.insane.model.femModel.problemDriver.Frame;
import br.ufmg.dees.insane.model.femModel.problemDriver.FrameGeometricallyNonLinear;
import br.ufmg.dees.insane.model.femModel.problemDriver.GeometricallyNonLinearTL;
import br.ufmg.dees.insane.model.femModel.problemDriver.GeometricallyNonLinearUL;
import br.ufmg.dees.insane.model.femModel.problemDriver.MZCThinPlate;
import br.ufmg.dees.insane.model.femModel.problemDriver.Parametric;
import br.ufmg.dees.insane.model.femModel.problemDriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.problemDriver.RMThinPlateSubstituteShearStrain;
import br.ufmg.dees.insane.model.femModel.problemDriver.ReissnerMindlinThinPlate;
import br.ufmg.dees.insane.model.femModel.shape.LinearCubic1DCart;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8;
import br.ufmg.dees.insane.model.femModel.shape.Q9;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.T10;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.model.femModel.shape.T6;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshElementLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCase;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshConcrete;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshPolarMaterial;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshVonMises;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshThicknessSection;
import br.ufmg.dees.insane.model.prep.mesh.tools.MeshAnalysisModel;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * This class represents a parser between MeshPrepModel and FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/01/2008
 * @version 15/02/2008
 */
public class ParserMeshToFem {

	private MeshPrepModel meshModel;
	private FemModel femModel;
	private ResourceBundle bundle;
	private int parserErrorCont = 0;
	private MeshAnalysisModel meshAnalisysModel;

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
			
		} else if (text.equals("PhysicallyNonLinear")) {
			probDriver = new PhysicallyNonLinear();
			
		} else if (text.equals("ReissnerMindlinThinPlate")) {
			probDriver = new ReissnerMindlinThinPlate();
			
		} else if (text.equals("RMThinPlateSubstituteShearStrain")) {
			probDriver = new RMThinPlateSubstituteShearStrain();
			
		} else if (text.equals("MZCThinPlate")) {
			probDriver = new MZCThinPlate();
			
		} else if (text.equals("BFSThinPlate")) {
			probDriver = new BFSThinPlate();
			
		} else if (text.equals("CKZThinPlate")) {
			probDriver = new CKZThinPlate();
			
		} else if (text.equals("CowperThinPlate")) {
			probDriver = new CowperThinPlate();
			
		} else if (text.equals("Frame")) {
			probDriver = new Frame();
			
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
			String msg = "ERROR: ProblemDriver not defined !";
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
		
		String gAnModelId = meshModel.getGlobalAnalysisModel();
		meshAnalisysModel.makeAnalysis(gAnModelId);
		
		AnalysisModel gAnModel = meshAnalisysModel.getAnalysisModel();

		if (gAnModel != null) {
			this.femModel.setGlobalAnalysisModel(gAnModel);
			this.femModel.add(gAnModel);
			System.out.println("\tGlobalAnalysisModel = " + femModel.getGlobalAnalysisModel());
		} else {
			String msg = "ERROR: Global Analysis Model not defined !";
			JOptionPane.showMessageDialog(null, msg, "PARSER Mesh To Fem", JOptionPane.ERROR_MESSAGE);
			parserErrorCont++;	
		}
	}	
	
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
				
		    	if (cmModelTxt.equals("CohesiveCrackConstModel")) {
					constModel = new CohesiveCrackConstModel();
				
		    	} else if (cmModelTxt.equals("LinearElasticConstModel")) {
					constModel = new LinearElasticConstModel();
				
		    	} else if (cmModelTxt.equals("MicroplaneConstModel")) {
					constModel = new MicroplaneConstModel();
				
		    	} else if (cmModelTxt.equals("MicroplaneConstModelPTV")) {
					constModel = new MicroplaneConstModelPTV();
				
		    	} else if (cmModelTxt.equals("OnePointConstModel")) {
					constModel = new OnePointConstModel();
				
		    	} else if (cmModelTxt.equals("PolarVonMisesConstModel")) {	
					constModel = new PolarVonMisesConstModel();
				
		    	} else if (cmModelTxt.equals("VonMisesConstModel")) {
					constModel = new VonMisesConstModel();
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
				}  else if (shapeTxt.equals("T3")) {
					shape = new T3();
				}  else if (shapeTxt.equals("T6")) {
					shape = new T6();
				}  else if (shapeTxt.equals("T10")) {
					shape = new T10();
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
			
			// >>> Implementa��o Futura	<<<
			//} else if (type.equals(bundle.getString("dlgCrossSec_msg12"))) { // Discrete
				//femModel.getDegenerationsList().add(degen);
				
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
			
			ArrayList<Integer> validLoads = meshAnalisysModel.getValidLoad();
			
			for (int j = 0; j < validLoads.size(); j++) {
				int pos = validLoads.get(j);
				bpvRestr.addPointValue(restr.getBooleanPointValue(pos));
				dpvPreStateVar.addPointValue(preStateVar.getDoublePointValue(pos));
				dpvCoefA.addPointValue(coefA.getDoublePointValue(pos));
				dpvCoefB.addPointValue(coefB.getDoublePointValue(pos));
				dpvCoefC.addPointValue(coefC.getDoublePointValue(pos));
			}

			no.setNodeValues(Node.DOF_LABELS, dofLabels);
			no.setNodeValues(Node.RESTRAINTS, bpvRestr); // Restraints
			no.setNodeValues(Node.PRE_STATE_VARIABLE, bpvRestr); // PreDisplacements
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
			
			String elementType  = (String) face.getValue("ELEMENT");
			String anModelTxt	= (String) face.getValue("ANALYSISMODEL");
			
			Element elem = null;
		    
			MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
			mam.makeAnalysis(anModelTxt);
		    AnalysisModel elemAnModel = mam.getAnalysisModel();
		    
		    AnalysisModel an = this.femModel.getAnalysisModel(elemAnModel.getLabel());
			if (an == null) {
				this.femModel.getAnalysisModelsList().add(elemAnModel);
			}
			
			if (elementType.equals("FrameElement")) {
				elem = ((Element) this.makeFrameElement(face, elemAnModel));
								
			} else if (elementType.equals("ParametricElement")) {
				elem = ((Element) this.makeParametricElement(face, elemAnModel));
			
//			} else if (elementType.equals("ParametricElementRI")) {
//				elem = ((Element) this.makeParametricElementRI(face, elemAnModel));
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
	private FrameElement makeFrameElement(Face face, AnalysisModel anModel) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		
	    FrameElement elem = new FrameElement();

	    for (int j = 0; j < incidList.size(); j++) {
	    	elem.addNode(femModel.getNode(incidList.get(j)));
	    }

	    elem.setLabel(face.getId());

	    System.out.println("Elem " + face.getId() + " AnModel= " + femModel.getAnalysisModel(anModel.getLabel())
	    		+ " CmModel= " + femModel.getConstitutiveModel(cmTxt));

	    elem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
	    elem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
	    elem.setShape(femModel.getShape(shapeTxt));
	    elem.setProblemDriver(new Frame());
	    elem.addDegeneration(femModel.getDegeneration(degenTxt));


	    BooleanPointValues bpvNoI = (BooleanPointValues) face.getValue("LIBERATIONS-I");
	    if (bpvNoI != null) {
	    	ElementNode elmNode = elem.getNode(0);
	    	elmNode.getElementNodeValues().put(ElementNode.LIBERATIONS, bpvNoI);
	    }
	    BooleanPointValues bpvNoJ = (BooleanPointValues) face.getValue("LIBERATIONS-J");
	    if (bpvNoJ != null) {
	    	ElementNode elmNode = elem.getNode(1);
	    	elmNode.getElementNodeValues().put(ElementNode.LIBERATIONS, bpvNoJ);
	    }

	    DoublePointValues dpvPSNoI = (DoublePointValues) face.getValue("PRE-DISPLACEMENTS-I");
	    if (dpvPSNoI != null) {
	    	ElementNode elmNode = elem.getNode(0);
	    	elmNode.getElementNodeValues().put(ElementNode.ELEMENT_PRE_STATE_VARIABLE, dpvPSNoI);
	    }
	    BooleanPointValues dpvPSNoJ = (BooleanPointValues) face.getValue("PRE-DISPLACEMENTS-J");
	    if (dpvPSNoJ != null) {
	    	ElementNode elmNode = elem.getNode(1);
	    	elmNode.getElementNodeValues().put(ElementNode.ELEMENT_PRE_STATE_VARIABLE, dpvPSNoJ);
	    }		

		return elem;
	}
	
//  ****************************************************************************
	
	/**
	 * Returns a ParametricElement.
	 * @param face The face that represents the element
	 * @param anModel The AnalysisModel
	 * @return parElem
	 */
	@SuppressWarnings({ "unchecked", "unused" })
	private ParametricElement makeParametricElement(Face face, AnalysisModel anModel) {
		String cmTxt		            = (String) face.getValue("CONSTMODEL");
		String shapeTxt 				= (String) face.getValue("SHAPE");
		ArrayList<String> incidList 	= (ArrayList<String>) face.getValue("INCIDENCE");
		ArrayList<String> intVertex 	= (ArrayList<String>) face.getValue("INTVERTEX");
		String degenTxt 				= (String) face.getValue("CROSSSECTION");
		String intOrderType             = ((String) face.getValue("INTEGRATION"));

		ParametricElement parElem = null;			
		
		if (shapeTxt.equals("Q4") || shapeTxt.equals("Q8") || shapeTxt.equals("Q9")) {
			parElem = new Quadrilateral();
			parElem.setShape(femModel.getShape(shapeTxt));

		} else if (shapeTxt.equals("T3") || shapeTxt.equals("T6") || shapeTxt.equals("T10")) {
			parElem = new Triangular();
			parElem.setShape(femModel.getShape(shapeTxt));
		
		} else if ((shapeTxt.equals("L2")) || (shapeTxt.equals("L3")) || (shapeTxt.equals("L4"))) {
			parElem = new Bar();
			parElem.setShape(femModel.getShape(shapeTxt));
		}
		
		for (int j = 0; j < incidList.size(); j++) {
			parElem.addNode(femModel.getNode(incidList.get(j)));
		}
		
		if (intVertex != null) {
			for (int k = 0; k < intVertex.size(); k++) {
				parElem.addNode(femModel.getNode(intVertex.get(k)));
			}
		}

		parElem.setLabel(face.getId());
		parElem.setAnalysisModel(femModel.getAnalysisModel(anModel.getLabel()));
		parElem.setConstitutiveModel(femModel.getConstitutiveModel(cmTxt));
		parElem.setProblemDriver(new Parametric());
		parElem.addDegeneration(femModel.getDegeneration(degenTxt));
		
		// Setting the Integration Order
		int[] io = new int[3];
		
		if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg17"))) { // Linear
			if ((parElem instanceof Quadrilateral) || (parElem instanceof Triangular)) {
				io[0] = 1;   io[1] = 1;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			}
			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg18"))) { // Quadratic
			if (parElem instanceof Quadrilateral) {
				io[0] = 2;   io[1] = 2;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			} else if (parElem instanceof Triangular) {
				io[0] = 3;   io[1] = 0;   io[2] = 0;
				parElem.setIntegrationOrder(io);
			}
			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg19"))) { // Cubic
			if (parElem instanceof Quadrilateral) {
				io[0] = 2;   io[1] = 2;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			} else if (parElem instanceof Triangular) {
				io[0] = 4;   io[1] = 0;   io[2] = 0;
				parElem.setIntegrationOrder(io);
			}
			
		} else if (intOrderType.equals(bundle.getString("cmdElemAttributes_msg19"))) { // Quartic
			if (parElem instanceof Quadrilateral) {
				io[0] = 3;   io[1] = 3;   io[2] = 1;
				parElem.setIntegrationOrder(io);
			} else if (parElem instanceof Triangular) {
				io[0] = 6;   io[1] = 0;   io[2] = 0;
				parElem.setIntegrationOrder(io);
			}
		}
	    
		return parElem;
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
			//femLoading.setElmThermalLoad((this.builtElmThermalLoad(meshLoading));
			//femLoading.setIniEqNodalLoad((this.builtIniEqNodalLoads(meshLoading));
			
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
			PointValues pv = meshLoading.getNodalValues(v);
			
			String pvTxt = "";
			for (int j = 0; j < pv.getSize(); j++) {
				pvTxt += "" + pv.getDoublePointValue(j) + " | ";
			}
			System.out.println("\tNo [" + no.getLabel() + "]  forces: " + pvTxt);
			newMap.put(no, pv);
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
				pl.setLoad(mpl.getLoads());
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
            		pl.setLoad(mpl.getLoads());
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
            		pl.setLoad(mpl.getLoads());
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
