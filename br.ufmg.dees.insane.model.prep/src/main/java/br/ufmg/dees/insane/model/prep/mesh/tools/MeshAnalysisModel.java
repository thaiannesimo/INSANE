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
package br.ufmg.dees.insane.model.prep.mesh.tools;

import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;


/**
 * This class makes the Global Analysis Model from a analyisModelId.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/02/2008
 * @version 18/02/2008
 */
public class MeshAnalysisModel {
	
	private ArrayList<Integer> tableCellsEditable;
	private ArrayList<Integer> validLoad;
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
		validLoad          = new ArrayList<Integer>();
	}
	
// *****************************************************************************	
	
	/**
	 * Returns an ArrayList with the strings that identifies the AnalysisModel.
	 * @return gAnModelTypes
	 */
	public ArrayList<String> getAnalysisModelList() {
		ArrayList<String> anModelList  = new ArrayList<String>();
		
		anModelList.add(bundle.getString("dlgAnalysis_msg1"));  // [00] Beam
		anModelList.add(bundle.getString("dlgAnalysis_msg2"));  // [01] Plane Frame
		anModelList.add(bundle.getString("dlgAnalysis_msg3"));  // [02] Plane Truss
		anModelList.add(bundle.getString("dlgAnalysis_msg4"));  // [03] Grid
		anModelList.add(bundle.getString("dlgAnalysis_msg5"));  // [04] Space Frame
		anModelList.add(bundle.getString("dlgAnalysis_msg6"));  // [05] Space Truss
		anModelList.add(bundle.getString("dlgAnalysis_msg7"));  // [06] Plane Stress
		anModelList.add(bundle.getString("dlgAnalysis_msg8"));  // [07] Plane Strain
		anModelList.add(bundle.getString("dlgAnalysis_msg9"));  // [08] Axisymmetric
		
		anModelList.add(bundle.getString("dlgAnalysis_msg10")); // [09] Euler Space Frame
		anModelList.add(bundle.getString("dlgAnalysis_msg11")); // [10] Timoshenko Space Frame
		
		anModelList.add(bundle.getString("dlgAnalysis_msg12")); // [11] Reissner Mindlin Thick Plate
		anModelList.add(bundle.getString("dlgAnalysis_msg13")); // [12] Reissner Mindlin Thin Plate with Reduced Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg14")); // [13] Reissner Mindlin Thin Plate with Seletive Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg15")); // [14] Reissner Mindlin Thin Plate with Substitutive Shear Strain
		anModelList.add(bundle.getString("dlgAnalysis_msg16")); // [15] Reissner Mindlin Heterosis Thin Plate with Reduced Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg17")); // [16] Reissner Mindlin Heterosis Thin Plate with Substitutive Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg18")); // [17] Kirchhoff MZC Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg19")); // [18] Kirchhoff MZC Thin Plate with Analytic Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg20")); // [19] Kirchhoff BFS Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg21")); // [20] Kirchhoff BFS Thin Plate with Analytic Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg22")); // [21] Kirchhoff CKZ Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg23")); // [22] Kirchhoff CKZ Thin Plate with Analytic Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg24")); // [23] Kirchhoff Cowper Thin Plate with Numeric Integration
		anModelList.add(bundle.getString("dlgAnalysis_msg25")); // [24] Kirchhoff Cowper Thin Plate with Analytic Integration
		
		
		anModelList.add(bundle.getString("dlgAnalysis_msg1001")); // [] Framed + Plane
		
		
		return anModelList;
	}

// ****************************************************************************
	
	/**
	 * Returns the Global Analysis Model from an Id.
	 * @param gAnModelId The String to identify the Analysis Model.
	 */
	public void makeAnalysis(String gAnModelId) {
		ArrayList<String> anModelList = this.getAnalysisModelList();

		if (gAnModelId.equalsIgnoreCase(anModelList.get(0))) {
			gAnModel = new Beam();
    		
			tableCellsEditable.add(5); // Fx
    		tableCellsEditable.add(9); // Mz
			validLoad.add(1);
			validLoad.add(5);
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(1))) {
			gAnModel = new PlaneFrame();
    		
			tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(9); // Mz
			validLoad.add(0);
			validLoad.add(1);
			validLoad.add(5); 
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(2))) {
			gAnModel = new PlaneTruss();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
			validLoad.add(0);
			validLoad.add(1);
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(3))) {
			gAnModel = new Grid();
			
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(9); // Mz
			validLoad.add(1);
			validLoad.add(3);
			validLoad.add(5);
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(4))) {
			gAnModel = new SpaceFrame();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
    		tableCellsEditable.add(7); // Mx
    		tableCellsEditable.add(8); // My
    		tableCellsEditable.add(9); // Mz
			validLoad.add(0);
			validLoad.add(1);
			validLoad.add(2);
			validLoad.add(3);
			validLoad.add(4);
			validLoad.add(5);
    		
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(5))) {
			gAnModel = new SpaceTruss();
			
    		tableCellsEditable.add(4); // Fx
    		tableCellsEditable.add(5); // Fy
    		tableCellsEditable.add(6); // Fz
			validLoad.add(0);
			validLoad.add(1);
			validLoad.add(2);
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(6))) {
			gAnModel = new PlaneStress();
			
    		tableCellsEditable.add(4);  // Fx
    		tableCellsEditable.add(5);  // Fy
			validLoad.add(0);
			validLoad.add(1);
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(7))) {
			gAnModel = new PlaneStrain();
			
    		tableCellsEditable.add(4);  // Fx
    		tableCellsEditable.add(5);  // Fy
			validLoad.add(0);
			validLoad.add(1);
		
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(8))) {
			gAnModel = new Axisymmetric();		
			
    		tableCellsEditable.add(4);  // Fx
    		tableCellsEditable.add(5);  // Fy
			validLoad.add(0);
			validLoad.add(1);
			
		} else if (gAnModelId.equalsIgnoreCase(anModelList.get(9))) {
			gAnModel = null;
		}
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
	public ArrayList<Integer> getValidLoad() {
		return validLoad;
	}

	/**
	 * @return the gAnModel
	 */
	public AnalysisModel getAnalysisModel() {
		return gAnModel;
	}    
	
//  ****************************************************************************
}
