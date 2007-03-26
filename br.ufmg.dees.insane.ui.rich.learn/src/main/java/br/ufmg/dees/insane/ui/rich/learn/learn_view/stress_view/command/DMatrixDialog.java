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

package br.ufmg.dees.insane.ui.rich.learn.learn_view.stress_view.command;


import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.draw.GaussPointDraw;
import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.element.ParametricElement;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.MatrixViewTableDialog;
import br.ufmg.dees.insane.util.IMatrix;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class DMatrixDialog {
	
	private static final long serialVersionUID = 1L;
	private LearnInterface parent;
	private FemModel fmodel;
	private MatrixViewTableDialog dlg;
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * 
	 */
	public DMatrixDialog(LearnInterface parent) {
		this.parent = parent;
		fmodel = parent.getView().getController().getModel();
		AnalysisModel anl = fmodel.getGlobalAnalysisModel();
		IMatrix D;
		dlg = new MatrixViewTableDialog("D Matrix", anl.getNumberOfActiveStress());
		
        //Number Format
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
		
        ArrayList sel = this.parent.getView().getController().getSelection();
		ListIterator selLI = sel.listIterator();
		while(selLI.hasNext()){
		    GaussPointDraw ipd = (GaussPointDraw)selLI.next();
			ParametricElement pelm = (ParametricElement)ipd.getOwner();
			D = fmodel.getGlobalAnalysisModel().mountDMatrix(pelm.getMaterial().getPs().toDoubleArray());
			
			CmdButton[][] dMatrix = new CmdButton[D.getNumRow()][D.getNumCol()];
			for(int i =0; i< D.getNumRow(); i++)
				for(int j=0; j<D.getNumCol(); j++)
					dMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(D.getElement(i,j))));
			
			String[] colNames = new String[D.getNumCol()];
			for(int l=0; l<D.getNumCol(); l++){
			    colNames[l] = " ";
			    
			}
			
			dlg.addOutputTable(pelm.getLabel(),colNames,dMatrix);
		}
    }
		
    public int showDialog(){
    	return this.dlg.showDialog();
    }

}
