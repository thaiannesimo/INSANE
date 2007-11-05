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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;

/**
* @author Fern�ndez, Luiz
* @since September 2007
*/

public class DMatrixDialog {
	
	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private ResourceBundle bundle;
	
	public DMatrixDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}
		
	private void execute() {
		ListIterator<Vertex> it = ((LearnController)parent.getView().getController()).getPoints().listIterator();
		ArrayList<Element> elmList = new ArrayList<Element>();
		while (it.hasNext()){
			Vertex point = it.next();
			ArrayList<Element> containsElements = ((LearnController)parent.getView().getController()).containsElements(point.getCoords());
			for (int i = 0; i < containsElements.size(); i++) {
				if (!elmList.contains(containsElements.get(i))) {
					elmList.add(containsElements.get(i));
				}
			}
		}

		ListIterator<Element> elmIt = elmList.listIterator();
		while(elmIt.hasNext()){
			Element elm = elmIt.next();
			IMatrix D = elm.getAnalysisModel().getDualInternalVariableOperator(elm.getDegenerations().get(0).getMaterial().getPs());

			DecimalField[][] dMatrixFiedl = new DecimalField[D.getNumRow()][D.getNumCol()];
			for(int i =0; i< D.getNumRow(); i++){
				for(int j=0; j<D.getNumCol(); j++){
					dMatrixFiedl[i][j] = new DecimalField(D.getElement(i,j), 7, formatNumber());
					dMatrixFiedl[i][j].setBorder(BorderFactory.createEmptyBorder());
					dMatrixFiedl[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					dMatrixFiedl[i][j].setEditable(false);	
				}
			}

			MatrixPanel DMatrixDlg = new MatrixPanel(dMatrixFiedl);
			HypothesisPanel f = new HypothesisPanel(DMatrixDlg, "D", "=");
			dialog.addTab(bundle.getString("uiMsgElement")+" "+elm.getLabel(), f);
		}
	}
    
	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
	
    public void showDialog(){
    	dialog.showDialog(parent, bundle.getString("uiDMatrixDialog"));
    }
    
	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
}
