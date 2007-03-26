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

import br.ufmg.dees.insane.draw.GaussPointDraw;
import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.element.ParametricElement;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.model.disc.integrationpoint.IntegrationPoint;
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

public class SetStressCommand implements Command, Cloneable{
	private LearnInterface parent;
	private Controller controller;
	private FemModel fmodel;
	
//*****************************************************************************
	
	/** Creates new SetElmAttributesCommand */
	public SetStressCommand(JFrame parent) {
		this.parent = (LearnInterface)parent;
		controller = this.parent.getView().getController();
		fmodel = this.parent.getModel();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
ArrayList gPoints = controller.getSelection();
		
		if (gPoints.size() == 0) {
			parent.addOutputText("There is no gauss point in model.");
			return;
		}
	
		fmodel = parent.getView().getController().getModel();
		AnalysisModel anl = fmodel.getGlobalAnalysisModel();
		IMatrix Delm;
		NewMatrixViewTableDialog dlg;
		NewMatrixViewTableDialog dlg1;
		NewMatrixViewTableDialog dlg2;
		
		//MatrixViewTableDialog dlg = new MatrixViewTableDialog("D Matrix", anl.getNumberOfActiveStress());
		//MatrixViewTableDialog dlg1 = new MatrixViewTableDialog("Strain",anl.getNumberOfActiveStrains());
		//MatrixViewTableDialog dlg2 = new MatrixViewTableDialog("T", anl.getNumberOfActiveStress());
		
        //Number Format
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        
        ArrayList sel = this.parent.getView().getController().getSelection();
		ListIterator selLI = sel.listIterator();
		TabbedDialog dialog = new TabbedDialog();
		while(selLI.hasNext()){
		    GaussPointDraw ipd = (GaussPointDraw)selLI.next();
			IntegrationPoint ip = (IntegrationPoint)ipd.getRepresents();
			ParametricElement pelm = (ParametricElement)ipd.getOwner();
			Delm = fmodel.getGlobalAnalysisModel().mountDMatrix(pelm.getMaterial().getPs().toDoubleArray());
			
			String[] colNamesD = new String[Delm.getNumCol()];
			for(int l=0; l<Delm.getNumCol(); l++){
				colNamesD[l] = " ";
			}
			CmdButton[][] dMatrix = new CmdButton[Delm.getNumRow()][Delm.getNumCol()];
			for(int i =0; i< Delm.getNumRow(); i++)
				for(int j=0; j<Delm.getNumCol(); j++)
					dMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(Delm.getElement(i,j))));
			
			IMatrix B = pelm.getBMatrix(ip);
			
			CmdButton[][] bMatrix = new CmdButton[B.getNumRow()][B.getNumCol()];
			for(int i =0; i< B.getNumRow(); i++)
				for(int j=0; j<B.getNumCol(); j++)
					bMatrix[i][j]=  new CmdButton(String.valueOf(fmt.format(B.getElement(i,j))));
			
			CmdButton[][] displacements = new CmdButton[B.getNumCol()][1];
			IMatrix D = new IMatrix(B.getNumCol(), 1);
			ArrayList no = pelm.getIncidence();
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
			
			
			String[] colNames = new String[B.getNumCol()];
			for(int l=0; l<B.getNumCol(); l++){
			    colNames[l] = " ";
			    
			}
			String[] colNames1 = new String[1];
			    colNames1[0] = " ";
			    
			
			B.mul(D);
			
			IMatrix E = new IMatrix(B.getNumRow(),B.getNumRow());
			for(int i =0; i< B.getNumRow(); i++)
				for(int j=0; j<B.getNumCol(); j++)
					E.setElement(i,j,B.getElement(i,j));
			
			Delm.mul(E);
			
			CmdButton[][] e = new CmdButton[B.getNumRow()][B.getNumCol()];
			for(int i =0; i< B.getNumRow(); i++)
				for(int j=0; j<B.getNumCol(); j++)
					e[i][j]=  new CmdButton(String.valueOf(fmt.format(B.getElement(i,j))));
			
			
			CmdButton[][] t = new CmdButton[Delm.getNumRow()][Delm.getNumCol()];
			for(int i =0; i< Delm.getNumRow(); i++)
				for(int j=0; j<Delm.getNumCol(); j++)
					t[i][j]=  new CmdButton(String.valueOf(fmt.format(Delm.getElement(i,j))));
			
			dlg = new NewMatrixViewTableDialog("D Matrix", anl.getNumberOfActiveStress(),dMatrix[0].length, dMatrix );
			dlg1 = new NewMatrixViewTableDialog("Strain",anl.getNumberOfActiveStrains(), 1,e);
			dlg2 = new NewMatrixViewTableDialog("T", anl.getNumberOfActiveStress(),1, t);
			
			//dlg.addOutputTable(pelm.getLabel()+"->"+ip.getLabel(),colNamesD,dMatrix);
			//dlg1.addOutputTable(pelm.getLabel()+"->"+ip.getLabel(), colNames1,e);
			//dlg2.addOutputTable(pelm.getLabel()+"->"+ip.getLabel(), colNames1,t);
			
			StressHypothesisPanel f = new StressHypothesisPanel(2,7,1,dlg,"D * ",dlg1,"E  ",dlg2,"T = ");
			dialog.addTab(pelm.getLabel()+"->"+ip.getLabel(), (Component)f);
			
		}
   
		//int retva = dlg.showDialog();
		//int retval = dlg1.showDialog();
		//int retval2 = dlg2.showDialog();
		
		//int par = 1;
		//String  e= "T = ";
		//String b=  "D * ";	
		//String d= "E  ";
		//ModelFrame f = new ModelFrame(par,dlg,b,dlg1,d,dlg2,e);
		//f.show();
		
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

