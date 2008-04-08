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
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * ElementReducedStiffnessDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementReducedStiffnessDialog {
	
	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private ResourceBundle bundle;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementReducedStiffnessDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	private void execute() {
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

			ArrayList<Integer> label = parent.getLearnModel().getInteractiveData().getElementValues(elm).getEquationsNumbers();

			ArrayList<Boolean> restraints = parent.getLearnModel().getInteractiveData().getElementValues(elm).getRestraints();

			JTextField[][] kMatrixField = new JTextField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i <  kMatrix.getNumRow(); i++) {
				for (int j = 0; j < kMatrix.getNumCol(); j++) {
					if (restraints.get(i) || restraints.get(j)) {
						kMatrixField[i][j] = new JTextField("-");
						kMatrixField[i][j].setColumns(7);
						kMatrixField[i][j].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label.get(i) + "][" + label.get(j) + "] " + bundle.getString("uiMsgOfTheElement") + " " + bundle.getString("uiMsgElement") + " " + elm.getLabel() + " " + bundle.getString("uiMsgStiffnessMatrix"));
						kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
						kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						kMatrixField[i][j].setEditable(false);
					} else {
						kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
						kMatrixField[i][j].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label.get(i) + "][" + label.get(j) + "] " + bundle.getString("uiMsgOfTheElement") + " " + bundle.getString("uiMsgElement") + " " + elm.getLabel() + " " + bundle.getString("uiMsgStiffnessMatrix"));
						kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
						kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						kMatrixField[i][j].setEditable(false);
					}
				}
			}

			MatrixPanel kRedMatrixDlg = new MatrixPanel(kMatrixField);
			HypothesisPanel f = new HypothesisPanel(kRedMatrixDlg, "k red", "=");
			dialog.addTab(bundle.getString("uiMsgElement") + " " + elm.getLabel(), f);
		}
	}
		
	/**
	 * The method that shows the dialog.
	 */
    public void showDialog() {
    	dialog.showDialog(parent, bundle.getString("uiElementReducedStiffnessDialog"));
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
	 * The method that return the number of tabs in the dialog.
	 * @return The number of tabs in the dialog.
	 */
	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
}
