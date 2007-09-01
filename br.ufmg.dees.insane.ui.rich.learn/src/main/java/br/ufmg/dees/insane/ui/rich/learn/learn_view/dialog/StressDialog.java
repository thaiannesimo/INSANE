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
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class StressDialog {
	
	private InternalInterfaceLearn parent;
	private IMatrix displacementMatrix;
	TabbedDialog dialog = new TabbedDialog();
	
//*****************************************************************************
	
	/** Creates new SetElmAttributesCommand */
	public StressDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		initDisplacementMatrix();
		execute();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() throws DialogException {
		
		dialog.removeAllTabs();
		
		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
		ArrayList<Degeneration> ip = elm.getDegenerations();
		ListIterator<Degeneration> ipLI = ip.listIterator();
		
		while (ipLI.hasNext()){
			Degeneration deg = ipLI.next();
			double[] nc = deg.getRepresentation().getNaturalcoords().toDouble();
			IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			IMatrix derivedShape = elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			IMatrix secondDerivedShape = elm.getShape().getSecondDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			IMatrix B = elm.getAnalysisModel().getInternalVariableOperator(derivedShape, secondDerivedShape, shape, elm.getCartesianNodalCoordsMatrix());
			
			DecimalField[][] bField = new DecimalField[B.getNumRow()][B.getNumCol()];
			for(int i =0; i< B.getNumRow(); i++){
				for(int j=0; j<B.getNumCol(); j++){
					bField[i][j] = new DecimalField(B.getElement(i,j), 7, formatNumber());
					bField[i][j].setBorder(BorderFactory.createEmptyBorder());
					bField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					bField[i][j].setEditable(false);
				}
			}
			
			IMatrix D = elm.getAnalysisModel().getDualInternalVariableOperator(elm.getDegenerations().get(0).getMaterial().getPs());
			DecimalField[][] dField = new DecimalField[D.getNumRow()][D.getNumCol()];
			for(int i =0; i< D.getNumRow(); i++){
				for(int j=0; j<D.getNumCol(); j++){
					dField[i][j] = new DecimalField(D.getElement(i,j), 7, formatNumber());
					dField[i][j].setBorder(BorderFactory.createEmptyBorder());
					dField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					dField[i][j].setEditable(false);	
				}
			}
			
			//D
			final DecimalField[][] displacementField = new DecimalField[displacementMatrix.getNumRow()][displacementMatrix.getNumCol()];
			for (int k=0; k<displacementField.length; k++) {
				displacementField[k][0] = new DecimalField(displacementMatrix.getElement(k, 0), 7, formatNumber());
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
			
			D.mul(B);
			
			D.mul(displacementMatrix);
			
			DecimalField[][] stressField = new DecimalField[D.getNumRow()][D.getNumCol()];
			for(int i =0; i< D.getNumRow(); i++){
				for(int j=0; j<D.getNumCol(); j++){
					stressField[i][j] = new DecimalField(D.getElement(i,j), 7, formatNumber());
					stressField[i][j].setBorder(BorderFactory.createEmptyBorder());
					stressField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					stressField[i][j].setEditable(false);
				}
			}

			NewMatrixViewTableDialog DMatrixDlg = new NewMatrixViewTableDialog("D Matrix", dField );
			NewMatrixViewTableDialog StressDlg = new NewMatrixViewTableDialog("Stress", stressField);
			NewMatrixViewTableDialog displacementsDlg = new NewMatrixViewTableDialog("d", displacementField);
			NewMatrixViewTableDialog BMatrixDlg = new NewMatrixViewTableDialog("B", bField);
			
			HypothesisPanel f = new HypothesisPanel(StressDlg, "\u03c3", "=", DMatrixDlg, "D", "*", BMatrixDlg, "B", "*", displacementsDlg, "d");
			dialog.addTab(elm.getLabel()+"->"+deg.getLabel(), f);
			}
    }
	
//*****************************************************************************
	
	private void initDisplacementMatrix(){
		this.displacementMatrix = new IMatrix(((LearnController)parent.getView().getController()).getElementsSelection().get(0).getNumberOfDegreesOfFreedom(), 1);
		displacementMatrix.setZero();
		if (parent.isSolved()){
			Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
			ListIterator<ElementNode> nodeList = elm.getIncidence().listIterator();
			int cont = 0;
			while(nodeList.hasNext()){
				Node node = nodeList.next();
				for(int i = 0; i<node.getNumberOfDegreesOfFreedom(); i++){
					displacementMatrix.setElement(cont, 0, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
					cont++;
				}
			}
		}
	}
	
//*****************************************************************************

	public void setD(DecimalField[][] displacementField){
		for(int i = 0; i < displacementField.length; i++){
			displacementMatrix.setElement(i, 0, displacementField[i][0].getValue());
		}
	}
	
//*****************************************************************************

	//Number Format
	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
	
//*****************************************************************************
	
	public void showDialog(){
    	dialog.showDialog(parent, "\u03c3 = D * B * d  ");
    }	
	
//*****************************************************************************
}

