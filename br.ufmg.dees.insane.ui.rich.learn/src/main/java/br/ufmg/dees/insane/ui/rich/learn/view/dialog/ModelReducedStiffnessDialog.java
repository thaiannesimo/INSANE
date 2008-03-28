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
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * ModelReducedStiffnessDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ModelReducedStiffnessDialog {

	private InternalInterfaceLearn parent;
	private TabbedDialog dlg = new TabbedDialog();
	private ResourceBundle bundle;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelReducedStiffnessDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	private void execute() {
		//Stiffness Matrix
		IMatrix kredMatrix = null;
		try {
			kredMatrix = parent.getLearnModel().getAssembler().getCuu(); 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		DecimalField[][] kredMatrixField = new DecimalField[kredMatrix.getNumRow()][kredMatrix.getNumCol()];
		for (int i = 0; i < kredMatrix.getNumRow(); i++) {
			for (int j = 0; j < kredMatrix.getNumCol(); j++) {
				kredMatrixField[i][j] = new DecimalField(kredMatrix.getElement(i, j), 7, formatNumber());
				kredMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kredMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kredMatrixField[i][j].setEditable(false);
			}
		}
		
		MatrixPanel kredMatrixDlg = new MatrixPanel(kredMatrixField);
		HypothesisPanel f = new HypothesisPanel(kredMatrixDlg, "Kred", "=");
		dlg.addTab(bundle.getString("uiMsgModel"), f);
	}
	
	/**
	 * The method that shows the dialog.
	 */
	public void showDialog() {
		dlg.showDialog(parent, bundle.getString("uiModelReducedStiffnessDialog"));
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
}
