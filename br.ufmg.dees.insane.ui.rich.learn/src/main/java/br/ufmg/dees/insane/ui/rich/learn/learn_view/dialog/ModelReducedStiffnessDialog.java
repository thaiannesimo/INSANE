/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;

/**
* @author Fernández, Luiz
* @since September 2007
*/

public class ModelReducedStiffnessDialog {

	private InternalInterfaceLearn parent;
	private TabbedDialog dlg = new TabbedDialog();
	private ResourceBundle bundle;
	
	public ModelReducedStiffnessDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}
	
	private void execute() {
		//Stiffness Matrix
		IMatrix kredMatrix = null;
		try {
			kredMatrix = parent.getAssembler().getCuu(); 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		DecimalField[][] kredMatrixField = new DecimalField[kredMatrix.getNumRow()][kredMatrix.getNumCol()];
		for(int i =0; i< kredMatrix.getNumRow(); i++){
			for(int j=0; j< kredMatrix.getNumCol(); j++){
				kredMatrixField[i][j] = new DecimalField(kredMatrix.getElement(i,j), 7, formatNumber());
				kredMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kredMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kredMatrixField[i][j].setEditable(false);
			}
		}
		
		MatrixPanel kredMatrixDlg = new MatrixPanel(kredMatrixField);
		HypothesisPanel f = new HypothesisPanel(kredMatrixDlg, "Kred", "=");
		dlg.addTab(bundle.getString("uiMsgModel"), f);
	}
	
	public void showDialog(){
		dlg.showDialog(parent, bundle.getString("uiModelReducedStiffnessDialog"));
    }
	
	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
}
