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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.element_view.command;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.element.Element;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.MatrixViewTableDialog;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class NodalReduceForcesDialog {
	
	private static final long serialVersionUID = 1L;
	private LearnInterface parent;
	private FemModel fmodel;
	private MatrixViewTableDialog dlg;
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * @see gui.Interface
	 */
	public NodalReduceForcesDialog(LearnInterface parent) {
		this.parent = parent;
		fmodel = parent.getView().getController().getModel();
		AnalysisModel anl = fmodel.getGlobalAnalysisModel();
		
        //Number Format
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        
        ((LearnController)parent.getView().getController()).getDriver().numberElementEquations();
		((LearnController)parent.getView().getController()).getDriver().reduceEquationsVector();
		int lines = ((Element)fmodel.getElementsList().get(0)).globalEquivalentForceVector().getSize();
		dlg = new MatrixViewTableDialog("Nodal Forces Vector",lines);
		ArrayList sel = this.parent.getView().getController().getSelection();
		ListIterator selLI = sel.listIterator();
		while(selLI.hasNext()){
			Element elm = (Element)selLI.next();
			CmdButton[][] nVector = new CmdButton[lines][1];
			ArrayList nodes = elm.getIncidence();
			ListIterator nodeLI = nodes.listIterator();
			int cont = 0;
			while(nodeLI.hasNext()){
				Node no = (Node)nodeLI.next();
					for (int k=0; k<6; k++) {
						if (anl.getValidEquation(k)) {
							if(elm.getReducedEquation(cont) > 0){
					            nVector[cont][0]=new CmdButton(String.valueOf(fmt.format(no.getForce(k))));
					        }
					        else{
					            nVector[cont][0]= new CmdButton("X");
					        }
							cont++;
					};
			}
		}
			String[] lineNames = new String[lines];
			for(int l=0; l<lines; l++)
				lineNames[l] = ""+elm.getReducedEquation(l);	
			
			String[] colNames = new String[1];
			for(int c=0; c<1; c++)
				colNames[c] = "Nodal Forces";	
			dlg.addOutputTable(elm.getLabel(),lineNames, colNames,nVector);
			
		}	
			
			
			
			
			
	}
		
    public int showDialog(){
    	return this.dlg.showDialog();
    }


}
