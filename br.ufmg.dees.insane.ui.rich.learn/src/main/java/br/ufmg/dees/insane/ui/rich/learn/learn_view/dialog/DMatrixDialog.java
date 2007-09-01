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

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class DMatrixDialog {
	
	private static final long serialVersionUID = 1L;
	private InternalInterfaceLearn parent;
	TabbedDialog dlg = new TabbedDialog();
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * 
	 */
	public DMatrixDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		execute();
	}
		
	/** Execute method. */
	public void execute() throws DialogException {
		
		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);

		IMatrix D = elm.getAnalysisModel().getDualInternalVariableOperator(elm.getDegenerations().get(0).getMaterial().getPs());
		
		DecimalField[][] dMatrix = new DecimalField[D.getNumRow()][D.getNumCol()];
		for(int i =0; i< D.getNumRow(); i++){
			for(int j=0; j<D.getNumCol(); j++){
				dMatrix[i][j] = new DecimalField(D.getElement(i,j), 7, formatNumber());
				dMatrix[i][j].setBorder(BorderFactory.createEmptyBorder());
				dMatrix[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				dMatrix[i][j].setEditable(false);	
			}
		}
		
		String[] colNames = new String[D.getNumCol()];
		for(int l=0; l<D.getNumCol(); l++){
		    colNames[l] = " ";
		}			
		
		NewMatrixViewTableDialog DMatrixDlg = new NewMatrixViewTableDialog("D", dMatrix);
		HypothesisPanel f = new HypothesisPanel(DMatrixDlg, "D", "=");
		dlg.addTab(elm.getLabel(), f);
	}
		
    public int showDialog(){
    	return dlg.showDialog(parent, "D Matrix");
    }
    
	//Number Format
	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
}
