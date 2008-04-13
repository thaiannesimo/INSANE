/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.MismatchedSizeException;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/**
 * ModelEquilibriumDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelEquilibriumDialog extends LearnDialog {
	
	private DecimalField[][] displacementField;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelEquilibriumDialog(InternalInterfaceLearn parent) {
		super(parent);
		initDisplacementsField();
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		this.getTabbedPane().removeAll();
		
		//Stiffness Matrix
		IMatrix kMatrix = null;
		try {
			kMatrix = this.getParent().getFemAssembler().getC(); 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		ListIterator<Node> nodsList = this.getParent().getFemAssembler().getModel().getNodesList().listIterator();
		int[] label = new int[kMatrix.getNumCol()];
		int cont = 0;
		while (nodsList.hasNext()) {
			Node node = nodsList.next();
			IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
			for (int i = 0; i < equations.getSize(); i++) {
				if (equations.getIntPointValue(i) > 0) {
					label[cont] = equations.getIntPointValue(i);
					cont++;
				}
			}
		}
		
		nodsList = this.getParent().getFemAssembler().getModel().getNodesList().listIterator();
		while (nodsList.hasNext()) {
			Node node = nodsList.next();
			IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
			for (int i = 0; i < equations.getSize(); i++) {
				if (equations.getIntPointValue(i) < 0) {
					label[cont] = equations.getIntPointValue(i);
					cont++;
				}
			}
		}
		
		DecimalField[][] kMatrixField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for (int i = 0; i < kMatrix.getNumRow(); i++) {
			for (int j = 0; j < kMatrix.getNumCol(); j++) {
				kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
				kMatrixField[i][j].setToolTipText(this.getBundle().getString("uiMsgEquation") + " [" + label[i] + "][" + label[j] + "]");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}
		
		//Forces Vector
		IMatrix fVector = null;
		try {
			fVector = this.getParent().getFemAssembler().getE().toMatrix();
			fVector.add(this.getParent().getFemAssembler().getN().toMatrix());
		} catch (MismatchedSizeException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		DecimalField[][] fVectorField = new DecimalField[fVector.getNumRow()][fVector.getNumCol()];
		for (int i = 0; i < fVector.getNumRow(); i++) {
			fVectorField[i][0] = new DecimalField(fVector.getElement(i, 0), 7, formatNumber());
			fVectorField[i][0].setToolTipText(this.getBundle().getString("uiMsgEquation") + " [" + label[i] + "]");
			fVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			fVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			fVectorField[i][0].setEditable(false);
		}
		
		//D
		kMatrix.mul(this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().toMatrix());
		
		kMatrix.sub(fVector);
		
		DecimalField[][] pVectorField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for (int i = 0; i < kMatrix.getNumRow(); i++) {
			pVectorField[i][0] = new DecimalField(kMatrix.getElement(i, 0), 7, formatNumber());
			pVectorField[i][0].setToolTipText(this.getBundle().getString("uiMsgEquation") + " [" + label[i] + "]");
			pVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			pVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			pVectorField[i][0].setEditable(false);
		}
		
		MatrixPanel dlgK = new MatrixPanel(kMatrixField);
		MatrixPanel dlgF = new MatrixPanel(fVectorField);
		MatrixPanel dlgD = new MatrixPanel(displacementField);
		MatrixPanel dlgP = new MatrixPanel(pVectorField);
		
		HypothesisPanel f = new HypothesisPanel(dlgP, "p", "=", dlgK, "k", "*", dlgD, "d", "-", dlgF, "fe");
		this.getTabbedPane().addTab(this.getBundle().getString("uiMsgModel"), f);
	}
	
	/**
	 * The method that initialize the displacement fields according with progress of resolution of the problem.
	 */
	private void initDisplacementsField() {
		IVector displacementMatrix = this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector();
		for (int i = 0; i < displacementMatrix.getSize(); i++) {
				displacementField[i][0] = new DecimalField(displacementMatrix.getElement(i), 7, formatNumber());
				displacementField[i][0].setBorder(BorderFactory.createEmptyBorder());
				displacementField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				displacementField[i][0].setEditable(true);
				displacementField[i][0].addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent event) {
						setD();
						execute();
					}
				});
		}
	}
	
	/**
	 * The method that set the displacements according with the change made by the user.
	 */
	private void setD() { 
		IVector displacementVector = new IVector(this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().getSize());
		for (int i = 0; i < this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().getSize(); i++) {
			displacementVector.setElement(i, displacementField[i][0].getValue());
		}
		this.getParent().getLearnModel().getInteractiveData().getModelValues().setDisplacementsVector(displacementVector);
	}
}
