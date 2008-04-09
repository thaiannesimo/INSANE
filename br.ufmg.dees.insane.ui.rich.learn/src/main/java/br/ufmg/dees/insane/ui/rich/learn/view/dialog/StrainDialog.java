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
import java.util.HashMap;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.element.Element;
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
	private HashMap<Element, DecimalField[][]> elementDisplacement;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public StrainDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		initElementDisplacement();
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

				IVector eVector = matrixB.mul(parent.getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector());

				DecimalField[][] eField = new DecimalField[eVector.getSize()][1];
				for (int i = 0; i < eVector.getSize(); i++) {
					eField[i][0] = new DecimalField(eVector.getElement(i), 7, formatNumber());
					eField[i][0].setBorder(BorderFactory.createEmptyBorder());
					eField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
					eField[i][0].setToolTipText(elm.getAnalysisModel().getInternalVariablesLabels()[i % elm.getAnalysisModel().getInternalVariablesLabels().length]);
					eField[i][0].setEditable(false);
				}

				MatrixPanel matrixDBlg = new MatrixPanel(bField);
				MatrixPanel matrixDisplacementsDlg = new MatrixPanel(elementDisplacement.get(elm));
				MatrixPanel matrixEDlg = new MatrixPanel(eField);
				HypothesisPanel f = new HypothesisPanel(matrixEDlg, "\u03B5", "=", matrixDBlg, "B", "*", matrixDisplacementsDlg, "d");
				dialog.addTab(bundle.getString("uiMsgElement") + " " + elm.getLabel() + " \u2192 " + point.getId(), f);

				count++;
			}
		}
	}

	/**
	 * The method that initialize the displacement fields according with progress of resolution of the problem.
	 */
	private void initElementDisplacement() {
		elementDisplacement = new HashMap<Element, DecimalField[][]>();
		ListIterator<Element> elmIt = ((LearnController) parent.getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			IVector displacementsVector = parent.getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector();
			final DecimalField[][] displacement = new DecimalField[displacementsVector.getSize()][1];
			for (int k = 0; k < displacement.length; k++) {
				displacement[k][0] = new DecimalField(displacementsVector.getElement(k), 7, formatNumber());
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
			elementDisplacement.put(elm, displacement);
		}
	}

	/**
	 * The method that set the displacements according with the change made by the user.
	 */
	private void setD() {
		ListIterator<Element> elmIt = ((LearnController) parent.getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			IVector displacementVector = new IVector(elementDisplacement.get(elm).length);
			for (int i = 0; i < elementDisplacement.get(elm).length; i++) {
				displacementVector.setElement(i, elementDisplacement.get(elm)[i][0].getValue());
			}
			parent.getLearnModel().getInteractiveData().getElementValues(elm).setDisplacementsVector(displacementVector);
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
