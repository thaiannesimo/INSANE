/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.parser.ParserMeshToFem;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.DirectIntegration;
import br.ufmg.dees.insane.solution.DisplacementSuperposition;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.ProcessorDialog;

/**
 * This class is a command to makes a FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/02/2008
 * @version 02/02/2008
 */
public class MakeFemModelCommand implements Command {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private ResourceBundle			bundle;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public MakeFemModelCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************


	/** {@inheritDoc} */
	public void execute() {
		this.frame = (InsaneInterface) this.intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

		ModelDataCheck check = new ModelDataCheck(intFrame);

		if (check.getTotalError() != 0) {
			frame.getStatusBar().addText("\nVerifying the model data:");
			frame.getStatusBar().addText(check.getErrorReport());
			
			String msg = "Model's data:  errors found = [ " + check.getTotalError() + " ]." 
			+ " \nVerify the error report through the history.";
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		} else {
			String msg = "MeshModel ok.  Generating the FemModel...";
			frame.getStatusBar().addText(msg);
			MeshPrepModel meshModel = this.intFrame.getModel();
			
			// Just for test the dialog.
			ProcessorDialog dlg = new ProcessorDialog(intFrame);
			
			/*
			ParserMeshToFem parser = new ParserMeshToFem(bundle, meshModel);
			
			if (parser.getParserErrorCont() == 0) {
				
				ProcessorDialog dlg = new ProcessorDialog(intFrame);
				
				if (dlg.getOptionButton() == 0) {
					FemModel femModel = parser.getFemModel();
					
					Assembler a = new FemAssembler();
					a.setModel(femModel);
					
					Solution solution = null;
					if (dlg.getSolutionId().equals("SteadyState")) {
						solution = new SteadyState();
						
					} else if (dlg.getSolutionId().equals("StaticEquilibriumPath")) {
						solution = new StaticEquilibriumPath();
						
					} else if (dlg.getSolutionId().equals("ModalVibration")) {
						solution = new ModalVibration();
						
					} else if (dlg.getSolutionId().equals("DirectIntegration")) {
						solution = new DirectIntegration();
						
					} else if (dlg.getSolutionId().equals("AccelerationSuperposition")) {
						solution = new AccelerationSuperposition();
						
					} else if (dlg.getSolutionId().equals("DisplacementSuperposition")) {
						solution = new DisplacementSuperposition();
					}
					
					solution.setAssembler(a);
					
					PersistenceAsXML pAsXML = new PersistenceAsXML();
					pAsXML.setModel(femModel);
					pAsXML.setSolution(solution);
					PersistenceAsXML.setPath(meshModel.getPath());
					PersistenceAsXML.setFileName(meshModel.getName());
					
					PersistenceAsInsane pAsIns = new PersistenceAsInsane();
					pAsIns.setModel(femModel);
					pAsIns.setSolution(solution);
					PersistenceAsInsane.setPath(meshModel.getPath());
					PersistenceAsInsane.setFileName(meshModel.getName());

					femModel.addObserver(pAsXML);
					femModel.addObserver(pAsIns);
					
					Iterator<LoadCombination> it = femModel.getLoadCombinationsList().iterator();
					while (it.hasNext()) {
						LoadCombination loadCombination = it.next();
						pAsXML.getSolution().setLoadCombination(loadCombination);
						try {
							pAsXML.getSolution().execute();
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				}
				
			} else {
				String msg = "Parser error count = " + parser.getParserErrorCont();
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			}
			*/
		}

	}
	
	
//  ****************************************************************************	
	



	


	
	
 

// ****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

// ****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

// ****************************************************************************
}
