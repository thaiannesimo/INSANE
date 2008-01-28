/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;


/**
 * This class is to verify if the model's data are valid.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/01/2008
 * @version 27/01/2008
 */
public class ModelDataCheck {
	
    private InternalInterfaceMesh intFrame;
    private MeshPrepModel meshModel;
	private ResourceBundle bundle;
	private int errorTotal;
	private String errorReport;
    
//  ****************************************************************************
	
    /**
     * Default constructor.
     * @param parent The InternalInterfaceMesh
     */
    public ModelDataCheck(InternalInterfaceMesh parent)  {
        this.intFrame = parent;
        this.makeReport();
    }
	
//  ****************************************************************************

    /**
     * Returns a report with the error messages.
     * @return errorReport
     */
    public void makeReport() {
    	this.meshModel = this.intFrame.getController().getMeshModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.errorReport = "";	
		this.errorTotal = 0;
		
		
		if (this.meshModel.getMaterialsList().isEmpty()) {
			errorReport+= "> The material list is empty !\n";
			errorTotal++;
		}
		
		if (this.meshModel.getSectionsList().isEmpty()) {
			errorReport+= "> The cross section list is empty !\n";
			errorTotal++;
		}
		
		if (this.meshModel.getLoadingList().isEmpty()) {
			errorReport+= "> The loading list is empty !\n";
			errorTotal++;
		}
		
		ArrayList<MeshLoadCombination> loadCombinations = this.meshModel.getLoadCombinationsList();
		if (loadCombinations.isEmpty()) {
			errorReport+= "> The combination list is empty !\n";
			errorTotal++;
		} else {
			int nullLoadCases = 0;
			for (int i = 0; i < loadCombinations.size(); i++) {
				MeshLoadCombination comb = loadCombinations.get(i);
				if (comb.getNumberOfLoadCases() == 0) {
					nullLoadCases++;
				}
			}
			if (nullLoadCases != 0) {
				errorReport+= "> Verify the combinations without load cases !\n";
				errorTotal++;
			}
		}
		
		
		// Checking element's section.
		int sectionCont = 0;
		HalfEdgeDataStructure dataStructure = this.meshModel.getDataStructure();
		ListIterator<Face> itrFace = dataStructure.getFacesList().listIterator();
		while (itrFace.hasNext()) {
			Face face = itrFace.next();
			String sectionId = (String) face.getValue("CROSSSECTION");
			if (sectionId.equals(bundle.getString("dlgCrossSec_msg26"))) { // Nenhuma
				sectionCont++;
			}
		}
		if (sectionCont != 0) {
			errorReport+= "> Elements without cross section = [ " + sectionCont + " ].\n";
			errorTotal++;
		}
		
		
		// Checking node's restraints.
		int restraintsCont = 0;
		dataStructure = this.meshModel.getDataStructure();
		ListIterator<Vertex> itr = dataStructure.getVerticesList().listIterator();
		while (itr.hasNext()) {
			Vertex vert = itr.next();
			BooleanPointValues bpv = (BooleanPointValues) vert.getValue("RESTRAINTS");
			if (bpv == null) {
				restraintsCont++;
			}
		}
		if (restraintsCont == dataStructure.getNumberOfVertex()) {
			errorReport+= "> All nodes are without restraints.\n";
			errorTotal++;
		}
    }

//  ****************************************************************************
    
	/**
	 * @return the errorTotal
	 */
	public int getTotalError() {
		return errorTotal;
	}

	/**
	 * @return the errorReport
	 */
	public String getErrorReport() {
		return errorReport;
	}

//  ****************************************************************************
}

