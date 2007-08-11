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
import java.util.ArrayList;
import java.util.ListIterator;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import PROVISORIO.TabbedDialog;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class UDialog{
	private InternalInterfaceLearn parent;
	TabbedDialog dialog = new TabbedDialog();
	private int ngdl = 0;
	
//*****************************************************************************
	
	/** Creates new SetElmAttributesCommand */
	public UDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		ngdl = (parent.getAssembler().getModel().getNodesList().get(0)).getNumberOfDegreesOfFreedom();
		execute();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
		NewMatrixViewTableDialog shapeMatrixDlg;
		NewMatrixViewTableDialog displacementsDlg;
		NewMatrixViewTableDialog UDlg;
		
        // dialogo N
		ArrayList<Element> sel = ((LearnController)parent.getView().getController()).getElementsSelection();
		ListIterator<Element> selLI = sel.listIterator();
		while(selLI.hasNext()){
			IMatrix N;
			Element elm = selLI.next();
			ArrayList<Degeneration> ip = elm.getDegenerations();
			ListIterator<Degeneration> ipLI = ip.listIterator();
			
			String[] colNames = new String[ngdl*elm.getIncidence().size()];
			int count = 0;
			for(int l=0; l<elm.getIncidence().size(); l++){
				for(int i = 0;i<ngdl;i++){
				    colNames[count] = ((Node)elm.getIncidence().get(l)).getLabel();
				    count++;
				}
			}
			
			String[] lineNames = new String[1];
			for(int c=0; c<1; c++)
				lineNames[c] = " ";	
			
			while (ipLI.hasNext()){
				Degeneration deg = ipLI.next();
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
			
				CmdButton[][] displacements = new CmdButton[N.getNumCol()][1];
				IMatrix D = new IMatrix(N.getNumCol(), 1);
				ArrayList<ElementNode> no = elm.getIncidence();
				ListIterator<ElementNode> selNodes = no.listIterator();
				int cont =0;
				while(selNodes.hasNext()){
				    Node node = selNodes.next();
					for (int k=0; k<ngdl; k++) {
							displacements[cont][0]=  new CmdButton(String.valueOf(formatNumber(node.getNodeValues(Node.STATE_VARIABLE).getIntPointValue(k))));
							D.setElement(cont, 0, node.getNodeValues(Node.STATE_VARIABLE).getIntPointValue(k));
							cont++;
					}
				}
				
				//U
				N.mul(D);
				
				CmdButton[][] u = new CmdButton[N.getNumRow()][N.getNumCol()];
				for(int i =0; i< N.getNumRow(); i++){
					for(int j=0; j<N.getNumCol(); j++){
						u[i][j]=  new CmdButton(String.valueOf(formatNumber(N.getElement(i,j))));
					}
				}
					
				shapeMatrixDlg = new NewMatrixViewTableDialog("Shape Matrix", ngdl, nMatrix[0].length, nMatrix );
				displacementsDlg = new NewMatrixViewTableDialog("Displacements",displacements.length, 1,displacements);
				UDlg = new NewMatrixViewTableDialog("U", ngdl, 1,u);
					
				HypothesisPanel f = new HypothesisPanel(2,7,1,shapeMatrixDlg,"N * ",displacementsDlg,"d  ",UDlg,"U = ");
				dialog.addTab(elm.getLabel()+"->"+deg.getLabel(), f);
			}
		}
    }
	
	
//*****************************************************************************
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
//*****************************************************************************
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
//*****************************************************************************
	
	/** Clone method. */
	@Override
	public Object clone() {
		return null;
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
	
	public void showDialog(){
    	dialog.showDialog(parent, " U = N * d  ");
    }
	
//*****************************************************************************


}

