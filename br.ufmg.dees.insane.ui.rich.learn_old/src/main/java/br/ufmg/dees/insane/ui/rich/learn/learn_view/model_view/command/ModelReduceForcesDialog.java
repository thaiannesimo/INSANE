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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.model_view.command;

import java.awt.Color;

import br.ufmg.dees.insane.ui.rich.learn.learn_controller.Controller;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.OutputTableDialog;
import br.ufmg.dees.insane.util.IVector;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class ModelReduceForcesDialog {
	
	private static final long serialVersionUID = 1L;
	private OutputTableDialog dlg;
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * @see gui.Interface
	 */
	public ModelReduceForcesDialog(LearnInterface parent) {
		
		//StructuralMech sm = new StructuralMech();
    	//sm.setFemModel(fmodel);
		((Controller)parent.getView().getController()).getDriver().reduceEquationsVector();
		IVector fm = ((Controller)parent.getView().getController()).getDriver().reducedEquivalentForceVector();
			
		double[][] fVector = new double[fm.getSize()][1];
		for(int i =0; i< fm.getSize(); i++)
			for(int j=0; j<1; j++)
				fVector[i][j]= fm.getElement(i);
			
		dlg = new OutputTableDialog("Model Reduce Forces Matrix", fm.getSize());
		
		String[] colNames = new String[1];
		for(int k=0; k<1; k++)
			colNames[k] = "Forces";	
		
		dlg.addOutputTable(Color.white, "Model",colNames,fVector);
		
    }
		
    public int showDialog(){
    	return this.dlg.showDialog();
    }

}
