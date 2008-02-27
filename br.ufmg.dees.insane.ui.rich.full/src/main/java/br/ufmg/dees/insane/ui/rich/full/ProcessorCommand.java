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
package br.ufmg.dees.insane.ui.rich.full;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.CentralDifference;
import br.ufmg.dees.insane.solution.DisplacementSuperposition;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.NewmarkBeta;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.WilsonTheta;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This command calls a dialog to set processor parameters. 
 * from the Geometric Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/02/2008
 * @version 08/02/2008
 */

public class ProcessorCommand implements Command {

	private InternalInterfaceMesh intFrame;
	private final InsaneInterface frame;
	private ResourceBundle bundle;

//  ****************************************************************************	
	
	/**
	 * This constructor receives frame.
	 * @param owner The owner InsaneInterface
	 */
	public ProcessorCommand(InsaneInterface owner) {
		this.frame = owner;
	}

//  ****************************************************************************	
	/**
	 * Makes the model.
	 */
	public void execute() {		
		this.intFrame = (InternalInterfaceMesh) this.frame.getActiveInternalFrame();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		MeshPrepModel meshModel = intFrame.getModel();
		FemModel femModel = intFrame.getFemModel();
		
		
		if (femModel != null) {
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_PROCESSOR);
			ProcessorDialog dlg = new ProcessorDialog(intFrame);
			
			if (dlg.getOptionButton() == 0) {
				
				Assembler a = new FemAssembler();
				a.setModel(femModel);
				
				Solution solution = null;
				if (dlg.getSolutionId().equals("SteadyState")) {
					solution = new SteadyState();
					
				} else if (dlg.getSolutionId().equals("StaticEquilibriumPath")) {
					solution = new StaticEquilibriumPath();
					
				} else if (dlg.getSolutionId().equals("ModalVibration")) {
					solution = new ModalVibration();
					
				} else if (dlg.getSolutionId().equals("NewmarkBeta")) {
					solution = new NewmarkBeta();
					
				} else if (dlg.getSolutionId().equals("CentralDifference")) {
					solution = new CentralDifference();
					
				} else if (dlg.getSolutionId().equals("WilsonTheta")) {
					solution = new WilsonTheta();
					
				} else if (dlg.getSolutionId().equals("AccelerationSuperposition")) {
					solution = new AccelerationSuperposition();
					
				} else if (dlg.getSolutionId().equals("DisplacementSuperposition")) {
					solution = new DisplacementSuperposition();
				}
				
				solution.setAssembler(a);
				LoadCombination lc = femModel.getLoadCombinationsList().get(0);
				solution.setLoadCombination(lc);
				
				try {
					solution.execute();
				} catch (Exception e1) {
					e1.printStackTrace();
				}
				
				PersistenceAsXML pAsXML = new PersistenceAsXML();
				pAsXML.setModel(femModel);
				pAsXML.setSolution(solution);
				PersistenceAsXML.setPath(meshModel.getPath());
				PersistenceAsXML.setFileName(meshModel.getName());
				femModel.addObserver(pAsXML);
//				
//				
//				PersistenceAsInsane pAsIns = new PersistenceAsInsane();
//				pAsIns.setModel(femModel);
//				pAsIns.setSolution(solution);
//				PersistenceAsInsane.setPath(meshModel.getPath());
//				PersistenceAsInsane.setFileName(meshModel.getName());
//				femModel.addObserver(pAsIns);
//					
//				Iterator<LoadCombination> it = femModel.getLoadCombinationsList().iterator();
//				while (it.hasNext()) {
//					LoadCombination loadCombination = it.next();
//					pAsXML.getSolution().setLoadCombination(loadCombination);
//					try {
//						pAsXML.getSolution().execute();
//					} catch (Exception e) {
//						e.printStackTrace();
//					}
//				} 
				
			} // end of >> if (dlg.getOptionButton() == 0)
		} else {
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
			String msg = bundle.getString("dlgProcessor_msg6");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}

//  ****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
	}

//  ****************************************************************************
	
	/** {@inheritDoc} */
	public void redo() {
	}
	
//  ****************************************************************************	
}
