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
package br.ufmg.dees.insane.ui.rich.full_old.command;

import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.disc.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.disc.analysismodel.AxiSymetricAnalysisM;
import br.ufmg.dees.insane.model.disc.analysismodel.Beam;
import br.ufmg.dees.insane.model.disc.analysismodel.Grid;
import br.ufmg.dees.insane.model.disc.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.model.disc.analysismodel.PlaneStrainAnalysisM;
import br.ufmg.dees.insane.model.disc.analysismodel.PlaneStressAnalysisM;
import br.ufmg.dees.insane.model.disc.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.model.disc.element.Element;
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.ElmAnalysisModelDialog;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since April 2004
 */
public class SetElmAnalysisModelCommand implements Command, Cloneable {
	
	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	private FemModel fmodel;
	
//*****************************************************************************
	
	/** Creates new SetElmAnalysisModelCommand */
	public SetElmAnalysisModelCommand(JInternalFrame parent) {
		this.parent = (InsaneInternalInterface)parent;
		controller = this.parent.getController();
		da = this.parent.getDrawing();
		fmodel = this.parent.getModel().getDiscreteModel();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
		boolean changed = false;
		
		ArrayList elms = controller.getSelection();
		if ( elms.size() < 1 ) {
			controller.selectAll();
			elms = controller.getSelection();
		}
		
		if (elms.size() == 0) {
			parent.addOutputText("There is no elements in model.");
			return;
		}
		
        ElmAnalysisModelDialog dlg = new ElmAnalysisModelDialog(parent);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION){
			
			ListIterator elements = elms.listIterator();
			while(elements.hasNext()) {
				Element elm = (Element)elements.next();
				
				//setting elm analysis model
				AnalysisModel anl = null;
				
				if (dlg.anlTypeChosen == null) {
					return;
				} else if (dlg.anlTypeChosen.equals("Beam")) {
					anl = new Beam();
				}
				else if (dlg.anlTypeChosen.equals("Plane Frame")) {
					anl = new PlaneFrame();
				}
				else if (dlg.anlTypeChosen.equals("Plane Truss")) {
					anl = new PlaneTruss();
				}
				else if (dlg.anlTypeChosen.equals("Grid")) {
					anl = new Grid();
				}
				else if (dlg.anlTypeChosen.equals("Plane Stress")) {
					anl = new PlaneStressAnalysisM();
				}
				else if (dlg.anlTypeChosen.equals("Plane Strain")) {
					anl = new PlaneStrainAnalysisM();
				}
				else if (dlg.anlTypeChosen.equals("Axisymmetric")) {
					anl = new AxiSymetricAnalysisM();
				}
				
				boolean existentAnl = false;
				
				ListIterator anls = fmodel.getAnalysisModelsList().listIterator();
				while (anls.hasNext()) {
					AnalysisModel anl2 = (AnalysisModel) anls.next();
					if (anl2.getType().equals(anl.getType()))
						existentAnl = true;
				}
				
				if (elm.getAnalysisModel() == null)
					changed = true;
				else if (elm.getAnalysisModel() != null) {
					if (!elm.getAnalysisModel().getType().equals(anl.getType()))
						changed = true;
				}
				
				if (!existentAnl) {
					fmodel.add(anl);
					elm.setAnalysisModel(anl);
					if (elm instanceof FrameElement){
					    FrameElement felm = (FrameElement) elm;
					    felm.setShape(fmodel);
					}
				} else {
					elm.setAnalysisModel(fmodel.getAnalysisModel(anl.getType()));
					if (elm instanceof FrameElement){
					    FrameElement felm = (FrameElement) elm;
					    felm.setShape(fmodel);
					}
				}
				//end of setting elm analysis model
			}
			
		}
		
		//parent.addToUndo((Command)this.clone());
		controller.unSelectAll();
		controller.compose();
		da.repaint();
		
		if (changed)
			parent.cleanResults();
		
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
		try {
			SetElmAnalysisModelCommand cmd = (SetElmAnalysisModelCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}

