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

package br.ufmg.dees.insane.ui.rich.learn.learn_view.displacements_command;


import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.draw.GaussPointDraw;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.MatrixViewTableDialog;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class MatricialShapeDialog {
	
	private InternalInterfaceLearn parent;
	private MatrixViewTableDialog dlg;
	private int ngdl;
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * 
	 */
	public MatricialShapeDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.ngdl  = ((Node) parent.getAssembler().getModel().getNodesList().get(0)).getNumberOfDegreesOfFreedom();
		this.dlg = new MatrixViewTableDialog("Shape Matrix", ngdl);
		init();
    }
	
	private void init(){
		IMatrix N;
		ArrayList sel = ((LearnController) parent.getView().getController()).getElementsSelection();
		ListIterator selLI = sel.listIterator();
		while(selLI.hasNext()){
			Element elm = (Element) selLI.next();
			ArrayList ip = elm.getDegenerations();
			ListIterator ipLI = ip.listIterator();
			
			String[] colNames = new String[ngdl*elm.getIncidence().size()];
			int count = 0;
			for(int l=0; l<elm.getIncidence().size(); l++){
				for(int i = 0;i<ngdl;i++){
				    colNames[count] = ((Node)elm.getIncidence().get(l)).getLabel();
				    count++;
				}
			}
			
			while (ipLI.hasNext()){
				Degeneration deg = (Degeneration) ipLI.next();
				double[] nc = deg.getRepresentation().getNaturalcoords().toDouble();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				N = elm.getAnalysisModel().getStateVariableOperator(elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix()), shape, elm.getCartesianNodalCoordsMatrix());
			    
				CmdButton[][] nMatrix = new CmdButton[N.getNumRow()][N.getNumCol()];
				//double[][] nMatrix = new double[N.getNumRow()][N.getNumCol()];
				for(int i =0; i< N.getNumRow(); i++){
					for(int j=0; j<N.getNumCol(); j++){
						nMatrix[i][j]=  new CmdButton(String.valueOf(formatNumber(N.getElement(i,j))));
					}
				}
				
				dlg.addOutputTable(elm.getLabel()+"->"+deg.getLabel(),colNames,nMatrix);
			}
			
		}
	}
	
	//Number Format
	private double formatNumber(double number){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        fmt.format(number);
        return number;
	}
	
    public int showDialog(){
    	return this.dlg.showDialog();
    }

}
