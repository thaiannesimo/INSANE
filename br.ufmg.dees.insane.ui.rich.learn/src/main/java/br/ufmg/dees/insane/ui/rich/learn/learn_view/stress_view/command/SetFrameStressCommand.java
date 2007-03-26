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

import java.awt.Component;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.Controller;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.TabbedDialog;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.displacements_view.command.HypothesisPanel;
import br.ufmg.dees.insane.util.IMatrix;


/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class SetFrameStressCommand implements Command, Cloneable{
	private LearnInterface parent;
	private Controller controller;
	private FemModel fmodel;
	
//*****************************************************************************
	
	/** Creates new SetElmAttributesCommand */
	public SetFrameStressCommand(JFrame parent) {
		this.parent = (LearnInterface)parent;
		controller = this.parent.getView().getController();
		fmodel = this.parent.getModel();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
		NewMatrixViewTableDialog dlg;
		NewMatrixViewTableDialog dlg1;
		NewMatrixViewTableDialog dlg2;
		
		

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
		
		AnalysisModel anl = fmodel.getGlobalAnalysisModel();
		
		String parts;
		double x;
		TabbedDialog dialog = new TabbedDialog();
		
		ListIterator sels = elms.listIterator();
		while(sels.hasNext()) {
		FrameElement elm = (FrameElement)sels.next();
	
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
						"The value of the distance X, can't be higher than the lenght of the element.",
						"Error", JOptionPane.ERROR_MESSAGE);
	
				}
				
				if (x<0){
					JOptionPane.showMessageDialog(parent,
						"The value of the distance X, can't be negative.",
						"Error", JOptionPane.ERROR_MESSAGE);
	
				}
				
				if (x>=0 && x<=l){
					
					IMatrix Delm = elm.getAnalysisModel().mountDMatrix(elm.getMaterial().getPs().toDoubleArray(), elm.getCrossSection());
								
					IMatrix B = anl.mountBMatrix(elm.getShape().getDerivedShapeFunction(elm, x));
					
//					Number Format
					DecimalFormat fmt = new DecimalFormat();
			        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			        fsym.setDecimalSeparator('.');
			        fmt.setDecimalFormatSymbols(fsym);
			        fmt.applyPattern("0.000E00");
			        
			        CmdButton[][] dMatrix = new CmdButton[Delm.getNumRow()][Delm.getNumCol()];
					for(int i =0; i< Delm.getNumRow(); i++)
						for(int j=0; j<Delm.getNumCol(); j++)
							dMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(Delm.getElement(i,j))));
			        
			        CmdButton[][] bMatrix = new CmdButton[B.getNumRow()][B.getNumCol()];
					for(int i =0; i< B.getNumRow(); i++)
						for(int j=0; j<B.getNumCol(); j++)
							bMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(B.getElement(i,j))));
					
					
					CmdButton[][] displacements = new CmdButton[B.getNumCol()][1];
					IMatrix D = new IMatrix(B.getNumCol(), 1);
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
					
					
					IMatrix B1 = anl.mountBMatrix(elm.getShape().getDerivedShapeFunction(elm, x));
					
					B1.mul(t);
					
					//IMatrix E = new IMatrix(B1.getNumRow(),B1.getNumRow());
					//for(int i =0; i< B1.getNumRow(); i++)
						//for(int j=0; j<B1.getNumCol(); j++)
							//E.setElement(i,j,B1.getElement(i,j));
					
					
					IMatrix Delm1 = elm.getAnalysisModel().mountDMatrix(elm.getMaterial().getPs().toDoubleArray(), elm.getCrossSection());
					
					
					Delm1.mul(B1);
					
					CmdButton[][] e = new CmdButton[B1.getNumRow()][B1.getNumCol()];
					for(int i =0; i< B1.getNumRow(); i++)
						for(int j=0; j<B1.getNumCol(); j++)
							e[i][j]=  new CmdButton(String.valueOf(fmt.format(B1.getElement(i,j))));
					
					CmdButton[][] T = new CmdButton[Delm1.getNumRow()][Delm1.getNumCol()];
					for(int i =0; i< Delm1.getNumRow(); i++)
						for(int j=0; j<Delm1.getNumCol(); j++)
							T[i][j]=  new CmdButton(String.valueOf(fmt.format(Delm1.getElement(i,j))));
					
					dlg = new NewMatrixViewTableDialog("D Matrix", Delm.getNumRow(),Delm.getNumCol(), dMatrix );
					dlg1 = new NewMatrixViewTableDialog("E", B1.getNumRow(), B1.getNumCol(),e);
					dlg2 = new NewMatrixViewTableDialog("T", Delm1.getNumRow(),Delm1.getNumCol(), T);
					
					HypothesisPanel f = new HypothesisPanel(2,7,1,dlg,"D * ",dlg1,"E  ",dlg2,"T = ");
					dialog.addTab(elm.getLabel(), (Component)f);
					
	
				}
				
				
				
				
			}
			
		}	
		
		JFrame frame = new JFrame();
		dialog.showDialog(frame, " T = D * E  ");
		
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

