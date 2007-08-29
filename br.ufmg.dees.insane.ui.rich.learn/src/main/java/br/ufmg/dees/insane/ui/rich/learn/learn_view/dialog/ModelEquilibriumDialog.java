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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.MismatchedSizeException;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class ModelEquilibriumDialog {
	
	private InternalInterfaceLearn parent;
	TabbedDialog dialog = new TabbedDialog();
	private IMatrix displacementMatrix;
	
	public ModelEquilibriumDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		try {
			this.displacementMatrix = new IMatrix(parent.getAssembler().getC().getNumCol(), 1);
		} catch (Exception e) {
			e.printStackTrace();
		}
		displacementMatrix.setZero();
		execute();
	}
	
	
	/** Execute method. */
	public void execute() {
		
		dialog.removeAllTabs();
		
		//Stiffness Matrix
		IMatrix kMatrix = null;
		try {
			kMatrix = parent.getAssembler().getC(); 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
//		ListIterator<ElementNode> nodsList = elm.getIncidence().listIterator();
//		int[] label = new int[kMatrix.getNumCol()];
//		int cont = 0;
//		while(nodsList.hasNext()){
//			Node node = nodsList.next();
//			IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
//			for(int i = 0; i < equations.getSize(); i++){
//				label[cont] = equations.getIntPointValue(i);
//				cont++;
//			}
//		}
		
		DecimalField[][] kMatrixField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for(int i =0; i< kMatrix.getNumRow(); i++){
			for(int j=0; j< kMatrix.getNumCol(); j++){
				kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i,j), 7, formatNumber());
				//kMatrixField[i][j].setToolTipText("Equation ["+label[i]+"]["+label[j]+"] of the element "+elm.getLabel()+"  Stiffness Matrix");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}
		
		//Forces Vector
		IMatrix fVector = null;
		try {
			fVector = parent.getAssembler().getEp().toMatrix();
			fVector.add(parent.getAssembler().getNp().toMatrix());
		} catch (MismatchedSizeException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		DecimalField[][] fVectorField = new DecimalField[fVector.getNumRow()][fVector.getNumCol()];
		for(int i =0; i< fVector.getNumRow(); i++){
			fVectorField[i][0] = new DecimalField(fVector.getElement(i,0), 7, formatNumber());
			//fVectorField[i][0].setToolTipText("Equation ["+label[i]+"][1] of the element "+elm.getLabel()+"  forces Vector");
			fVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			fVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			fVectorField[i][0].setEditable(false);
		}
		
		//D
		final DecimalField[][] displacementField = new DecimalField[displacementMatrix.getNumRow()][displacementMatrix.getNumCol()];
		for (int k=0; k<displacementField.length; k++) {
			displacementField[k][0] = new DecimalField(displacementMatrix.getElement(k, 0), 7, formatNumber());
			//displacementField[k][0].setToolTipText("Equation ["+label[k]+"][1] of the element "+elm.getLabel()+"  Displacements Vector");
			displacementField[k][0].setBorder(BorderFactory.createEmptyBorder());
			displacementField[k][0].setHorizontalAlignment(SwingConstants.CENTER);
			displacementField[k][0].setEditable(true);
			displacementField[k][0].addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event){
					setD(displacementField);
					execute();
				}
			});
		}
		
		kMatrix.mul(displacementMatrix);
		
		kMatrix.sub(fVector);
		
		DecimalField[][] pVectorField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for(int i =0; i< kMatrix.getNumRow(); i++){
			pVectorField[i][0] = new DecimalField(kMatrix.getElement(i,0), 7, formatNumber());
			//pVectorField[i][0].setToolTipText("Equation ["+label[i]+"][1] of the element "+elm.getLabel()+"  forces Vector");
			pVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			pVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			pVectorField[i][0].setEditable(false);
		}
		
		NewMatrixViewTableDialog dlgK = new NewMatrixViewTableDialog("Model Global Stiffness Matrix", kMatrixField);
		NewMatrixViewTableDialog dlgF = new NewMatrixViewTableDialog("Model Global Forces Vector", fVectorField);
		NewMatrixViewTableDialog dlgD = new NewMatrixViewTableDialog("Nodal Displacements", displacementField);
		NewMatrixViewTableDialog dlgP = new NewMatrixViewTableDialog("End Forces Vector", pVectorField);
		
		HypothesisPanel f = new HypothesisPanel(dlgP, "p", "=", dlgK, "k", "*", dlgD, "d", "-", dlgF, "fe");
		dialog.addTab("Model", f);
	}
	
//*****************************************************************************
	
	public void showDialog(){
    	dialog.showDialog(parent, " p = k * d - fe ");
    }	
	
	public void setD(DecimalField[][] displacementField){
		for(int i = 0; i < displacementField.length; i++){
			displacementMatrix.setElement(i, 0, displacementField[i][0].getValue());
		}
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
