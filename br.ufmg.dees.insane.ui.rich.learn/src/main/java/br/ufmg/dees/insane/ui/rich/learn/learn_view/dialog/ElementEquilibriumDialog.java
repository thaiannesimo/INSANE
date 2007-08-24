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
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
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

public class ElementEquilibriumDialog {
	
	private InternalInterfaceLearn parent;
	TabbedDialog dialog = new TabbedDialog();
	private IMatrix displacementMatrix;
	
	public ElementEquilibriumDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.displacementMatrix = new IMatrix(parent.getAssembler().getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()*parent.getAssembler().getModel().getElementsList().get(0).getIncidence().size(), 1);
		displacementMatrix.setZero();
		execute();
	}
	
	
	/** Execute method. */
	public void execute() {
		
		// dialogo da matriz K
		NewMatrixViewTableDialog dlgK ;
		NewMatrixViewTableDialog dlgF ;
		NewMatrixViewTableDialog dlgD ;
		NewMatrixViewTableDialog dlgP ;
		
		dialog.removeAllTabs();
		
		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
		
		//Stiffness Matrix
		IMatrix kMatrix = null;
		try {
			kMatrix = elm.getC(); 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		ListIterator<ElementNode> nodsList = elm.getIncidence().listIterator();
		int[] label = new int[kMatrix.getNumCol()];
		int cont = 0;
		while(nodsList.hasNext()){
			Node node = nodsList.next();
			IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
			for(int i = 0; i < equations.getSize(); i++){
				label[cont] = equations.getIntPointValue(i);
				cont++;
			}
		}
		
		DecimalField[][] kMatrixField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for(int i =0; i< kMatrix.getNumRow(); i++){
			for(int j=0; j< kMatrix.getNumCol(); j++){
				kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i,j), 7, formatNumber());
				kMatrixField[i][j].setToolTipText("Equation ["+label[i]+"]["+label[j]+"] of the element "+elm.getLabel()+"  Stiffness Matrix");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}
		
		//Forces Vector
		IMatrix fVector = elm.getE().toMatrix();
		
		DecimalField[][] fVectorField = new DecimalField[fVector.getNumRow()][fVector.getNumCol()];
		for(int i =0; i< fVector.getNumRow(); i++){
			fVectorField[i][0] = new DecimalField(fVector.getElement(i,0), 7, formatNumber());
			fVectorField[i][0].setToolTipText("Equation ["+label[i]+"][1] of the element "+elm.getLabel()+"  forces Vector");
			fVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			fVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			fVectorField[i][0].setEditable(false);
		}
		
		//D
		final DecimalField[][] displacementField = new DecimalField[displacementMatrix.getNumRow()][displacementMatrix.getNumCol()];
		for (int k=0; k<displacementField.length; k++) {
			displacementField[k][0] = new DecimalField(displacementMatrix.getElement(k, 0), 7, formatNumber());
			displacementField[k][0].setToolTipText("Equation ["+label[k]+"][1] of the element "+elm.getLabel()+"  Displacements Vector");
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
			pVectorField[i][0].setToolTipText("Equation ["+label[i]+"][1] of the element "+elm.getLabel()+"  forces Vector");
			pVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			pVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			pVectorField[i][0].setEditable(false);
		}
		
		dlgK = new NewMatrixViewTableDialog("Element Global Stiffness Matrix", kMatrixField.length, kMatrixField[0].length, kMatrixField);
		dlgF = new NewMatrixViewTableDialog("Element Global Forces Vector", fVectorField.length, fVectorField[0].length, fVectorField);
		dlgD = new NewMatrixViewTableDialog("Nodal Displacements", displacementField.length, displacementField[0].length, displacementField);
		dlgP = new NewMatrixViewTableDialog("End Forces Vector", pVectorField.length, pVectorField[0].length, pVectorField);
		
		HypothesisPanel f = new HypothesisPanel(2,7,1,dlgK,"k * ",dlgD,"d - ",dlgF, "fe", dlgP,"p = ");
		dialog.addTab(elm.getLabel(), f);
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
