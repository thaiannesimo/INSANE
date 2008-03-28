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
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.MismatchedSizeException;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/**
 * ElementEquilibriumDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementEquilibriumDialog {

	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private ResourceBundle bundle;
	private ArrayList<IMatrix> displacementMatrix = new ArrayList<IMatrix>();
	private ArrayList<DecimalField[][]> displacementField = new ArrayList<DecimalField[][]>();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementEquilibriumDialog(InternalInterfaceLearn parent) {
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
		dialog.removeAllTabs();

		int count = 0;
		ListIterator<Element> elmIt = ((LearnController) parent.getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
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
			while (nodsList.hasNext()) {
				Node node = nodsList.next();
				IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
				for (int i = 0; i < equations.getSize(); i++) {
					label[cont] = equations.getIntPointValue(i);
					cont++;
				}
			}

			DecimalField[][] kField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				for (int j = 0; j < kMatrix.getNumCol(); j++) {
					kField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
					kField[i][j].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "][" + label[j] + "] " + bundle.getString("uiMsgOfTheElement") + " " + bundle.getString("uiMsgElement") + " " + elm.getLabel() + " " + bundle.getString("uiMsgStiffnessMatrix"));
					kField[i][j].setBorder(BorderFactory.createEmptyBorder());
					kField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					kField[i][j].setEditable(false);
				}
			}

			//Forces Vector
			IMatrix fVector = null;
			try {
				fVector = elm.getE().toMatrix();
			} catch (MismatchedSizeException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}

			DecimalField[][] feField = new DecimalField[fVector.getNumRow()][fVector.getNumCol()];
			for (int i = 0; i < fVector.getNumRow(); i++) {
				feField[i][0] = new DecimalField(fVector.getElement(i, 0), 7, formatNumber());
				feField[i][0].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "][1] " + bundle.getString("uiMsgOfTheElement") + " " + bundle.getString("uiMsgElement") + " " + elm.getLabel() + " " + bundle.getString("uiMsgForcesVector"));
				feField[i][0].setBorder(BorderFactory.createEmptyBorder());
				feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				feField[i][0].setEditable(false);
			}

			kMatrix.mul(displacementMatrix.get(count));

			kMatrix.sub(fVector);

			DecimalField[][] pField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				pField[i][0] = new DecimalField(kMatrix.getElement(i, 0), 7, formatNumber());
				pField[i][0].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "][1] " + bundle.getString("uiMsgOfTheElement") + " " + bundle.getString("uiMsgElement") + " " + elm.getLabel() + " " + bundle.getString("uiMsgForcesVector"));
				pField[i][0].setBorder(BorderFactory.createEmptyBorder());
				pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				pField[i][0].setEditable(false);
			}

			MatrixPanel dlgK = new MatrixPanel(kField);
			MatrixPanel dlgF = new MatrixPanel(feField);
			MatrixPanel dlgD = new MatrixPanel(displacementField.get(count));
			MatrixPanel dlgP = new MatrixPanel(pField);

			HypothesisPanel f = new HypothesisPanel(dlgP, "p", "=", dlgK, "k", "*", dlgD, "d", "-", dlgF, "fe");
			dialog.addTab(bundle.getString("uiMsgElement") + " " + elm.getLabel(), f);

			count++;
		}
	}

	/**
	 * The method that initialize the displacement matrix according with progress of resolution of the problem.
	 */
	private void initDisplacementMatrix() {
		ListIterator<Element> elmIt = ((LearnController) parent.getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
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
		dialog.showDialog(parent, bundle.getString("uiElementEquilibriumDialog"));
	}

	/**
	 * The method that return the number of tabs in the dialog.
	 * @return The number of tabs in the dialog.
	 */
	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
}
