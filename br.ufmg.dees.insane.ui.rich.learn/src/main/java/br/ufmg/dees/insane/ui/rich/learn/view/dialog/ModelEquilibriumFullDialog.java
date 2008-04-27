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

import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.ToolTipManager;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * ModelEquilibriumFullDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelEquilibriumFullDialog extends LearnDialog {

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelEquilibriumFullDialog(InternalInterfaceLearn parent) {
		super(parent);
		execute();
	}

	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		this.getTabbedPane().removeAll();
		IMatrix kMatrix = new IMatrix(this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		kMatrix.setZero();

		ArrayList<Integer> labelModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getEquationsNumbers();
		ArrayList<Boolean> restraintsModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getRestraints();


		String[][] toolTips = new String[this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()][this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()];
		for (int i = 0; i < toolTips.length; i++) {
			for (int j = 0; j < toolTips[0].length; j++) {
				toolTips[i][j] = "<B>" + this.getBundle().getString("uiMsgEquation") + " [" + labelModel.get(i) + "] [" + labelModel.get(j) + "]" + "</B><BR>";
			}
		}

		JTextField[][] displacementsField = new JTextField[this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().getSize()][1];
		for (int i = 0; i < this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().getSize(); i++) {
			if (this.getParent().isSolved()) {
				displacementsField[i][0] = new DecimalField(this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().getElement(i), 7, formatNumber());
			} else {
				if (restraintsModel.get(i)) {
					displacementsField[i][0] = new DecimalField(this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().getElement(i), 7, formatNumber());
				} else {
					displacementsField[i][0] = new JTextField(this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNodeValues(Node.DOF_LABELS).getStringPointValue(i % this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNodeValues(Node.DOF_LABELS).getSize()));
					displacementsField[i][0].setColumns(7);
				}
			}
			displacementsField[i][0].setToolTipText("<HTML>" + toolTips[i][0] + "</HTML>");
			displacementsField[i][0].setBorder(BorderFactory.createEmptyBorder());
			displacementsField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			displacementsField[i][0].setEditable(false);
		}

		IVector feVector = new IVector(labelModel.size());
		feVector.zero();
		ListIterator<Element> elemIt = this.getParent().getLearnModel().getFemModel().getElementsList().listIterator();
		while (elemIt.hasNext()) {
			Element elem = elemIt.next();
			ArrayList<Integer> equationsNumberElem = this.getParent().getLearnModel().getInteractiveData().getElementValues(elem).getEquationsNumbers();
			IVector feElemVector = elem.getE();
			for (int i = 0; i < equationsNumberElem.size(); i++) {
				int index = labelModel.indexOf(equationsNumberElem.get(i));
				feVector.setElement(index, feVector.getElement(index) + feElemVector.getElement(i));
			}
		}

		DecimalField[][] feField = new DecimalField[feVector.getSize()][1];
		for (int i = 0; i < feVector.getSize(); i++) {
			feField[i][0] = new DecimalField(feVector.getElement(i), 7, formatNumber());
			feField[i][0].setToolTipText("<HTML>" + toolTips[i][0] + "</HTML>");
			feField[i][0].setBorder(BorderFactory.createEmptyBorder());
			feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			feField[i][0].setEditable(false);
		}

		IVector pVector = new IVector(labelModel.size());
		pVector.zero();
		ListIterator<Node> nodes = this.getParent().getLearnModel().getFemModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			Node node = nodes.next();
			if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					pVector.setElement(labelModel.indexOf(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)), node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
				}
			}
		}

		JTextField[][] pField = new JTextField[pVector.getSize()][1];
		for (int i = 0; i < pVector.getSize(); i++) {
			if (this.getParent().isSolved()) {
				pField[i][0] = new DecimalField(pVector.getElement(i), 7, formatNumber());
			} else {
				if (restraintsModel.get(i)) {
					pField[i][0] = new JTextField("?");
					pField[i][0].setColumns(7);
				} else {
					pField[i][0] = new DecimalField(pVector.getElement(i), 7, formatNumber());
				}
			}
			pField[i][0].setToolTipText("<HTML>" + toolTips[i][0] + "</HTML>");
			pField[i][0].setBorder(BorderFactory.createEmptyBorder());
			pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			pField[i][0].setEditable(false);
		}

		ArrayList<Element> elementList = this.getParent().getLearnModel().getFemModel().getElementsList();
		for (int i = 0; i < elementList.size(); i++) {
			ArrayList<Integer> labelElm = this.getParent().getLearnModel().getInteractiveData().getElementValues(elementList.get(i)).getEquationsNumbers();
			IMatrix kElmMatrix = null;
			try {
				kElmMatrix = elementList.get(i).getC(); 
				String color = getColor();
				for (int j = 0; j < kElmMatrix.getNumRow(); j++) {
					for (int k = 0; k < kElmMatrix.getNumCol(); k++) {
						int numRow = labelModel.indexOf(labelElm.get(j));
						int numCol = labelModel.indexOf(labelElm.get(k));
						kMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kMatrix.getElement(numRow, numCol));
						toolTips[numRow][numCol] += "<FONT COLOR=\"" + color + "\">" + this.getBundle().getString("uiMsgElement") + elementList.get(i).getLabel() + " \u2192 " + kElmMatrix.getElement(j, k) + "</FONT>" + "<BR>";

					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} 
		}

		DecimalField[][] kMatrixField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for (int i = 0; i < kMatrix.getNumRow(); i++) {
			for (int j = 0; j < kMatrix.getNumCol(); j++) {
				kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
				ToolTipManager.sharedInstance().setInitialDelay(0);
				kMatrixField[i][j].setToolTipText("<HTML>" + toolTips[i][j] + "</HTML>");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}

		MatrixPanel dlgK = new MatrixPanel(kMatrixField);
		MatrixPanel dlgF = new MatrixPanel(feField);
		MatrixPanel dlgD = new MatrixPanel(displacementsField);
		MatrixPanel dlgP = new MatrixPanel(pField);

		HypothesisPanel f = new HypothesisPanel(dlgK, "K", "*", dlgD, "d", "=", dlgP, "P", "+", dlgF, "Feq");
		this.getTabbedPane().addTab(this.getBundle().getString("uiMsgModel"), f);
	}

	/**
	 * The method return a string representing a color in HMTL.
	 * @return colorString
	 */
	private String getColor() {
		int[] colorNumber = {(int) Math.round(Math.random() * 13),
				(int) Math.round(Math.random() * 13),
				(int) Math.round(Math.random() * 13),
				(int) Math.round(Math.random() * 13),
				(int) Math.round(Math.random() * 13),
				(int) Math.round(Math.random() * 13)};

		String colorString = "#";
		for (int i = 0; i < colorNumber.length; i++) {
			switch (colorNumber[i]) {
			case 0:
				colorString += "0";
				break;
			case 1:
				colorString += "1";
				break;
			case 2:
				colorString += "2";
				break;
			case 3:
				colorString += "3";
				break;
			case 4:
				colorString += "4";
				break;
			case 5:
				colorString += "5";
				break;
			case 6:
				colorString += "6";
				break;
			case 7:
				colorString += "7";
				break;
			case 8:
				colorString += "8";
				break;
			case 9:
				colorString += "9";
				break;
			case 10:
				colorString += "A";
				break;
			case 11:
				colorString += "B";
				break;
			case 12:
				colorString += "C";
				break;
			case 13:
				colorString += "D";
				break;
			case 14:
				colorString += "E";
				break;
			case 15:
				colorString += "F";
				break;
			default:
				break;
			}
		}

		return colorString;
	}

	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (e.getSource().equals(InternalInterfaceLearn.getBtnSolution())) {
			execute();
		}
	}

	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiModelEquilibriumFullDialog");
	}
}
