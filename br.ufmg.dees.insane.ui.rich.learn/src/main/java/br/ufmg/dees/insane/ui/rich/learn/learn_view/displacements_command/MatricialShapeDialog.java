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
	
	private static final long serialVersionUID = 1L;
	//private InternalInterfaceLearn parent;
	private FemModel fmodel;
	private MatrixViewTableDialog dlg;
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * 
	 */
	public MatricialShapeDialog(InternalInterfaceLearn parent) {
		//this.parent = parent;
		fmodel = (FemModel) parent.getAssembler().getModel();
		IMatrix N;
		int ngdl  = fmodel.getNodesList().get(0).getNumberOfDegreesOfFreedom();
		System.out.println("ngdl = "+ngdl);
		dlg = new MatrixViewTableDialog("Shape Matrix", ngdl);
		
        //Number Format
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
		
		ArrayList sel = ((LearnController) parent.getView().getController()).getGaussSelection();
		ListIterator selLI = sel.listIterator();
		while(selLI.hasNext()){
			GaussPointDraw draw = (GaussPointDraw) selLI.next();
			Degeneration ip = (Degeneration) draw.getRepresents();
			Element elm = (Element) draw.getOwner();
			double[] nc = ip.getRepresentation().getNaturalcoords().toDouble();
			IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			N = elm.getAnalysisModel().getGeometricOperator(shape);
		    
			CmdButton[][] nMatrix = new CmdButton[N.getNumRow()][N.getNumCol()];
			//double[][] nMatrix = new double[N.getNumRow()][N.getNumCol()];
			for(int i =0; i< N.getNumRow(); i++){
				for(int j=0; j<N.getNumCol(); j++){
					nMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(N.getElement(i,j))));
				}
			}
				
			System.out.println("nMatrix = "+nMatrix.length);
			String[] colNames = new String[N.getNumCol()];
			System.out.println("N.getNumCol = "+N.getNumCol());
			System.out.println("N.getNumRow = "+N.getNumRow());
			int count =0;
			for(int l=0; l<elm.getIncidence().size(); l++){
			    String node = ((Node)elm.getIncidence().get(l)).getLabel();
			    colNames[count] = node;
			    colNames[count+1] = node;
			    count+=2;
			    System.out.println("cont = "+count);
			}
			
			dlg.addOutputTable(elm.getLabel()+"->"+ip.getLabel(),colNames,nMatrix);
		}
    }
		
    public int showDialog(){
    	return this.dlg.showDialog();
    }

}
