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
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.MismatchedSizeException;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/**
 * ModelEquilibriumDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelEquilibriumDialog {
	
	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private IMatrix displacementMatrix;
	private ResourceBundle bundle;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelEquilibriumDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		initDisplacementMatrix();
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	private void execute() {
		dialog.removeAllTabs();
		
		//Stiffness Matrix
		IMatrix kMatrix = null;
		try {
			kMatrix = parent.getLearnModel().getAssembler().getC(); 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		ListIterator<Node> nodsList = parent.getLearnModel().getAssembler().getModel().getNodesList().listIterator();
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
		
		nodsList = parent.getLearnModel().getAssembler().getModel().getNodesList().listIterator();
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
				kMatrixField[i][j].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "][" + label[j] + "]");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}
		
		//Forces Vector
		IMatrix fVector = null;
		try {
			fVector = parent.getLearnModel().getAssembler().getE().toMatrix();
			fVector.add(parent.getLearnModel().getAssembler().getN().toMatrix());
		} catch (MismatchedSizeException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		DecimalField[][] fVectorField = new DecimalField[fVector.getNumRow()][fVector.getNumCol()];
		for (int i = 0; i < fVector.getNumRow(); i++) {
			fVectorField[i][0] = new DecimalField(fVector.getElement(i, 0), 7, formatNumber());
			fVectorField[i][0].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "]");
			fVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			fVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			fVectorField[i][0].setEditable(false);
		}
		
		//D
		final DecimalField[][] displacementField = new DecimalField[displacementMatrix.getNumRow()][displacementMatrix.getNumCol()];
		for (int k = 0; k < displacementField.length; k++) {
			displacementField[k][0] = new DecimalField(displacementMatrix.getElement(k, 0), 7, formatNumber());
			displacementField[k][0].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[k] + "]");
			displacementField[k][0].setBorder(BorderFactory.createEmptyBorder());
			displacementField[k][0].setHorizontalAlignment(SwingConstants.CENTER);
			displacementField[k][0].setEditable(true);
			displacementField[k][0].addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent event) {
					setD(displacementField);
					execute();
				}
			});
		}
		
		kMatrix.mul(displacementMatrix);
		
		kMatrix.sub(fVector);
		
		DecimalField[][] pVectorField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for (int i = 0; i < kMatrix.getNumRow(); i++) {
			pVectorField[i][0] = new DecimalField(kMatrix.getElement(i, 0), 7, formatNumber());
			pVectorField[i][0].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "]");
			pVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
			pVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			pVectorField[i][0].setEditable(false);
		}
		
		MatrixPanel dlgK = new MatrixPanel(kMatrixField);
		MatrixPanel dlgF = new MatrixPanel(fVectorField);
		MatrixPanel dlgD = new MatrixPanel(displacementField);
		MatrixPanel dlgP = new MatrixPanel(pVectorField);
		
		HypothesisPanel f = new HypothesisPanel(dlgP, "p", "=", dlgK, "k", "*", dlgD, "d", "-", dlgF, "fe");
		dialog.addTab(bundle.getString("uiMsgModel"), f);
	}
	
	/**
	 * The method that initialize the displacement fields according with progress of resolution of the problem.
	 */
	private void initDisplacementMatrix() {
		this.displacementMatrix = new IMatrix(parent.getLearnModel().getAssembler().getSizeOfX(), 1);
		displacementMatrix.setZero();
		if (parent.isSolved()) {
			displacementMatrix.set(parent.getLearnModel().getAssembler().getX().toMatrix());
		}
	}
	
	/**
	 * The method that set the displacements according with the change made by the user.
	 * @param displacementField The Displacement Field Array
	 */
	private void setD(DecimalField[][] displacementField) { 
		for (int i = 0; i < displacementField.length; i++) {
			displacementMatrix.setElement(i, 0, displacementField[i][0].getValue());
		}
	}
	
	/**
	 * The method return a NumberFormat.
	 * @return fmt The Number Format.
	 */
	private NumberFormat formatNumber() {
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
	
	/**
	 * The method that shows the dialog.
	 */
	public void showDialog() {
    	dialog.showDialog(parent, bundle.getString("uiModelEquilibriumDialog"));
    }
}
