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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog;

import java.awt.Color;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class ModelReducedStiffnessDialog {

	private InternalInterfaceLearn parent;
	TabbedDialog dlg = new TabbedDialog();
	
	public ModelReducedStiffnessDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		execute();
	}
	
	/** Execute method. */
	public void execute() {
		
		//Stiffness Matrix
		IMatrix kredMatrix = null;
		try {
			kredMatrix = parent.getAssembler().getCuu(); 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		DecimalField[][] kredMatrixField = new DecimalField[kredMatrix.getNumRow()][kredMatrix.getNumCol()];
		for(int i =0; i< kredMatrix.getNumRow(); i++){
			for(int j=0; j< kredMatrix.getNumCol(); j++){
				kredMatrixField[i][j] = new DecimalField(kredMatrix.getElement(i,j), 7, formatNumber());
				//kredMatrixField[i][j].setToolTipText("Equation ["+label[i]+"]["+label[j]+"] of the element "+elm.getLabel()+"  Stiffness Matrix");
				kredMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kredMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kredMatrixField[i][j].setEditable(false);
			}
		}
		
		NewMatrixViewTableDialog kredMatrixDlg = new NewMatrixViewTableDialog("Kred", kredMatrixField);
		HypothesisPanel f = new HypothesisPanel(kredMatrixDlg, "Kred", "=");
		dlg.addTab("Model", f);
	}
	
	
	public void showDialog(){
		dlg.showDialog(parent, "Model Reduced Stiffness Matrix");
    }
	
	//Number Format
	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}

}
