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
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.MismatchedSizeException;

/**
 * ModelCompleteForcesDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ModelCompleteForcesDialog {
	
	private InternalInterfaceLearn parent;
	private TabbedDialog dlg = new TabbedDialog();
	private ResourceBundle bundle;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelCompleteForcesDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	private void execute() {
		IVector fe = null;
		try {
			fe = parent.getLearnModel().getAssembler().getN(); 
			fe.add(parent.getLearnModel().getAssembler().getE()); 
		} catch (MismatchedSizeException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		DecimalField[][] feField = new DecimalField[fe.getSize()][1];
		for (int i = 0; i < fe.getSize(); i++) {
			feField[i][0] = new DecimalField(fe.getElement(i), 7, formatNumber());
			feField[i][0].setBorder(BorderFactory.createEmptyBorder());
			feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			feField[i][0].setEditable(false);
		}
		
		MatrixPanel feVector = new MatrixPanel(feField);
		HypothesisPanel f = new HypothesisPanel(feVector, "f", "=");
		dlg.addTab(bundle.getString("uiMsgModel"), f);
    }
		
	/**
	 * The method that shows the dialog.
	 */
    public void showDialog() {
    	dlg.showDialog(parent, bundle.getString("uiModelCompleteForcesDialog"));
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
