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

import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.ToolTipManager;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * ModelReducedStiffnessDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ModelReducedStiffnessDialog extends LearnDialog {

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelReducedStiffnessDialog(InternalInterfaceLearn parent) {
		super(parent);
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		IMatrix kredMatrix = new IMatrix(this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		kredMatrix.setZero();
		ArrayList<Integer> labelModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getEquationsNumbers();
		String[][] toolTips = new String[this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()][this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()];
		for (int i = 0; i < toolTips.length; i++) {
			for (int j = 0; j < toolTips[0].length; j++) {
				toolTips[i][j] = "<B>" + this.getBundle().getString("uiMsgEquation") + " [" + labelModel.get(i) + "] [" + labelModel.get(j) + "]" + "</B><BR>";
			}
		}
		ArrayList<Element> elementList = ((LearnController) this.getParent().getView().getController()).getElementsSelection();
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
						kredMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kredMatrix.getElement(numRow, numCol));
						toolTips[numRow][numCol] += "<FONT COLOR=\"" + color + "\">" + this.getBundle().getString("uiMsgElement") + elementList.get(i).getLabel() + " \u2192 " + kElmMatrix.getElement(j, k) + "</FONT>" + "<BR>";
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} 
		}
		
		ArrayList<Boolean> restraints = this.getParent().getLearnModel().getInteractiveData().getModelValues().getRestraints();

		
		JTextField[][] kredMatrixField = new JTextField[kredMatrix.getNumRow()][kredMatrix.getNumCol()];
		for (int i = 0; i < kredMatrix.getNumRow(); i++) {
			for (int j = 0; j < kredMatrix.getNumCol(); j++) {
				if (restraints.get(i) || restraints.get(j)) {
					kredMatrixField[i][j] = new JTextField("-");
					ToolTipManager.sharedInstance().setInitialDelay(0);
					ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
					kredMatrixField[i][j].setToolTipText("<HTML>" + toolTips[i][j] + "</HTML>");
					kredMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
					kredMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					kredMatrixField[i][j].setEditable(false);
				} else {
					kredMatrixField[i][j] = new DecimalField(kredMatrix.getElement(i, j), 7, formatNumber());
					ToolTipManager.sharedInstance().setInitialDelay(0);
					ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
					kredMatrixField[i][j].setToolTipText("<HTML>" + toolTips[i][j] + "</HTML>");
					kredMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
					kredMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					kredMatrixField[i][j].setEditable(false);
				}
			}
		}
		
		MatrixPanel kredMatrixDlg = new MatrixPanel(kredMatrixField);
		HypothesisPanel f = new HypothesisPanel(kredMatrixDlg, "Kred", "=");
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
}
