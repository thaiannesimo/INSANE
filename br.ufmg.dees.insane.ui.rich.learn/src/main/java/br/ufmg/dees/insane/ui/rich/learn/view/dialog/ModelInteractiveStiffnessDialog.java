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

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.ToolTipManager;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * ModelCompleteStiffnessDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelInteractiveStiffnessDialog {

	private InternalInterfaceLearn parent;
	private TabbedDialog dlg = new TabbedDialog();
	private ResourceBundle bundle;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelInteractiveStiffnessDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	private void execute() {
		IMatrix kMatrix = new IMatrix(parent.getLearnModel().getFemModel().getNodesList().size() * parent.getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), parent.getLearnModel().getFemModel().getNodesList().size() * parent.getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		kMatrix.setZero();
		ArrayList<Integer> labelModel = parent.getLearnModel().getInteractiveData().getModelValues().getEquationsNumbers();
		String[][] toolTips = new String[parent.getLearnModel().getFemModel().getNodesList().size() * parent.getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()][parent.getLearnModel().getFemModel().getNodesList().size() * parent.getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()];
		for (int i = 0; i < toolTips.length; i++) {
			for (int j = 0; j < toolTips[0].length; j++) {
				toolTips[i][j] = "<B>" + bundle.getString("uiMsgEquation") + " [" + labelModel.get(i) + "] [" + labelModel.get(j) + "]" + "</B><BR>";
			}
		}
		ArrayList<Element> elementList = ((LearnController) parent.getView().getController()).getElementsSelection();
		for (int i = 0; i < elementList.size(); i++) {
			ArrayList<Integer> labelElm = parent.getLearnModel().getInteractiveData().getElementValues(elementList.get(i)).getEquationsNumbers();
			IMatrix kElmMatrix = null;
			try {
				kElmMatrix = elementList.get(i).getC(); 
				String color = getColor();
				for (int j = 0; j < kElmMatrix.getNumRow(); j++) {
					for (int k = 0; k < kElmMatrix.getNumCol(); k++) {
						int numRow = labelModel.indexOf(labelElm.get(j));
						int numCol = labelModel.indexOf(labelElm.get(k));
						kMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kMatrix.getElement(numRow, numCol));
						toolTips[numRow][numCol] += "<FONT COLOR=\"" + color + "\">" + bundle.getString("uiMsgElement") + elementList.get(i).getLabel() + " \u2192 " + kElmMatrix.getElement(j, k) + "</FONT>" + "<BR>";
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
				ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
				kMatrixField[i][j].setToolTipText("<HTML>" + toolTips[i][j] + "</HTML>");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}
		
		MatrixPanel kMatrixDlg = new MatrixPanel(kMatrixField);
		HypothesisPanel f = new HypothesisPanel(kMatrixDlg, "K", "=");
		dlg.addTab(bundle.getString("uiMsgModel"), f);
	}
	
	/**
	 * The method that shows the dialog.
	 */
	public void showDialog() {
		dlg.showDialog(parent, bundle.getString("uiModelCompleteStiffnessDialog"));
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
