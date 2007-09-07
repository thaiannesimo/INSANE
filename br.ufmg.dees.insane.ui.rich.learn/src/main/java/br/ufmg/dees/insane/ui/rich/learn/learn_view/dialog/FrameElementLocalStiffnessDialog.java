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
import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class FrameElementLocalStiffnessDialog {
	
	private static final long serialVersionUID = 1L;
	private InternalInterfaceLearn parent;
	TabbedDialog dlg = new TabbedDialog();
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * 
	 */
	public FrameElementLocalStiffnessDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		execute();
	}
	
	private void execute() throws DialogException {

		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
		
		//Stiffness Matrix
		IMatrix kLocalMatrix = ((FrameElmAnalysis)elm.getAnalysisModel()).getLocalStiffnessMatrix(((FrameElement)elm).getPropertiesArray());
		
		DecimalField[][] kLocalMatrixField = new DecimalField[kLocalMatrix.getNumRow()][kLocalMatrix.getNumCol()];
		for(int i =0; i< kLocalMatrix.getNumRow(); i++){
			for(int j=0; j< kLocalMatrix.getNumCol(); j++){
				kLocalMatrixField[i][j] = new DecimalField(kLocalMatrix.getElement(i,j), 7, formatNumber());
				kLocalMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kLocalMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kLocalMatrixField[i][j].setEditable(false);
			}
		}
		
		NewMatrixViewTableDialog kMatrixDlg = new NewMatrixViewTableDialog("k", kLocalMatrixField);
		HypothesisPanel f = new HypothesisPanel(kMatrixDlg, "k", "=");
		dlg.addTab(elm.getLabel(), f);
    }
	
    public int showDialog(){
    	return dlg.showDialog(parent, "Element Local Stiffness");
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
