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

import java.awt.Component;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JFrame;

import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.Controller;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.TabbedDialog;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.element_view.command.EquilibriumPanel;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class SetModelEquilibriumCommand implements Command {
	
	private LearnInterface parent;
	private FemModel fmodel;
	AnalysisModel anl;
	
	
	
	public SetModelEquilibriumCommand(JFrame parent) {
		this.parent = (LearnInterface)parent;
		fmodel = this.parent.getView().getController().getModel();
		anl = fmodel.getGlobalAnalysisModel();
		
	}
	
	
	/** Execute method. */
	public void execute() {
		
				
//		Number Format
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        
        NewMatrixViewTableDialog dlgP;
        NewMatrixViewTableDialog dlgK;
        NewMatrixViewTableDialog dlgF;
        NewMatrixViewTableDialog dlgD;
        
		// dialogo forças nodais
        TabbedDialog dialog = new TabbedDialog();
        
        
        ((Controller)parent.getView().getController()).getDriver().reduceEquationsVector();
		IVector fm = ((Controller)parent.getView().getController()).getDriver().reducedEquivalentForceVector();
		CmdButton nGButtons[][]= new CmdButton[fm.getSize()][1];
		
		 
        
		
		int [] eqs = ((Controller)parent.getView().getController()).getDriver().getNodeEquations();
		int [] posEqs = new int[fm.getSize()];
		int cont=0;
		for (int k=0; k< eqs.length; k++){
			if(eqs[k]>0){
				 posEqs[cont] = eqs[k];
				 cont ++;
			}
		}
		String[] lineNames = new String[fm.getSize()];
		for(int i=0; i< posEqs.length; i++){
			   lineNames[i] = ""+posEqs[i];
		}
		String[] colNames = new String[1];
		for(int k=0; k<1; k++)
			colNames[k] = "Nodal Forces";	
		
		ArrayList modelNodes = fmodel.getNodesList();
		ListIterator mNodeLI = modelNodes.listIterator();
		int cont2 =0;
		while(mNodeLI.hasNext()){
		Node modelNo = (Node)mNodeLI.next();
			for (int k=0; k<6; k++) {
				if (modelNo.getEquation(k) > 0) {
					nGButtons[cont2][0]= new CmdButton(String.valueOf(fmt.format(modelNo.getForce(k)))); 
					nGButtons[cont2][0].setToolTipText(" Equation ["+posEqs[cont2]+"][1] of the model Nodal Forces Vector");
					   
					cont2++;
				};
			}
		}
		
		
		
		// dialogo da matriz K
		IMatrix km = ((Controller)parent.getView().getController()).getDriver().reducedStiffnessMatrix();
		CmdButton kmGButtons[][]= new CmdButton[km.getNumRow()][km.getNumCol()];
			
		
		for(int i=0; i<km.getNumRow(); i++)
		    for(int j=0; j<km.getNumCol(); j++){
		        kmGButtons[i][j] = new CmdButton(String.valueOf(fmt.format(km.getElement(i,j)))); 
		        kmGButtons[i][j].setToolTipText("Equation ["+posEqs[i]+"]["+posEqs[j]+"] of the model Stiffness Matrix");
				   
		        }
					
		
		
		
		// dialogo do vetor F
		
		CmdButton fmGButtons[][]= new CmdButton[fm.getSize()][1];
		String[] colNamesF = new String[1];
		for(int k=0; k<1; k++)
			colNamesF[k] = "Forces";	
		
		for(int i=0; i<fm.getSize(); i++)
		    for(int j=0; j<1; j++){
		        fmGButtons[i][j] = new CmdButton(String.valueOf(fmt.format(fm.getElement(i)))); 
		        fmGButtons[i][j].setToolTipText(" Equation ["+posEqs[i]+"][1] of the model Forces Vector");
				
		    }
					
		
		
		//dialogo dos deslocamentos
        CmdButton dGButtons[][]= new CmdButton[fm.getSize()][1];
        
		ListIterator mNodeLI1 = modelNodes.listIterator();
		String[] colNamesD = new String[1];
		for(int k=0; k<1; k++)
			colNamesD[k] = "Displacements";	
		
		int cont21 =0;
		while(mNodeLI1.hasNext()){
		Node modelNo = (Node)mNodeLI1.next();
		modelNo.setDisplacementsName();
			for (int k=0; k<6; k++) {
				if (modelNo.getEquation(k) > 0) {
					dGButtons[cont21][0]= new CmdButton(modelNo.getDisplacementsName(k)); 
					cont21++;
				};
			}
		}
		
		
		dlgP = new NewMatrixViewTableDialog("Model Nodal Forces", fm.getSize(),1,nGButtons);
        dlgK = new NewMatrixViewTableDialog("Model Stiffness Matrix", km.getNumRow(), km.getNumCol(),kmGButtons);	
        dlgF = new NewMatrixViewTableDialog("Model Global Forces Vector", fm.getSize(),1,fmGButtons);
        dlgD = new NewMatrixViewTableDialog("Model Nodal Forces", fm.getSize(),1,dGButtons);
        
        EquilibriumPanel f = new EquilibriumPanel(2,7,1,dlgK,"K * ",dlgD,"d - ",dlgF, "Fe", dlgP,"P = ");
		dialog.addTab("Model", (Component)f);
		JFrame frame = new JFrame();
		dialog.showDialog(frame, " P = K * d - Fe ");
	
	}
	
//*****************************************************************************
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
//*****************************************************************************
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	

}
