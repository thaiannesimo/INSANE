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
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;


/**
 * This class contains static methods used to Mesh Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/02/2008
 * @version 18/02/2008
 */
public class MeshModelTools {

// ****************************************************************************
	
	/**
	 * Returns the Global Analysis Model from an Id.
	 * @param gAnModelId The String to identify the Analysis Model.
	 * @param bundle The ResourceBundle.
	 * @return gAnModel
	 */
	public static AnalysisModel getAnalysisModel(ResourceBundle bundle, String gAnModelId) {
		AnalysisModel gAnModel = null;
		
		if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // Beam
			gAnModel = new Beam();
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // Plane Frame
			gAnModel = new PlaneFrame();
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // Plane Truss
			gAnModel = new PlaneTruss();
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // Grid
			gAnModel = new Grid();
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // Space Frame
			gAnModel = new SpaceFrame();
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // Space Truss
			gAnModel = new SpaceTruss();
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) { // Plane Stress
			gAnModel = new PlaneStress();
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) { // Plane Strain
			gAnModel = new PlaneStrain();
		
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) { // Axisymmetric
			gAnModel = new Axisymmetric();			
			
		} else if (gAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1001"))) { // Framed + Plane
			gAnModel = null;
		}
		
		return gAnModel;
	}    

// *****************************************************************************
	
	/**
	 * Returns the valid values of the forces.
	 * @param bundle The ResourceBundle.
	 * @param meshModel The MeshPrepModel
	 * @return validValues
	 */
	@SuppressWarnings("unused")
	public static ArrayList<Integer> getValidValues(ResourceBundle bundle, MeshPrepModel meshModel) {
		
    	String gAnalysisType = meshModel.getGlobalAnalysisModel();
		
    	ArrayList<Integer> validValues = new ArrayList<Integer>();

		if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // Beam
			// Only Fy, Mz
			validValues.add(1);
			validValues.add(5);

		} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // Plane Frame
			// Only Fx, Fy, Mz
			validValues.add(0);
			validValues.add(1);
			validValues.add(5); 	

		} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // Plane Truss
			// Only Fx, Fy
			validValues.add(0);
			validValues.add(1);

		} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // Grid
			// Only Fy, Mx, Mz
			validValues.add(1);
			validValues.add(3);
			validValues.add(5);

		} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // Space Frame
			// Only Fx, Fy, Fz, Mx, My, Mz
			validValues.add(0);
			validValues.add(1);
			validValues.add(2);
			validValues.add(3);
			validValues.add(4);
			validValues.add(5);

		} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // Space Truss
			// Only Fx, Fy, Fz
			validValues.add(0);
			validValues.add(1);
			validValues.add(2);

		}  else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) { // Plane Stress
			// Only Fx, Fy
			validValues.add(0);
			validValues.add(1);

		} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) { // Plane Strain
			// Only Fx, Fy
			validValues.add(0);
			validValues.add(1);
		
		} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) { // Axisymmetric
			// Only Fx, Fy
			validValues.add(0);
			validValues.add(1);
		}
		
		return validValues;
	}
	
//  ****************************************************************************
	
	
	/**
	 * Returns the valid values of the forces.
	 * @param bundle The ResourceBundle.
	 * @param meshModel The MeshPrepModel
	 * @return validValues
	 */
	@SuppressWarnings("unused")
	public static ArrayList<Integer> getTableCellsEditable(ResourceBundle bundle, MeshPrepModel meshModel) {
		
    	String gAnalysisType = meshModel.getGlobalAnalysisModel();
		
    	ArrayList<Integer> tableCellsEditable = new ArrayList<Integer>();
    	
    	if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // Beam
    		// Only Fy, Mz
    		tableCellsEditable.add(5);
    		tableCellsEditable.add(9);

    	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // Plane Frame
    		// Only Fx, Fy, Mz
    		tableCellsEditable.add(4);
    		tableCellsEditable.add(5);
    		tableCellsEditable.add(9); 	

    	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // Plane Truss
    		// Only Fx, Fy
    		tableCellsEditable.add(4);
    		tableCellsEditable.add(5);

    	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // Grid
    		// Only Fy, Mx, Mz
    		tableCellsEditable.add(5);
    		tableCellsEditable.add(7);
    		tableCellsEditable.add(9);

    	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // Space Frame
    		// Only Fx, Fy, Fz, Mx, My, Mz
    		tableCellsEditable.add(4);
    		tableCellsEditable.add(5);
    		tableCellsEditable.add(6);
    		tableCellsEditable.add(7);
    		tableCellsEditable.add(8);
    		tableCellsEditable.add(9);

    	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // Space Truss
    		// Only Fx, Fy, Fz
    		tableCellsEditable.add(4);
    		tableCellsEditable.add(5);
    		tableCellsEditable.add(6);

    	}  else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) { // Plane Stress
    		// Only Fx, Fy
    		tableCellsEditable.add(4);
    		tableCellsEditable.add(5);

    	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) { // Plane Strain
    		// Only Fx, Fy
    		tableCellsEditable.add(4);
    		tableCellsEditable.add(5);
    	
    	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) { // Axisymmetric
    		// Only Fx, Fy
    		tableCellsEditable.add(4);
    		tableCellsEditable.add(5);	
    		
    	}
    	return tableCellsEditable;
	}

//  ****************************************************************************
}
