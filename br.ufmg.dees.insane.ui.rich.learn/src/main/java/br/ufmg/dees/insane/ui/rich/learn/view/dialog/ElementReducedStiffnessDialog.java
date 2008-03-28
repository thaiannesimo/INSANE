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
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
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
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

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

			nodsList = elm.getIncidence().listIterator();
			boolean[] restraints = new boolean[kMatrix.getNumCol()];
			cont = 0;
			while (nodsList.hasNext()) {
				Node node = nodsList.next();
				PointValues pv = node.getNodeValues(Node.RESTRAINTS);
				if (pv != null) {
					PointValues labels = node.getNodeValues(Node.DOF_LABELS);

					for (int j = 0; j < labels.getSize(); j++) {
						if (labels.getStringPointValue(j).equals("Dx") && pv.getBooleanPointValue(j)) {
							restraints[cont] = true;
						}
						if (labels.getStringPointValue(j).equals("Dy") && pv.getBooleanPointValue(j)) {
							restraints[cont] = true;
						}
						if (labels.getStringPointValue(j).equals("Dz") && pv.getBooleanPointValue(j)) {
							restraints[cont] = true;
						}
						if (labels.getStringPointValue(j).equals("Rx") && pv.getBooleanPointValue(j)) {
							restraints[cont] = true;
						}
						if (labels.getStringPointValue(j).equals("Ry") && pv.getBooleanPointValue(j)) {
							restraints[cont] = true;
						}
						if (labels.getStringPointValue(j).equals("Rz") && pv.getBooleanPointValue(j)) {
							restraints[cont] = true;
						}
						cont++;
					}
				} else {
					cont += node.getNodeValues(Node.DOF_LABELS).getSize();
				}
			}

			JTextField[][] kMatrixField = new JTextField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i <  kMatrix.getNumRow(); i++) {
				for (int j = 0; j < kMatrix.getNumCol(); j++) {
					if (restraints[i] || restraints[j]) {
						kMatrixField[i][j] = new JTextField("-");
						kMatrixField[i][j].setColumns(7);
						kMatrixField[i][j].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "][" + label[j] + "] " + bundle.getString("uiMsgOfTheElement") + " " + bundle.getString("uiMsgElement") + " " + elm.getLabel() + " " + bundle.getString("uiMsgStiffnessMatrix"));
						kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
						kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						kMatrixField[i][j].setEditable(false);
					} else {
						kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
						kMatrixField[i][j].setToolTipText(bundle.getString("uiMsgEquation") + " [" + label[i] + "][" + label[j] + "] " + bundle.getString("uiMsgOfTheElement") + " " + bundle.getString("uiMsgElement") + " " + elm.getLabel() + " " + bundle.getString("uiMsgStiffnessMatrix"));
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
