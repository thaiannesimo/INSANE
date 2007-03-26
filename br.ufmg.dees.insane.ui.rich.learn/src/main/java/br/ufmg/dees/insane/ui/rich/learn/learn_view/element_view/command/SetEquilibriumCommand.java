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

import java.awt.Component;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JFrame;

import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.element.Element;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.Controller;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.TabbedDialog;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class SetEquilibriumCommand implements Command {
	
	private LearnInterface parent;
	private FemModel fmodel;
	AnalysisModel anl;
	
	
	
	public SetEquilibriumCommand(JFrame parent) {
		this.parent = (LearnInterface)parent;
		fmodel = this.parent.getView().getController().getModel();
		anl = fmodel.getGlobalAnalysisModel();
		
	}
	
	
	/** Execute method. */
	public void execute() {
		
		
		ArrayList elms = parent.getView().getController().getSelection();
		
		if (elms.size() == 0) {
			parent.addOutputText("There is no elements in model.");
			return;
		}
		
//		Number Format
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        
        
		 //dialogo forças nodais
		((Controller)parent.getView().getController()).getDriver().numberElementEquations();
		((Controller)parent.getView().getController()).getDriver().reduceEquationsVector();
		int lines = ((Element)fmodel.getElementsList().get(0)).globalEquivalentForceVector().getSize();
		
		ArrayList sel = this.parent.getView().getController().getSelection();
				
		// dialogo da matriz K
		NewMatrixViewTableDialog dlgK ;
		NewMatrixViewTableDialog dlgF ;
		NewMatrixViewTableDialog dlgD ;
		NewMatrixViewTableDialog dlgP ;
		
		TabbedDialog dialog = new TabbedDialog();
		ListIterator selLIK = sel.listIterator();
		while(selLIK.hasNext()){
			Element elm = (Element)selLIK.next();
			IMatrix km = elm.globalStiffnessMatrix();
			CmdButton[][] kMatrix = new CmdButton[km.getNumRow()][km.getNumCol()];
			for(int i =0; i< km.getNumRow(); i++)
				for(int j=0; j<km.getNumCol(); j++){
					kMatrix[i][j]= new CmdButton(String.valueOf(fmt.format(km.getElement(i,j))));
			 		kMatrix[i][j].setToolTipText("Equation ["+elm.getReducedEquation(i)+"]["+elm.getReducedEquation(j)+"] of the element "+elm.getLabel()+"  Stiffness Matrix");
				}
			String[] colNames = new String[km.getNumCol()];
			for(int k=0; k<km.getNumCol(); k++)
				colNames[k] = ""+elm.getReducedEquation(k);	
			
			
		// dialogo do vetor F
			IVector gf = elm.globalEquivalentForceVector();
			CmdButton[][] fVector = new CmdButton[gf.getSize()][1];
			for(int i =0; i< gf.getSize(); i++)
				for(int j =0; j<1; j++){
				fVector[i][j]= new CmdButton(String.valueOf(fmt.format(gf.getElement(i))));
				fVector[i][j].setToolTipText("Equation ["+elm.getReducedEquation(i)+"][1] of the element "+elm.getLabel()+"  forces Vector");
				}		
			String[] colNamesF = new String[1];
			for(int k=0; k<1; k++)
				colNamesF[k] = "Forces";	
			
	   //dialogo dos deslocamentos
			CmdButton[][] dVector = new CmdButton[lines][1];
			IMatrix D = new IMatrix(lines, 1);
			ArrayList nodes = elm.getIncidence();
			ListIterator nodeLI = nodes.listIterator();
			int cont =0;
			while(nodeLI.hasNext()){
			Node no = (Node)nodeLI.next();
			no.setDisplacementsName();
				for (int k=0; k<6; k++) {
					if (anl.getValidEquation(k)) {
						dVector[cont][0]= new CmdButton(String.valueOf(fmt.format(no.getDisplacement(k))));
						dVector[cont][0].setToolTipText("Equation ["+elm.getReducedEquation(cont)+"][1] of the element "+elm.getLabel()+"  Displacements Vector");
						
						D.setElement(cont, 0, no.getDisplacement(k));
						cont++;
					};
				}
			}
		
			String[] colNamesD = new String[1];
			for(int c=0; c<1; c++)
				colNamesD[c] = "Displacements";
//			U
			km.mul(D);
			
			IMatrix F = new IMatrix(lines, 1);
			for(int i =0; i< F.getNumRow(); i++){
				for(int j=0; j<F.getNumCol(); j++){
					F.setElement(i,j, gf.getElement(i));}}
			
			
			km.sub(F);
			
			CmdButton[][] p = new CmdButton[km.getNumRow()][km.getNumCol()];
			for(int i =0; i< km.getNumRow(); i++)
				for(int j=0; j<km.getNumCol(); j++){
					p[i][j]=  new CmdButton(String.valueOf(fmt.format(km.getElement(i,j))));
					p[i][j].setToolTipText("Equation ["+elm.getReducedEquation(i)+"][1] of the element "+elm.getLabel()+"  End Forces Vector");
				}
			
			String[] colNamesP = new String[1];
			for(int c=0; c<1; c++)
				colNamesP[c] = "End Forces";
			
			dlgK = new NewMatrixViewTableDialog("Element Global Stiffness Matrix", km.getNumRow(), kMatrix[0].length, kMatrix);
			dlgF = new NewMatrixViewTableDialog("Element Global Forces Vector", fVector.length,1,fVector);
			dlgD = new NewMatrixViewTableDialog("Nodal Displacements",lines,1,dVector);
			dlgP = new NewMatrixViewTableDialog("End Forces Vector",lines,1,p);
			
			EquilibriumPanel f = new EquilibriumPanel(2,7,1,dlgK,"k * ",dlgD,"d - ",dlgF, "fe", dlgP,"p = ");
			dialog.addTab(elm.getLabel(), (Component)f);

		}
		
		JFrame frame = new JFrame();
		dialog.showDialog(frame, " p = k * d - fe ");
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
