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
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.MismatchedSizeException;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class ElementCompleteForcesDialog {
	
	private static final long serialVersionUID = 1L;
	private InternalInterfaceLearn parent;
	TabbedDialog dlg = new TabbedDialog();
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * @see gui.Interface
	 */
	public ElementCompleteForcesDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		execute();
	}
	
	private void execute() throws DialogException {
		
		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
		
		IVector fe = null;
		try {
			fe = elm.getE();
		} catch (MismatchedSizeException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		DecimalField[][] feField = new DecimalField[fe.getSize()][1];
		for (int i = 0; i < fe.getSize(); i++){
			feField[i][0] = new DecimalField(fe.getElement(i), 7, formatNumber());
			feField[i][0].setBorder(BorderFactory.createEmptyBorder());
			feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			feField[i][0].setEditable(false);
		}
		
		String[] colNames = new String[1];
		for(int k=0; k<1; k++)
			colNames[k] = "Forces";
		
		NewMatrixViewTableDialog feVector = new NewMatrixViewTableDialog("f", feField);
		
		HypothesisPanel f = new HypothesisPanel(feVector, "f", "=");
		
		dlg.addTab(elm.getLabel(), f);
    }
		
    public int showDialog(){
    	return dlg.showDialog(parent, "Element Complete Forces Vector");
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
