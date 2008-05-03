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
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;


/**
 * This class makes the Global Analysis Model from a analyisModelId.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/02/2008
 * @version 03/05/2008
 */
public class MeshAnalysisModel {
	
	private ArrayList<Integer> tableCellsEditable;
	private ArrayList<Integer> validDOFs;
	private ArrayList<String> idMaterialList;
	private boolean[] nodeAttrField;
	private AnalysisModel gAnModel;
	private ResourceBundle bundle;
	
// *****************************************************************************	
	
	/**
	 * Default constructor.
	 * @param b The ResourceBundle
	 */
	public MeshAnalysisModel(ResourceBundle b) {
		this.bundle = b;
		tableCellsEditable = new ArrayList<Integer>();
		validDOFs          = new ArrayList<Integer>();
		idMaterialList     = new ArrayList<String>();
		nodeAttrField      = new boolean[9];
	}
	
// *****************************************************************************	
	
	/**
	 * Returns an ArrayList with the strings that identifies the AnalysisModel.
	 * @return gAnModelTypes
	 */
	public ArrayList<String> getAnalysisModelList() {
		ArrayList<String> anModelList  = new ArrayList<String>();
		
		anModelList.add(bundle.getString("dlgAnalysis_msg1"));  // Beam
		anModelList.add(bundle.getString("dlgAnalysis_msg2"));  // Plane Frame
		anModelList.add(bundle.getString("dlgAnalysis_msg3"));  // Plane Truss
		anModelList.add(bundle.getString("dlgAnalysis_msg4"));  // Grid
		anModelList.add(bundle.getString("dlgAnalysis_msg5"));  // Space Frame
		anModelList.add(bundle.getString("dlgAnalysis_msg6"));  // Space Truss
		anModelList.add(bundle.getString("dlgAnalysis_msg7"));  // Plane Stress
		anModelList.add(bundle.getString("dlgAnalysis_msg8"));  // Plane Strain
		anModelList.add(bundle.getString("dlgAnalysis_msg9"));  // Axisymmetric
		
		anModelList.add(bundle.getString("dlgAnalysis_msg10")); // Euler Space Frame
		anModelList.add(bundle.getString("dlgAnalysis_msg11")); // Timoshenko Space Frame
		
		anModelList.add(bundle.getString("dlgAnalysis_msg12")); // Reissner Mindlin Thick Plate
		anModelList.add(bundle.getString("dlgAnalysis_msg13")); // Reissner Mindlin Thin Plate with Reduced Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg14")); // Reissner Mindlin Thin Plate with Seletive Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg15")); // Reissner Mindlin Thin Plate with Substitutive Shear Strain
		anModelList.add(bundle.getString("dlgAnalysis_msg16")); // Reissner Mindlin Heterosis Thin Plate
		anModelList.add(bundle.getString("dlgAnalysis_msg17")); // Reissner Mindlin Heterosis Thin Plate with Reduced Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg18")); // Kirchhoff MZC Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg19")); // Kirchhoff MZC Thin Plate with Analytic Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg20")); // Kirchhoff BFS Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg21")); // Kirchhoff BFS Thin Plate with Analytic Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg22")); // Kirchhoff CKZ Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg23")); // Kirchhoff CKZ Thin Plate with Analytic Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg24")); // Kirchhoff Cowper Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg25")); // Kirchhoff Cowper Thin Plate with Analytic Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg26")); // 1D Straight Line
		anModelList.add(bundle.getString("dlgAnalysis_msg27")); // 2D Straight Line
		anModelList.add(bundle.getString("dlgAnalysis_msg28")); // 3D Straight Line
		anModelList.add(bundle.getString("dlgAnalysis_msg29")); // Solid
		anModelList.add(bundle.getString("dlgAnalysis_msg30")); // Micropolar Continua Plane Stress
		anModelList.add(bundle.getString("dlgAnalysis_msg31")); // Micropolar Continua Plane Strain
		
		anModelList.add(bundle.getString("dlgAnalysis_msg1001")); // [101] Framed + Plane
		
		
		return anModelList;
	}

// ****************************************************************************
	
	/**
	 * Returns the Global Analysis Model from an Id.
	 * @param gAnModelId The String to identify the Analysis Model.
	 */
	public void makeAnalysis(String gAnModelId) {
		ArrayList<String> anModelList = this.getAnalysisModelList();

		if (gAnModelId.equalsIgnoreCase(anModelList.get(0))) { // Beam [Tab-Roque = 1]
			gAnModel = new Beam();
    		
			tableCellsEditable.add(5); // Fx
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(1);
			validDOFs.add(5);
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(1))) { // Plane Frame [Tab-Roque = 3]
			gAnModel = new PlaneFrame();
    		
			tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(5); 
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(2))) { // Plane Truss [Tab-Roque = 4]
			gAnModel = new PlaneTruss();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
			validDOFs.add(0);
			validDOFs.add(1);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(3))) { // Grid [Tab-Roque = 2]
			gAnModel = new Grid();
			
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(1);
			validDOFs.add(3);
			validDOFs.add(5);
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(4))) { // Space Frame [Tab-Roque = 5]
			gAnModel = new SpaceFrame();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(2);
			validDOFs.add(3);
			validDOFs.add(4);
			validDOFs.add(5);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(5))) { // Space Truss [Tab-Roque = 6]
			gAnModel = new SpaceTruss();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(2);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(6))) { // Plane Stress
			gAnModel = new PlaneStress();
			
    		tableCellsEditable.add(4);  // Fx
    		tableCellsEditable.add(5);  // Fy
			validDOFs.add(0);
			validDOFs.add(1);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(7))) { // Plane Strain
			gAnModel = new PlaneStrain();
			
    		tableCellsEditable.add(4);  // Fx
    		tableCellsEditable.add(5);  // Fy
			validDOFs.add(0);
			validDOFs.add(1);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
		
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(8))) { // Axisymmetric
			gAnModel = new Axisymmetric();		
			
    		tableCellsEditable.add(4);  // Fx
    		tableCellsEditable.add(5);  // Fy
			validDOFs.add(0);
			validDOFs.add(1);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(9))) { // Euler Space Frame
			gAnModel = new EulerSpaceFrame();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(2);
			validDOFs.add(3);
			validDOFs.add(4);
			validDOFs.add(5);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearPlasticIsotropic");
			idMaterialList.add("BilinearPlasticIsotropic");
			idMaterialList.add("CarreiraIngraffea");
			idMaterialList.add("ConcreteCarreira");
			idMaterialList.add("ConcreteEC2");
			idMaterialList.add("ConcreteIzzudin2002");
			idMaterialList.add("ConcreteNB1");
			idMaterialList.add("ConcreteSun1993");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(10))) { // Timoshenko Space Frame
			gAnModel = new TimoSpaceFrame();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(2);
			validDOFs.add(3);
			validDOFs.add(4);
			validDOFs.add(5);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearPlasticIsotropic");
			idMaterialList.add("BilinearPlasticIsotropic");
			idMaterialList.add("CarreiraIngraffea");
			idMaterialList.add("ConcreteCarreira");
			idMaterialList.add("ConcreteEC2");
			idMaterialList.add("ConcreteIzzudin2002");
			idMaterialList.add("ConcreteNB1");
			idMaterialList.add("ConcreteSun1993");
			

		} else if ((gAnModelId.equalsIgnoreCase(anModelList.get(11))) // Reissner Mindlin Thick Plate
			    || (gAnModelId.equalsIgnoreCase(anModelList.get(12))) // Reissner Mindlin Thin Plate with Reduced Integration
			    || (gAnModelId.equalsIgnoreCase(anModelList.get(13))) // Reissner Mindlin Thin Plate with Seletive Integration
			    || (gAnModelId.equalsIgnoreCase(anModelList.get(14))) // Reissner Mindlin Thin Plate with Substitutive Shear Strain
			      ) {
			gAnModel = new ReissnerMindlinPlate();
			
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
			validDOFs.add(2); // Fz
			validDOFs.add(3); // Mx
			validDOFs.add(4); // My
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if ((gAnModelId.equalsIgnoreCase(anModelList.get(15))) // Reissner Mindlin Heterosis Thin Plate
				|| (gAnModelId.equalsIgnoreCase(anModelList.get(16))) // Reissner Mindlin Heterosis Thin Plate with Reduced Integration 
				  ) {
			gAnModel = new Heterosis();
		
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
			validDOFs.add(2); // Fz
			validDOFs.add(3); // Mx
			validDOFs.add(4); // My
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if ((gAnModelId.equalsIgnoreCase(anModelList.get(17))) // Kirchhoff MZC Thin Plate with Numeric Integration
				|| (gAnModelId.equalsIgnoreCase(anModelList.get(18))) // Kirchhoff MZC Thin Plate with Analytic Integration
				  ) {
			gAnModel = new MZCKirchhoffPlate();
		
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
			validDOFs.add(2); // Fz
			validDOFs.add(3); // Mx
			validDOFs.add(4); // My
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if ((gAnModelId.equalsIgnoreCase(anModelList.get(19))) // Kirchhoff BFS Thin Plate with Numeric Integration
				|| (gAnModelId.equalsIgnoreCase(anModelList.get(20))) // Kirchhoff BFS Thin Plate with Analytic Integration
				  ) {
			gAnModel = new BFSKirchhoffPlate();
		
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
			validDOFs.add(2); // Fz
			validDOFs.add(3); // Mx
			validDOFs.add(4); // My	
			validDOFs.add(7);
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = true;  // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if ((gAnModelId.equalsIgnoreCase(anModelList.get(21))) // Kirchhoff CKZ Thin Plate with Numeric Integration
				|| (gAnModelId.equalsIgnoreCase(anModelList.get(22))) // Kirchhoff CKZ Thin Plate with Analytic Integration
				  ) {
			gAnModel = new CKZKirchhoffPlate();
		
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
			validDOFs.add(2); // Fz
			validDOFs.add(3); // Mx
			validDOFs.add(4); // My	
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if ((gAnModelId.equalsIgnoreCase(anModelList.get(23))) // Kirchhoff Cowper Thin Plate with Numeric Integration
				|| (gAnModelId.equalsIgnoreCase(anModelList.get(24))) // Kirchhoff Cowper Thin Plate with Analytic Integration  
				  ) {
			gAnModel = new CowperKirchhoffPlate();
		
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
			validDOFs.add(2); // Fz
			validDOFs.add(3); // Mx
			validDOFs.add(4); // My	
			validDOFs.add(6);
			validDOFs.add(7);
			validDOFs.add(8);
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = true;  // Rx
			nodeAttrField[4] = true;  // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = true;  // Wxx
			nodeAttrField[7] = true;  // Wxy
			nodeAttrField[8] = true;  // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(25))) { // 1D Straight Line
			gAnModel = new Line_1D();
			
    		tableCellsEditable.add(4); // Fx
			validDOFs.add(0);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("VonMises");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(26))) { // 2D Straight Line
			gAnModel = new Line_2D();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
			validDOFs.add(0);
			validDOFs.add(1);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("VonMises");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(27))) { // 3D Straight Line
			gAnModel = new Line_3D();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(2);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("VonMises");

			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(28))) { // Solid
			gAnModel = new Solid();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(2);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = true;  // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("LinearElasticOrthotropic");
			idMaterialList.add("VonMises");
			idMaterialList.add("Ozbolt");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(29))) { // Micropolar Continua Plane Stress
			gAnModel = new PolarPlaneStress();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(5);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("PolarLinearElasticIsotropic");
			idMaterialList.add("PolarVonMises");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(30))) { // Micropolar Continua Plane Strain
			gAnModel = new PolarPlaneStrain();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(5);
			nodeAttrField[0] = true;  // Dx
			nodeAttrField[1] = true;  // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = true;  // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
			idMaterialList.add("LinearElasticIsotropic");
			idMaterialList.add("PolarLinearElasticIsotropic");
			idMaterialList.add("PolarVonMises");
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(31))) {
			gAnModel = null;

    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
    		tableCellsEditable.add(9); // Mz
			validDOFs.add(0);
			validDOFs.add(1);
			validDOFs.add(2);
			validDOFs.add(3);
			validDOFs.add(4);
			validDOFs.add(5);
			nodeAttrField[0] = false; // Dx
			nodeAttrField[1] = false; // Dy
			nodeAttrField[2] = false; // Dz
			nodeAttrField[3] = false; // Rx
			nodeAttrField[4] = false; // Ry
			nodeAttrField[5] = false; // Rz
			nodeAttrField[6] = false; // Wxx
			nodeAttrField[7] = false; // Wxy
			nodeAttrField[8] = false; // Wyy
			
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
	 * @return the tableCellsEditable
	 */
	public ArrayList<Integer> getTableCellsEditable() {
		return tableCellsEditable;
	}

	/**
	 * @return the validLoad
	 */
	public ArrayList<Integer> getValidDOFs() {
		return validDOFs;
	}

	/**
	 * @return the gAnModel
	 */
	public AnalysisModel getAnalysisModel() {
		return gAnModel;
	}

	/**
	 * @return the nodeAttrField
	 */
	public boolean[] getNodeAttrField() {
		return nodeAttrField;
	}

	/**
	 * @return the idMaterialList
	 */
	public ArrayList<String> getIdMaterialList() {
		return idMaterialList;
	}  
	
}
