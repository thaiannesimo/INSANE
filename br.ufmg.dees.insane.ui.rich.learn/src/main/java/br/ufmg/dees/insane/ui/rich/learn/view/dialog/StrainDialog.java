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
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * StrainDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class StrainDialog {

	private final InternalInterfaceLearn parent;
	private final TabbedDialog dialog = new TabbedDialog();
	private final ResourceBundle bundle;
	private final ArrayList<IMatrix> displacementMatrix = new ArrayList<IMatrix>();
	private final ArrayList<DecimalField[][]> displacementField = new ArrayList<DecimalField[][]>();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public StrainDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		initDisplacementMatrix();
		initDisplacementField();
		execute();
	}

	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	private void execute() {
		int count = 0;
		dialog.removeAllTabs();
		ListIterator<Element> elmIt = ((LearnController) parent.getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			ListIterator<Vertex> it = ((LearnController) parent.getView().getController()).getVertexSelection(elm).listIterator();
			while (it.hasNext()) { 
				Vertex point = it.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix derivedShape = elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix secondDerivedShape = elm.getShape().getSecondDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixB = elm.getAnalysisModel().getInternalVariablesOperator(derivedShape, secondDerivedShape, shape, elm.getCartesianNodalCoordsMatrix());

				DecimalField[][] bField = new DecimalField[matrixB.getNumRow()][matrixB.getNumCol()];
				for (int i = 0; i < matrixB.getNumRow(); i++) {
					for (int j = 0; j < matrixB.getNumCol(); j++) {
						bField[i][j] = new DecimalField(matrixB.getElement(i, j), 7, formatNumber());
						bField[i][j].setBorder(BorderFactory.createEmptyBorder());
						bField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						bField[i][j].setEditable(false);
					}
				}
				
				matrixB.mul(displacementMatrix.get(count));

				DecimalField[][] eField = new DecimalField[matrixB.getNumRow()][matrixB.getNumCol()];
				for (int i = 0; i < matrixB.getNumRow(); i++) {
					for (int j = 0; j < matrixB.getNumCol(); j++) {
						eField[i][j] = new DecimalField(matrixB.getElement(i, j), 7, formatNumber());
						eField[i][j].setBorder(BorderFactory.createEmptyBorder());
						eField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						eField[i][j].setToolTipText(elm.getAnalysisModel().getInternalVariablesLabels()[i % elm.getAnalysisModel().getInternalVariablesLabels().length]);
						eField[i][j].setEditable(false);
					}
				}

				MatrixPanel matrixDBlg = new MatrixPanel(bField);
				MatrixPanel matrixDisplacementsDlg = new MatrixPanel(displacementField.get(count));
				MatrixPanel matrixEDlg = new MatrixPanel(eField);
				HypothesisPanel f = new HypothesisPanel(matrixEDlg, "\u03B5", "=", matrixDBlg, "B", "*", matrixDisplacementsDlg, "d");
				dialog.addTab(bundle.getString("uiMsgElement") + " " + elm.getLabel() + " \u2192 " + point.getId(), f);

				count++;
			}
		}
	}

	/**
	 * The method that initialize the displacement matrix according with progress of resolution of the problem.
	 */
	private void initDisplacementMatrix() {
		ListIterator<Element> elmIt = ((LearnController) parent.getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			for (int i = 0; i < ((LearnController) parent.getView().getController()).getVertexSelection(elm).size(); i++) {
				IMatrix displacement = new IMatrix(elm.getNumberOfDegreesOfFreedom(), 1);
				displacement.setZero();
				if (parent.isSolved()) {
					ListIterator<ElementNode> nodeList = elm.getIncidence().listIterator();
					int cont = 0;
					while (nodeList.hasNext()) {
						Node node = nodeList.next();
						for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
							displacement.setElement(cont, 0, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
							cont++;
						}
					}
				}
				displacementMatrix.add(displacement);
			}
		}
	}

	/**
	 * The method that initialize the displacement fields according with progress of resolution of the problem.
	 */
	private void initDisplacementField() {
		for (int i = 0; i < displacementMatrix.size(); i++) {
			final DecimalField[][] displacement = new DecimalField[displacementMatrix.get(i).getNumRow()][displacementMatrix.get(i).getNumCol()];
			for (int k = 0; k < displacement.length; k++) {
				displacement[k][0] = new DecimalField(displacementMatrix.get(i).getElement(k, 0), 7, formatNumber());
				displacement[k][0].setBorder(BorderFactory.createEmptyBorder());
				displacement[k][0].setHorizontalAlignment(SwingConstants.CENTER);
				displacement[k][0].setEditable(true);
				displacement[k][0].addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent event) {
						setD();
						execute();
					}
				});
			}
			displacementField.add(displacement);
		}
	}

	/**
	 * The method that set the displacements according with the change made by the user.
	 */
	private void setD() {
		for (int i = 0; i < displacementField.size(); i++) {
			for (int j = 0; j < displacementField.get(i).length; j++) {
				displacementMatrix.get(i).setElement(j, 0, displacementField.get(i)[j][0].getValue());
				displacementField.get(i)[j][0].setValue(displacementField.get(i)[j][0].getValue());
			}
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
		dialog.showDialog(parent, bundle.getString("uiStrainDialog"));
	}

	/**
	 * The method that return the number of tabs in the dialog.
	 * @return The number of tabs in the dialog.
	 */
	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
}
