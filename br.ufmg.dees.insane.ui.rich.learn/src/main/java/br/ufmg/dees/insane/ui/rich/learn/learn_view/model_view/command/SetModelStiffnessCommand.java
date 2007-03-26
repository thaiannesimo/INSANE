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
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JFrame;

import br.ufmg.dees.insane.model.disc.element.Element;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.Controller;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.MatrixViewTableDialog;
import br.ufmg.dees.insane.util.IMatrix;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class SetModelStiffnessCommand implements Command {
	
	private LearnInterface parent;
	private FemModel fmodel;
	private CmdButton[][] k;
	private CmdButton[][] kmGButtons;

	
	public SetModelStiffnessCommand(JFrame parent) {
		this.parent = (LearnInterface)parent;
		
	}
	
	
	/** Execute method. */
	public void execute() {
		
		//Driver
		fmodel = parent.getView().getController().getModel();	
		((Controller)parent.getView().getController()).getDriver().reduceEquationsVector();
		
		//Number Format
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        
		//Create the Stiffness Matrix for each element
		((Controller)parent.getView().getController()).getDriver().numberElementEquations();
		((Controller)parent.getView().getController()).getDriver().reduceEquationsVector();
		MatrixViewTableDialog dlg = new MatrixViewTableDialog("Element Global Stiffness Matrix", ((Element)fmodel.getElementsList().get(0)).globalStiffnessMatrix().getNumRow());
		ArrayList sel = this.parent.getView().getController().getSelection();
		if(sel.size()==0) parent.getView().getController().selectAll();
		ListIterator selLI = sel.listIterator();
		int c = 1;
		int size = sel.size();
		while(selLI.hasNext()){
			Element elm = (Element)selLI.next();
			IMatrix elmkm = elm.globalStiffnessMatrix();
			k = new CmdButton[elmkm.getNumRow()][elmkm.getNumCol()];
			Color cl = new Color(255*c/size, 255-(255*c/size), 140*c/size);
			for(int i =0; i< elmkm.getNumRow(); i++)
				for(int j=0; j<elmkm.getNumCol(); j++){
					k[i][j]= new CmdButton(String.valueOf(fmt.format(elmkm.getElement(i,j))));
					k[i][j].setBackground(cl);
			        k[i][j].setToolTipText("Equation ["+elm.getReducedEquation(i)+"]["+elm.getReducedEquation(j)+"] of the element "+elm.getLabel()+"  Stiffness Matrix");
				}
			String[] colNames = new String[elmkm.getNumCol()];
			for(int l=0; l<elmkm.getNumCol(); l++)
				colNames[l] = ""+elm.getReducedEquation(l);
			
			dlg.addOutputTable(elm.getLabel(),colNames, colNames,k);
			c++;
		}
		
		
		//Create the Stiffness Matrix for model
		IMatrix kmG = ((Controller)parent.getView().getController()).getDriver().fullStiffnessMatrix();
		kmGButtons= new CmdButton[kmG.getNumRow()][kmG.getNumCol()];
		MatrixViewTableDialog dlg1 = new MatrixViewTableDialog("Model Global Stiffness Matrix", kmG.getNumRow());		
		
		String[] colNames = new String[kmG.getNumCol()];
		int [] eqs = ((Controller)parent.getView().getController()).getDriver().getNodeEquations();
		for(int k=0; k< eqs.length; k++){
			colNames[k] = ""+eqs[k];}
		
		for(int i=0; i<kmG.getNumRow(); i++)
		    for(int j=0; j<kmG.getNumCol(); j++){
		        kmGButtons[i][j] = new CmdButton(String.valueOf(fmt.format(kmG.getElement(i,j)))); 
		        kmGButtons[i][j].setBackground(Color.YELLOW);
		        kmGButtons[i][j].setCommand(new StiffnessDecompositionCommand(i, j, dlg, dlg1));
		        kmGButtons[i][j].addActionListener(parent);
		        kmGButtons[i][j].setToolTipText("Decompose the element on the Equation ["+eqs[i]+"]["+eqs[j]+"] of the model Stiffness Matrix");
		    }
					
		
		dlg1.addOutputTable("Model",colNames,colNames,kmGButtons);
		
		//Dialog
		int par = kmG.getNumRow();
		String model= "Model Complete Stiffness";
		String elm=  "Element Complete Stiffness";	
		ModelFrame f = new ModelFrame(par, dlg1, model, dlg, elm);
		f.setVisible(true);
		
		
	}
	
	
//*****************************************************************************
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
//*****************************************************************************
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
//*****************************************************************************
	

}
