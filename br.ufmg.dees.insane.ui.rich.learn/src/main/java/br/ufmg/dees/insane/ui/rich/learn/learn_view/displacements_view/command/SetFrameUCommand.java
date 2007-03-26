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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.displacements_view.command;

import java.awt.Component;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.Controller;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.TabbedDialog;
import br.ufmg.dees.insane.util.IMatrix;


/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class SetFrameUCommand implements Command, Cloneable{
	private LearnInterface parent;
	private Controller controller;
	
//*****************************************************************************
	
	/** Creates new SetElmAttributesCommand */
	public SetFrameUCommand(JFrame parent) {
		this.parent = (LearnInterface)parent;
		controller = this.parent.getView().getController();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
		IMatrix N;
		
		NewMatrixViewTableDialog dlg;
		NewMatrixViewTableDialog dlg1;
		NewMatrixViewTableDialog dlg2;
		TabbedDialog dialog = new TabbedDialog();
		
		
		//Number Format
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000E00");

		ArrayList elms = controller.getSelection();
		//ArrayList elms = fmodel.getElementsList();
		if ( elms.size() < 1 ) {
			controller.selectAll();
			elms = controller.getSelection();
		}
		
		if (elms.size() == 0) {
			parent.addOutputText("There is no elements in model.");
			return;
		}
		
		
		String parts;
		double x;
		
		
		ListIterator sels = elms.listIterator();
		while(sels.hasNext()) {
		FrameElement elm = (FrameElement)sels.next();
		
		AnalysisModel anl = elm.getAnalysisModel();
		
		if ( elms.size() > 0 ) {
			
			try {
				parts = JOptionPane.showInputDialog("Enter the distance X for the Frame Element "+elm.getLabel()+":");
				x = Double.parseDouble(parts);
			} catch (Exception e) {
				x = 0;
			}
			
						
				double l = elm.getLength();
				
				if (x>l){
					JOptionPane.showMessageDialog(parent,
						"The value of the distance A, can't be higher than the lenght of the element.",
						"Error", JOptionPane.ERROR_MESSAGE);
	
				}
				
				if (x<0){
					JOptionPane.showMessageDialog(parent,
						"The value of the distance A, can't be negative.",
						"Error", JOptionPane.ERROR_MESSAGE);
	
				}
				
				if (x>=0 && x<=l){
					
					
					N = anl.mountMatrixN(elm.getShape().getShapeFunction(elm, x), elm.getShape().getDerivedShapeFunction(elm, x));
					
			        CmdButton[][] nMatrix = new CmdButton[N.getNumRow()][N.getNumCol()];
					for(int i =0; i< N.getNumRow(); i++)
						for(int j=0; j<N.getNumCol(); j++)
							nMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(N.getElement(i,j))));
					
					String[] colNames = new String[N.getNumCol()];
					for(int m=0; m<N.getNumCol(); m++){
					    colNames[m] = "   ";
					    
					}
					
					CmdButton[][] displacements = new CmdButton[N.getNumCol()][1];
					IMatrix D = new IMatrix(N.getNumCol(), 1);
					ArrayList no = elm.getIncidence();
					ListIterator selNodes = no.listIterator();
					int cont =0;
					while(selNodes.hasNext()){
					    Node node = (Node)selNodes.next();
								for (int k=0; k<6; k++) {
									if (anl.getValidEquation(k)) {
										displacements[cont][0]=  new CmdButton(String.valueOf(fmt.format(node.getDisplacement(k))));
										D.setElement(cont, 0, node.getDisplacement(k));
										cont++;
									}
								}
					}
					IMatrix t = anl.transformationMatrix(elm);
					t.mul(D);
					
					for(int i =0; i< t.getNumRow(); i++)
						for(int j=0; j<t.getNumCol(); j++)
							displacements[i][j]=  new CmdButton(String.valueOf(fmt.format(t.getElement(i,j))));
					
					IMatrix N1 = anl.mountMatrixN(elm.getShape().getShapeFunction(elm, x), elm.getShape().getDerivedShapeFunction(elm, x));
					
				
					N1.mul(t);
					
					CmdButton[][] u = new CmdButton[N1.getNumRow()][N1.getNumCol()];
					for(int i =0; i< N1.getNumRow(); i++){
						for(int j=0; j<N1.getNumCol(); j++){
							u[i][j]=  new CmdButton(String.valueOf(fmt.format(N1.getElement(i,j))));
						}
					}	
							
					
				dlg = new NewMatrixViewTableDialog("Shape Matrix", N.getNumRow(), N.getNumCol(), nMatrix );
				dlg1 = new NewMatrixViewTableDialog("Displacements",t.getNumRow(), t.getNumCol(),displacements);
				dlg2 = new NewMatrixViewTableDialog("U", N1.getNumRow(), N1.getNumCol(),u);
					
				HypothesisPanel f = new HypothesisPanel(1,1,1,dlg,"N * ",dlg1,"d  ",dlg2,"U = ");
				dialog.addTab(elm.getLabel(), (Component)f);
					
	
				}
				
			}
			
		}
		
		JFrame frame = new JFrame();
		
		dialog.showDialog(frame, " U = N * d  ");
		
		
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
	public Object clone() {
		return null;
	}
	
//*****************************************************************************


}

