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

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.Controller;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.CmdButton;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.DrawingArea;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.MatrixViewTableDialog;
import br.ufmg.dees.insane.util.IMatrix;


/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class SetFrameMatricialShapeCommand implements Command, Cloneable{
	private LearnInterface parent;
	private Controller controller;
	private DrawingArea da;
	private FemModel fmodel;
	
//*****************************************************************************
	
	/** Creates new SetElmAttributesCommand */
	public SetFrameMatricialShapeCommand(JFrame parent) {
		this.parent = (LearnInterface)parent;
		controller = this.parent.getView().getController();
		da = this.parent.getView().getDrawingArea();
		fmodel = this.parent.getModel();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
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
						"The value of the distance A, can't be higher than the lenght of the element.",
						"Error", JOptionPane.ERROR_MESSAGE);
	
				}
				
				if (x<0){
					JOptionPane.showMessageDialog(parent,
						"The value of the distance A, can't be negative.",
						"Error", JOptionPane.ERROR_MESSAGE);
	
				}
				
				if (x>=0 && x<=l){
					
					IMatrix N = anl.mountMatrixN(elm.getShape().getShapeFunction(elm, x), elm.getShape().getDerivedShapeFunction(elm, x));
					
//					Number Format
					DecimalFormat fmt = new DecimalFormat();
			        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			        fsym.setDecimalSeparator('.');
			        fmt.setDecimalFormatSymbols(fsym);
			        fmt.applyPattern("0.000E00");
			        
			        CmdButton[][] nMatrix = new CmdButton[N.getNumRow()][N.getNumCol()];
					for(int i =0; i< N.getNumRow(); i++)
						for(int j=0; j<N.getNumCol(); j++)
							nMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(N.getElement(i,j))));
					
					String[] colNames = new String[N.getNumCol()];
					for(int m=0; m<N.getNumCol(); m++){
					    colNames[m] = "   ";
					    
					}
					MatrixViewTableDialog dlg = new MatrixViewTableDialog("Shape Matrix", N.getNumRow());
					
					dlg.addOutputTable(elm.getLabel(),colNames,nMatrix);
					
					
			        dlg.showDialog();
					controller.unSelectAll();
					da.repaint();
	
				}
				
				
				
				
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
	public Object clone() {
		return null;
	}
	
//*****************************************************************************


}

