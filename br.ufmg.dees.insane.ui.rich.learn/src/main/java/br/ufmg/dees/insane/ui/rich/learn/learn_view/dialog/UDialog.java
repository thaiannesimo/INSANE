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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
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
	private IMatrix D;
	TabbedDialog dialog = new TabbedDialog();
	
//*****************************************************************************
	
	/** Creates new SetElmAttributesCommand */
	public UDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.D = new IMatrix(parent.getAssembler().getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()*parent.getAssembler().getModel().getElementsList().get(0).getIncidence().size(), 1);
		D.setZero();
		execute();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
		dialog.removeAllTabs();
		
		NewMatrixViewTableDialog shapeMatrixDlg;
		NewMatrixViewTableDialog displacementsDlg;
		NewMatrixViewTableDialog UDlg;
		
        
		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
		IMatrix N;
		ArrayList<Degeneration> ip = elm.getDegenerations();
		ListIterator<Degeneration> ipLI = ip.listIterator();
		
		while (ipLI.hasNext()){
			//dialog N
			Degeneration deg = ipLI.next();
			double[] nc = deg.getRepresentation().getNaturalcoords().toDouble();
			IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			N = elm.getAnalysisModel().getStateVariableOperator(elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix()), shape, elm.getCartesianNodalCoordsMatrix());
		    
			DecimalField[][] nMatrix = new DecimalField[N.getNumRow()][N.getNumCol()];
			for(int i =0; i< N.getNumRow(); i++){
				for(int j=0; j<N.getNumCol(); j++){
					nMatrix[i][j] = new DecimalField(N.getElement(i,j), 7, formatNumber());
					nMatrix[i][j].setBorder(BorderFactory.createEmptyBorder());
					nMatrix[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					nMatrix[i][j].setEditable(false);
				}
			}
		
			//D
			final DecimalField[][] displacements = new DecimalField[D.getNumRow()][D.getNumCol()];
			for (int k=0; k<displacements.length; k++) {
				displacements[k][0] = new DecimalField(D.getElement(k, 0), 7, formatNumber());
				displacements[k][0].setBorder(BorderFactory.createEmptyBorder());
				displacements[k][0].setHorizontalAlignment(SwingConstants.CENTER);
				displacements[k][0].setEditable(true);
				displacements[k][0].addActionListener(new ActionListener(){
					public void actionPerformed(ActionEvent event){
						setD(displacements);
						execute();
					}
				});
			}
			
			//U
			N.mul(D);
			
			DecimalField[][] u = new DecimalField[N.getNumRow()][N.getNumCol()];
			for(int i =0; i< N.getNumRow(); i++){
				for(int j=0; j<N.getNumCol(); j++){
					u[i][j] = new DecimalField(N.getElement(i,j), 7, formatNumber());
					u[i][j].setBorder(BorderFactory.createEmptyBorder());
					u[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					u[i][j].setEditable(false);
				}
			}
				
			shapeMatrixDlg = new NewMatrixViewTableDialog("Shape Matrix", parent.getAssembler().getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), nMatrix[0].length, nMatrix );
			displacementsDlg = new NewMatrixViewTableDialog("Displacements",displacements.length, 1,displacements);
			UDlg = new NewMatrixViewTableDialog("U", parent.getAssembler().getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), 1,u);
			
			HypothesisPanel f = new HypothesisPanel(2,7,1,shapeMatrixDlg,"N * ",displacementsDlg,"d  ",UDlg,"U = ");
			dialog.addTab(elm.getLabel()+"->"+deg.getLabel(), f);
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
	
//*****************************************************************************
	
	//Number Format
	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
	
//*****************************************************************************
	
	public void showDialog(){
    	dialog.showDialog(parent, " U = N * d  ");
    }
	
//*****************************************************************************
	
	public void setD(DecimalField[][] displacements){
		for(int i = 0; i < displacements.length; i++){
			D.setElement(i, 0, displacements[i][0].getValue());
		}
	}
//*****************************************************************************


}

