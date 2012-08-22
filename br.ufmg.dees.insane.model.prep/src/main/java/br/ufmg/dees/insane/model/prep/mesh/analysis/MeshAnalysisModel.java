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
package br.ufmg.dees.insane.model.prep.mesh.analysis;

import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.Heterosis;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.analysisModel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;


/**
 * This class makes the Global Analysis Model from a analyisModelId.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/02/2008
 * @version 09/05/2008
 */
public class MeshAnalysisModel {
	
	private ArrayList<String> idMaterialList;
	private AnalysisModel globalAnalysisModel;
	private ResourceBundle bundle;
	private String 	problemDriverBar, problemDriverPlane;
	private String 	elementTypeBar, elementTypePlane;
	private String 	elementShapeBar, elementShapePlane; 
	private String 	analysisModelBar, analysisModelPlane;
	private boolean enableLoadButtons;
	
// *****************************************************************************	
	
	/**
	 * Default constructor.
	 * @param b The ResourceBundle
	 */
	public MeshAnalysisModel(ResourceBundle b) {
		this.bundle = b;
	}
	
// *****************************************************************************	
	
	/**
	 * Returns an ArrayList with the strings that identifies the AnalysisModel.
	 * @return gAnModelTypes
	 */
	public ArrayList<String> getAnalysisTypeList() {
		ArrayList<String> anTypeList  = new ArrayList<String>();
		
		anTypeList.add(bundle.getString("dlgAnalysis_msg1"));  // Beam
		anTypeList.add(bundle.getString("dlgAnalysis_msg2"));  // Plane Frame
		anTypeList.add(bundle.getString("dlgAnalysis_msg3"));  // Plane Truss
		anTypeList.add(bundle.getString("dlgAnalysis_msg4"));  // Grid
		anTypeList.add(bundle.getString("dlgAnalysis_msg5"));  // Space Frame
		anTypeList.add(bundle.getString("dlgAnalysis_msg6"));  // Space Truss
		anTypeList.add(bundle.getString("dlgAnalysis_msg7"));  // Plane Stress
		anTypeList.add(bundle.getString("dlgAnalysis_msg8"));  // Plane Strain
		anTypeList.add(bundle.getString("dlgAnalysis_msg9"));  // Axisymmetric
		
		anTypeList.add(bundle.getString("dlgAnalysis_msg10")); // Euler Space Frame
		anTypeList.add(bundle.getString("dlgAnalysis_msg11")); // Timoshenko Space Frame
		
		anTypeList.add(bundle.getString("dlgAnalysis_msg12")); // Reissner Mindlin Thick Plate
		anTypeList.add(bundle.getString("dlgAnalysis_msg13")); // Reissner Mindlin Thin Plate with Reduced Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg14")); // Reissner Mindlin Thin Plate with Seletive Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg15")); // Reissner Mindlin Thin Plate with Substitutive Shear Strain
		anTypeList.add(bundle.getString("dlgAnalysis_msg16")); // Reissner Mindlin Heterosis Thin Plate
		anTypeList.add(bundle.getString("dlgAnalysis_msg17")); // Reissner Mindlin Heterosis Thin Plate with Reduced Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg18")); // Kirchhoff MZC Thin Plate with Numeric Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg19")); // Kirchhoff MZC Thin Plate with Analytic Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg20")); // Kirchhoff BFS Thin Plate with Numeric Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg21")); // Kirchhoff BFS Thin Plate with Analytic Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg22")); // Kirchhoff CKZ Thin Plate with Numeric Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg23")); // Kirchhoff CKZ Thin Plate with Analytic Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg24")); // Kirchhoff Cowper Thin Plate with Numeric Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg25")); // Kirchhoff Cowper Thin Plate with Analytic Integration
		anTypeList.add(bundle.getString("dlgAnalysis_msg26")); // 1D Straight Line
		anTypeList.add(bundle.getString("dlgAnalysis_msg27")); // 2D Straight Line
		anTypeList.add(bundle.getString("dlgAnalysis_msg28")); // 3D Straight Line
		anTypeList.add(bundle.getString("dlgAnalysis_msg29")); // Solid
		anTypeList.add(bundle.getString("dlgAnalysis_msg30")); // Micropolar Continua Plane Stress
		anTypeList.add(bundle.getString("dlgAnalysis_msg31")); // Micropolar Continua Plane Strain
		
		anTypeList.add(bundle.getString("dlgAnalysis_msg1001")); // Timoshenko Space Frame + Reissner Mindlin Thick Plate
		anTypeList.add(bundle.getString("dlgAnalysis_msg1002")); // Euler Space Frame + Kirchhoff Thin Plate with MZC Element
		anTypeList.add(bundle.getString("dlgAnalysis_msg1003")); // Plane Frame + Plane Stress
		
		return anTypeList;
	}
	
// ****************************************************************************
	
	/**
	 * @return list
	 */
	public String[] getFramedAnalysisList() {
		
		ArrayList<String> analysisModelList = this.getAnalysisTypeList();
		String[] anModelOptions = new String[8];
		
		anModelOptions[0] = analysisModelList.get(0);
		anModelOptions[1] = analysisModelList.get(1);
		anModelOptions[2] = analysisModelList.get(2);
		anModelOptions[3] = analysisModelList.get(3);
		anModelOptions[4] = analysisModelList.get(4);
		anModelOptions[5] = analysisModelList.get(5);
		anModelOptions[6] = analysisModelList.get(9);
		anModelOptions[7] = analysisModelList.get(10);
		
		return anModelOptions;
	}
	
// ****************************************************************************
	
	/**
	 * @return list
	 */
	public String[] getUnidimensionalAnalysisList() {
		
		ArrayList<String> analysisModelList = this.getAnalysisTypeList();
		String[] anModelOptions = new String[3];
		
		anModelOptions[0] = analysisModelList.get(25);
		anModelOptions[1] = analysisModelList.get(26);
		anModelOptions[2] = analysisModelList.get(27);
		
		return anModelOptions;
	}
	
// ****************************************************************************
	
	/**
	 * @return list
	 */
	public String[] getReissnerMindlinAnalysisList() {
		
		ArrayList<String> analysisModelList = this.getAnalysisTypeList();
		String[] anModelOptions = new String[6];
		
		anModelOptions[0] = analysisModelList.get(11);
		anModelOptions[1] = analysisModelList.get(12);
		anModelOptions[2] = analysisModelList.get(13);
		anModelOptions[3] = analysisModelList.get(14);
		anModelOptions[4] = analysisModelList.get(15);
		anModelOptions[5] = analysisModelList.get(16);
		
		return anModelOptions;
	}	
	
// ****************************************************************************
	
	/**
	 * @return list
	 */
	public String[] getKirchhoffAnalysisList() {
		
		ArrayList<String> analysisModelList = this.getAnalysisTypeList();
		String[] anModelOptions = new String[8];
		
		anModelOptions[0] = analysisModelList.get(17);
		anModelOptions[1] = analysisModelList.get(18);
		anModelOptions[2] = analysisModelList.get(19);
		anModelOptions[3] = analysisModelList.get(20);
		anModelOptions[4] = analysisModelList.get(21);
		anModelOptions[5] = analysisModelList.get(22);
		anModelOptions[6] = analysisModelList.get(23);
		anModelOptions[7] = analysisModelList.get(24);
		
		return anModelOptions;
	}	
	
// ****************************************************************************
	
	/**
	 * @return list
	 */
	public String[] getPlaneAnalysisList() {
		
		ArrayList<String> analysisModelList = this.getAnalysisTypeList();
		String[] anModelOptions = new String[5];
		
		anModelOptions[0] = analysisModelList.get(6);
		anModelOptions[1] = analysisModelList.get(7);
		anModelOptions[2] = analysisModelList.get(8);
		anModelOptions[3] = analysisModelList.get(29);
		anModelOptions[4] = analysisModelList.get(30);
		
		return anModelOptions;
	}
	
// ****************************************************************************
	
	/**
	 * @return list
	 */
	public String[] getCombinedAnalysisList() {
		
		ArrayList<String> analysisModelList = this.getAnalysisTypeList();
		String[] anModelOptions = new String[3];
		
		anModelOptions[0] = analysisModelList.get(31);
		anModelOptions[1] = analysisModelList.get(32);
		anModelOptions[2] = analysisModelList.get(33);
		
		return anModelOptions;
	}	
	

// ****************************************************************************
	
	/**
	 * Returns the Global Analysis Model from an Id.
	 * @param analysisTypeId The String to identify the Analysis Model.
	 */
	public void makeAnalysisModel(String analysisTypeId) {
		ArrayList<String> analysisTypeList = this.getAnalysisTypeList();
		analysisModelBar 	= "NULL";
		analysisModelPlane 	= "NULL";
		elementTypeBar 		= "NULL";
		elementTypePlane 	= "NULL";
		problemDriverBar 	= "NULL";
		problemDriverPlane 	= "NULL";
		elementShapeBar 	= "NULL";
		elementShapePlane 	= "NULL";
		
		idMaterialList      = new ArrayList<String>();

		
		if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(0))) { // Beam [Tab-Roque = 1]
			globalAnalysisModel = new Beam();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "FrameElement";
			elementShapeBar 	= "LinearCubic1DCart";
			problemDriverBar 	= "Frame";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(1))) { // Plane Frame [Tab-Roque = 3]
			globalAnalysisModel = new PlaneFrame();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "FrameElement";
			elementShapeBar 	= "LinearCubic1DCart";
			problemDriverBar 	= "Frame";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(2))) { // Plane Truss [Tab-Roque = 4]
			globalAnalysisModel = new PlaneTruss();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "FrameElement";
			elementShapeBar 	= "LinearCubic1DCart";
			problemDriverBar 	= "Frame";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(3))) { // Grid [Tab-Roque = 2]
			globalAnalysisModel = new Grid();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "FrameElement";
			elementShapeBar 	= "LinearCubic1DCart";
			problemDriverBar 	= "Frame";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(4))) { // Space Frame [Tab-Roque = 5]
			globalAnalysisModel = new SpaceFrame();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "FrameElement";
			elementShapeBar 	= "LinearCubic1DCart";
			problemDriverBar 	= "Frame";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(5))) { // Space Truss [Tab-Roque = 6]
			globalAnalysisModel = new SpaceTruss();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "FrameElement";
			elementShapeBar 	= "LinearCubic1DCart";
			problemDriverBar 	= "Frame";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(6))) { // Plane Stress
			globalAnalysisModel = new PlaneStress();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(7))) { // Plane Strain
			globalAnalysisModel = new PlaneStrain();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
		
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(8))) { // Axisymmetric
			globalAnalysisModel = new Axisymmetric();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(9))) { // Euler Space Frame
			globalAnalysisModel = new EulerSpaceFrame();
			analysisModelBar  	= globalAnalysisModel.getLabel();
			elementTypeBar 		= "BarElement";
			elementShapeBar 	= "HermiteL2";
			problemDriverBar 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearPlasticIsotropic");
			idMaterialList.add("BilinearPlasticIsotropic");
			idMaterialList.add("CarreiraIngraffea");
			idMaterialList.add("ConcreteCarreira");
			idMaterialList.add("ConcreteEC2");
			idMaterialList.add("ConcreteIzzudin2002");
			idMaterialList.add("ConcreteNB1");
			idMaterialList.add("ConcreteSun1993");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(10))) { // Timoshenko Space Frame
			globalAnalysisModel = new TimoshenkoSpaceFrame();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "BarElement";
			elementShapeBar 	= "NULL"; // L2, L3 or L4
			problemDriverBar 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearPlasticIsotropic");
			idMaterialList.add("BilinearPlasticIsotropic");
			idMaterialList.add("CarreiraIngraffea");
			idMaterialList.add("ConcreteCarreira");
			idMaterialList.add("ConcreteEC2");
			idMaterialList.add("ConcreteIzzudin2002");
			idMaterialList.add("ConcreteNB1");
			idMaterialList.add("ConcreteSun1993");
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(11))) { // Reissner Mindlin Thick Plate
			globalAnalysisModel = new ReissnerMindlinPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(12))) { // Reissner Mindlin Thin Plate with Reduced Integration
			globalAnalysisModel = new ReissnerMindlinPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateRMRI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(13))) { // Reissner Mindlin Thin Plate with Seletive Integration
			globalAnalysisModel = new ReissnerMindlinPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateRMSI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "ReissnerMindlinThinPlate";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(14))) { // Reissner Mindlin Thin Plate with Substitutive Shear Strain
			globalAnalysisModel = new ReissnerMindlinPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateRMSSS";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "RMThinPlateSubstituteShearStrain";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");

			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(15))) { // Reissner Mindlin Heterosis Thin Plate
			globalAnalysisModel = new Heterosis();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateRMH";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(16))) { // Reissner Mindlin Heterosis Thin Plate with Reduced Integration 
			globalAnalysisModel = new Heterosis();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateRMHRI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "ReissnerMindlinThinPlate";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");			
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(17))) { // Kirchhoff MZC Thin Plate with Numeric Integration
			globalAnalysisModel = new MZCKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKMZC_NI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(18))) { // Kirchhoff MZC Thin Plate with Analytic Integration
			globalAnalysisModel = new MZCKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKMZC_AI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "KirchhoffThinPlate";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");			

			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(19))) { // Kirchhoff BFS Thin Plate with Numeric Integration
			globalAnalysisModel = new BFSKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKBFS_NI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(20))) { // Kirchhoff BFS Thin Plate with Analytic Integration
			globalAnalysisModel = new BFSKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKBFS_AI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "KirchhoffThinPlate";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");			
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(21))) { // Kirchhoff CKZ Thin Plate with Numeric Integration
			globalAnalysisModel = new CKZKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKCKZ_NI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(22))) { // Kirchhoff CKZ Thin Plate with Analytic Integration
			globalAnalysisModel = new CKZKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKCKZ_AI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "KirchhoffThinPlate";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");			
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(23))) { // Kirchhoff Cowper Thin Plate with Numeric Integration
			globalAnalysisModel = new CowperKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKCowper_NI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");
			
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(24))) { // Kirchhoff Cowper Thin Plate with Analytic Integration  
			globalAnalysisModel = new CowperKirchhoffPlate();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "PlateKCowper_AI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "KirchhoffThinPlate";
			enableLoadButtons 	= false;
			idMaterialList.add("LinearElasticIsotropic");			
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(25))) { // 1D Straight Line
			globalAnalysisModel = new Line_1D();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "BarElement";
			elementShapeBar 	= "NULL";
			problemDriverBar 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("VonMises");
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(26))) { // 2D Straight Line
			globalAnalysisModel = new Line_2D();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "BarElement";
			elementShapeBar 	= "NULL";
			problemDriverBar 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("VonMises");
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(27))) { // 3D Straight Line
			globalAnalysisModel = new Line_3D();
			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "BarElement";
			elementShapeBar 	= "NULL";
			problemDriverBar 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("VonMises");

			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(28))) { // Solid
			globalAnalysisModel = new Solid();
			analysisModelBar    = "NULL";
			elementTypeBar 		= "NULL";
			elementShapeBar 	= "NULL";
			problemDriverBar 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
			

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(29))) { // Micropolar Continua Plane Stress
			globalAnalysisModel = new PolarPlaneStress();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("PolarLinearElasticIsotropic");
			idMaterialList.add("PolarVonMises");
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(30))) { // Micropolar Continua Plane Strain
			globalAnalysisModel = new PolarPlaneStrain();
			analysisModelPlane  = globalAnalysisModel.getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("PolarLinearElasticIsotropic");
			idMaterialList.add("PolarVonMises");
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(31))) { // Timoshenko Space Frame + Reissner Mindlin Thick Plate
			globalAnalysisModel = new TimoshenkoSpaceFrame();
			
			analysisModelBar	= (new TimoshenkoSpaceFrame()).getLabel();
			elementTypeBar 		= "BarElement";
			elementShapeBar 	= "NULL";
			problemDriverBar 	= "Parametric";

			analysisModelPlane	= (new ReissnerMindlinPlate()).getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";
			
			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
		

		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(32))) { // Euler Space Frame + Kirchhoff Thin Plate with MZC Element
			globalAnalysisModel = new EulerSpaceFrame();
			
			analysisModelBar	= (new EulerSpaceFrame()).getLabel();
			elementTypeBar 		= "BarElement";
			elementShapeBar 	= "HermiteL2";
			problemDriverBar 	= "Parametric";

			analysisModelPlane	= (new MZCKirchhoffPlate()).getLabel();
			elementTypePlane 	= "PlateKMZC_NI";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";

			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");
			
			
		} else if (analysisTypeId.equalsIgnoreCase(analysisTypeList.get(33))) { // Plane Frame + Plane Stress
			globalAnalysisModel = new PlaneFrame();

			analysisModelBar    = globalAnalysisModel.getLabel();
			elementTypeBar 		= "FrameElement";
			elementShapeBar 	= "LinearCubic1DCart";
			problemDriverBar 	= "Frame";

			analysisModelPlane 	= (new PlaneStress()).getLabel();
			elementTypePlane 	= "ParametricElement";
			elementShapePlane 	= "NULL";
			problemDriverPlane 	= "Parametric";

			enableLoadButtons 	= true;
			idMaterialList.add("LinearElasticIsotropic");			
		}		
	}

//  ****************************************************************************
	
	/**
	 * Returns the cells of the load table that can be modified.
	 * @param anModel The AnalysisModel
	 * @return loadTableCellsEditable
	 */
	public static ArrayList<Integer> getLoadTableOpenedCell(AnalysisModel anModel) {
		ArrayList<Integer> loadTableOpenedCells = new ArrayList<Integer>();
		
		StringPointValues dofsList = anModel.getDOFLabels();
		for (int i = 0; i < dofsList.getSize(); i++) {
			String dof = dofsList.getStringPointValue(i);
			if (dof.equalsIgnoreCase("Dx")) {
				loadTableOpenedCells.add(4);
				
			} else if (dof.equalsIgnoreCase("Dy")) {
				loadTableOpenedCells.add(5);
				
			} else if (dof.equalsIgnoreCase("Dz")) {
				loadTableOpenedCells.add(6);
				
			} else if (dof.equalsIgnoreCase("Rx")) {
				loadTableOpenedCells.add(7);
				
			} else if (dof.equalsIgnoreCase("Ry")) {
				loadTableOpenedCells.add(8);
				
			} else if (dof.equalsIgnoreCase("Rz")) {
				loadTableOpenedCells.add(9);
			}
		}
		
		return loadTableOpenedCells;
	}
	
//  ****************************************************************************
	
	/**
	 * Returns an ArrayList (Boolean) with the node attribute's fields that can be changed.
	 * @param anModel The AnalysisModel
	 * @return nodeAttrField
	 */
	public static boolean[] getNodeAttrEnableFields(AnalysisModel anModel) {
		boolean[] nodeAttrField = new boolean[9];
		
		for (int i = 0; i < 9; i++) {
			nodeAttrField[i] = false;
		}
		
		StringPointValues dofsList = anModel.getDOFLabels();
		for (int i = 0; i < dofsList.getSize(); i++) {
			String dof = dofsList.getStringPointValue(i);
			if (dof.equalsIgnoreCase("Dx")) {
				nodeAttrField[0] = true;
				
			} else if (dof.equalsIgnoreCase("Dy")) {
				nodeAttrField[1] = true;
				
			} else if (dof.equalsIgnoreCase("Dz")) {
				nodeAttrField[2] = true;
				
			} else if (dof.equalsIgnoreCase("Rx")) {
				nodeAttrField[3] = true;
				
			} else if (dof.equalsIgnoreCase("Ry")) {
				nodeAttrField[4] = true;
				
			} else if (dof.equalsIgnoreCase("Rz")) {
				nodeAttrField[5] = true;
			
			} else if (dof.equalsIgnoreCase("Wxx")) {
				nodeAttrField[6] = true;
			
			} else if (dof.equalsIgnoreCase("Wxy")) {
				nodeAttrField[7] = true;
			
			} else if (dof.equalsIgnoreCase("Wyy")) {
				nodeAttrField[8] = true;
			}
		}
		
		return nodeAttrField;
	}	
	
	
//  ****************************************************************************
	
	/**
	 * Returns an ArrayList (Integer) with numbers that represents the validDOFs.
	 * @param anModel The AnalysisModel
	 * @return validDOFs
	 */
	public static ArrayList<Integer> getvalidDOFs(AnalysisModel anModel) {
		ArrayList<Integer> validDOFs = new ArrayList<Integer>();
		
		StringPointValues dofsList = anModel.getDOFLabels();
		for (int i = 0; i < dofsList.getSize(); i++) {
			String dof = dofsList.getStringPointValue(i);
			if (dof.equalsIgnoreCase("Dx")) {
				validDOFs.add(0);
				
			} else if (dof.equalsIgnoreCase("Dy")) {
				validDOFs.add(1);
				
			} else if (dof.equalsIgnoreCase("Dz")) {
				validDOFs.add(2);
				
			} else if (dof.equalsIgnoreCase("Rx")) {
				validDOFs.add(3);
				
			} else if (dof.equalsIgnoreCase("Ry")) {
				validDOFs.add(4);
				
			} else if (dof.equalsIgnoreCase("Rz")) {
				validDOFs.add(5);
			
			} else if (dof.equalsIgnoreCase("Wxx")) {
				validDOFs.add(6);
			
			} else if (dof.equalsIgnoreCase("Wxy")) {
				validDOFs.add(7);
			
			} else if (dof.equalsIgnoreCase("Wyy")) {
				validDOFs.add(8);
			}
		}
		
		return validDOFs;
	}		

//  ****************************************************************************
	
	/**
	 * @return the idMaterialList
	 */
	public ArrayList<String> getIdMaterialList() {
		return idMaterialList;
	}

//  ****************************************************************************
	
	/**
	 * @return the problemDriverBar
	 */
	public String getProblemDriverBar() {
		return problemDriverBar;
	}

	/**
	 * @param problemDriverBar the problemDriverBar to set
	 */
	public void setProblemDriverBar(String problemDriverBar) {
		this.problemDriverBar = problemDriverBar;
	}

	/**
	 * @return the problemDriverPlane
	 */
	public String getProblemDriverPlane() {
		return problemDriverPlane;
	}

	/**
	 * @param problemDriverPlane the problemDriverPlane to set
	 */
	public void setProblemDriverPlane(String problemDriverPlane) {
		this.problemDriverPlane = problemDriverPlane;
	}

//  ****************************************************************************
	
	/**
	 * @return the elementTypeBar
	 */
	public String getElementTypeBar() {
		return elementTypeBar;
	}

	/**
	 * @param elementTypeBar the elementTypeBar to set
	 */
	public void setElementTypeBar(String elementTypeBar) {
		this.elementTypeBar = elementTypeBar;
	}

	/**
	 * @return the elementTypePlane
	 */
	public String getElementTypePlane() {
		return elementTypePlane;
	}

	/**
	 * @param elementTypePlane the elementTypePlane to set
	 */
	public void setElementTypePlane(String elementTypePlane) {
		this.elementTypePlane = elementTypePlane;
	}

//  ****************************************************************************
	
	/**
	 * @return the elementShapeBar
	 */
	public String getElementShapeBar() {
		return elementShapeBar;
	}

	/**
	 * @param elementShapeBar the elementShapeBar to set
	 */
	public void setElementShapeBar(String elementShapeBar) {
		this.elementShapeBar = elementShapeBar;
	}

	/**
	 * @return the elementShapePlane
	 */
	public String getElementShapePlane() {
		return elementShapePlane;
	}

	/**
	 * @param elementShapePlane the elementShapePlane to set
	 */
	public void setElementShapePlane(String elementShapePlane) {
		this.elementShapePlane = elementShapePlane;
	}

//  ****************************************************************************
	
	/**
	 * @return the analysisModelBar
	 */
	public String getAnalysisModelBar() {
		return analysisModelBar;
	}

	/**
	 * @param analysisModelBar the analysisModelBar to set
	 */
	public void setAnalysisModelBar(String analysisModelBar) {
		this.analysisModelBar = analysisModelBar;
	}

	/**
	 * @return the analysisModelPlane
	 */
	public String getAnalysisModelPlane() {
		return analysisModelPlane;
	}

	/**
	 * @param analysisModelPlane the analysisModelPlane to set
	 */
	public void setAnalysisModelPlane(String analysisModelPlane) {
		this.analysisModelPlane = analysisModelPlane;
	}
	
//  ****************************************************************************
	
	/**
	 * @return the gAnModel
	 */
	public AnalysisModel getGlobalAnalysisModel() {
		return globalAnalysisModel;
	}	

//  ****************************************************************************
	
	/**
	 * @return the enableLoadButtons
	 */
	public boolean isEnableLoadButtons() {
		return enableLoadButtons;
	}

	/**
	 * @param enableLoadButtons the enableLoadButtons to set
	 */
	public void setEnableLoadButtons(boolean enableLoadButtons) {
		this.enableLoadButtons = enableLoadButtons;
	}  

//  ****************************************************************************	
}
