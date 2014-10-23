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

import java.io.File;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.BuildFemModelCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.ShowConsoleWriter;

/**
 * This command calls a dialog to set processor parameters.
 * 
 * @author Samuel Penna, Pitangueira, Roque & Cordeiro, Debora
 * @since 29/07/2010
 */
public class NewProcessorCommandJOGL implements Command {

	private InternalInterfaceAttributes intFrame;
	private final InsaneInterface frame;
	private ResourceBundle bundle;

	/**
	 * This constructor receives frame.
	 * 
	 * @param owner The owner InsaneInterface
	 */
	public NewProcessorCommandJOGL(InsaneInterface owner) {
		this.frame = owner;
	}

	/** {@inheritDoc} */
	public void execute() {
		this.intFrame = (InternalInterfaceAttributes) this.frame.getActiveInternalFrame();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());		
		
		String msg = intFrame.getCombinable().verifyDataConsistency(((IViewJOGL) intFrame.getView()).getControllerJOGL().getModel());		

		if (msg.equals("")) {
			BuildFemModelCommand cmd = new BuildFemModelCommand(intFrame);
			cmd.execute();
			
			NewProcessorDialog dlg = new NewProcessorDialog(intFrame);
			
			if (dlg.isOk()) {
				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_PROCESSOR);
				
				Model femModel = intFrame.getFemModel();
				Solution solution = intFrame.getSolution();
				
				PersistenceAsXML persistence = new PersistenceAsXML();
				persistence.setModel(femModel);
				persistence.setSolution(solution);
				persistence.init();
				String path = this.intFrame.getPath();
				String modelName = this.intFrame.getModelName();
				persistence.setPath(path);
				path += File.separator + modelName + ".xml";
				persistence.fillFileFromModelInputData();
				persistence.serializeTreeIntoXMLDocument(path);
			
				this.solver((FemModel) femModel, solution, (FemAssembler) solution.getAssembler());					
			}
		} else {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdVerifyDataProblem") + "\n\n" + msg, bundle.getString("warning"), JOptionPane.ERROR_MESSAGE);
		}		
	}

	/**
	 * Solve the model.
	 * @param femModel The FemModel
	 * @param solution The Solution
	 * @param femAssembler assembler
	 */
	private void solver(FemModel femModel, Solution solution, FemAssembler femAssembler) {
		int nError = 0;

		// String aux = frame.getMeshName();

		PersistenceAsXML pXML = new PersistenceAsXML();
		pXML.setModel(femModel);
		pXML.setSolution(solution);
//		pXML.init();
//		pXML.getModel().addObserver(pXML);
		String path = this.intFrame.getPath();
		String modelName = this.intFrame.getModelName();
		pXML.setPath(path);
		String m = "";
		if (modelName.contains(".")) {
			m = modelName.substring(0, modelName.indexOf("."));
		} else {
			m = modelName;
		}

		pXML.setFileName(m);

		final ShowConsoleWriter console = new ShowConsoleWriter(frame, pXML);
		// final SolverClassJOGL solver = new SolverClassJOGL(intFrame.getOwner(), pXML, pInsane,
		// femModel);
		// final SolverClass solver = new SolverClass(intFrame.getOwner(), pXML, pInsane);
		// final Solver solver = new Solver(pXML);
		final Thread t1 = new Thread(console);
		final InnerSolver s = new InnerSolver(pXML, femAssembler, intFrame);
		console.setCurrentThread(s);
		t1.start();
		s.start();
		Thread n = new Thread() {

			@Override
			public void run() {
				long startTime = System.currentTimeMillis();
				String str = "Start solve.";
				console.getConsole().getTextArea().append(str + "\n\n");
				while (s.isAlive()) {
					try {
						sleep(100);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				long endTime = System.currentTimeMillis();
				double dif = (endTime - startTime) / 1000.0;
				console.getConsole().getTextArea().append("\nSolved in " + dif + " seconds.");
				console.getConsole().getTextArea().append("\nEnd solve.");	
				console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
			}
		};
		n.start();

		if (nError == 0) {
//			double loadFactor = 0;
//			int stepLabel = 0;
//			if (solution instanceof StaticEquilibriumPath) {
//				loadFactor = ((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal();
//				stepLabel = ((StaticEquilibriumPath) solution).getStep().getLabel();
//			} else {
//				loadFactor = 0;
//				stepLabel = 0;
//			}

			frame.getStatusBar().getPostBtn().setEnabled(true);

			String msg = bundle.getString("dlgProcessor_msg9");
			frame.getStatusBar().addText(msg);
			frame.setSolved(true);
			intFrame.setFemModel(null);
			// intFrame.updateMenuAndToolBarModel();
		}
	}
	
	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}

}
