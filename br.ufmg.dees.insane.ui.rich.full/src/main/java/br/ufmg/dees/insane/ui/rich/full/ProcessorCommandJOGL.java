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

import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.solution.SolverClass;
import br.ufmg.dees.insane.ui.rich.solution.view.ShowConsoleWriter;

/**
 * This command calls a dialog to set processor parameters.
 * 
 * @author Ferreira, Reginaldo & Pitangueira, Roque & Cordeiro, Debora & Belem, Carlos
 * @since 13/01/2010
 */

public class ProcessorCommandJOGL implements Command {

	private InternalInterfaceAttributes intFrame;
	private final InsaneInterface frame;
	private ResourceBundle bundle;

	// ****************************************************************************

	/**
	 * This constructor receives frame.
	 * 
	 * @param owner
	 *            The owner InsaneInterface
	 */
	public ProcessorCommandJOGL(InsaneInterface owner) {
		this.frame = owner;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		this.intFrame = (InternalInterfaceAttributes) this.frame.getActiveInternalFrame();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());

		FemModel femModel = intFrame.getFemModel();

		if (femModel != null) {
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_PROCESSOR);

			ProcessorFullDialogJOGL dlg = new ProcessorFullDialogJOGL(intFrame);

			if (dlg.getOptionButton() == 0) {

				Assembler femAssembler = new FemAssembler();
				femAssembler.setModel(femModel);
				
				Solution solution = dlg.getSolution();
				solution.setAssembler(femAssembler);

				if (dlg.getProcessorType() == 1) {        // AUTOMATIC_PROCESSOR
					this.solver(femModel, solution);
					
				} else if (dlg.getProcessorType() == 2) { // INTERACTIVE_PROCESSOR
//					LearnModel learnModel = new LearnModel(femModel);
//					InternalInterfaceLearn learnIntFrame = new InternalInterfaceLearn(learnModel, solution);
//					learnIntFrame.setTitle((intFrame.getController()).getMeshModel().getName());
//					intFrame.getOwner().addInternalFrame(learnIntFrame);
				}

			}
		} else {
			// {"dlgProcessor_msg6", "The Finite Elements Model wasn't generated yet."},
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
			String msg = bundle.getString("dlgProcessor_msg6");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}

//  ****************************************************************************

	/**
	 * Solve the model.
	 * @param femModel The FemModel
	 * @param solution The Solution
	 */
	private void solver(FemModel femModel, Solution solution) {
		int nError = 0;

		//String aux = frame.getMeshName();

		PersistenceAsXML pXML = new PersistenceAsXML();
		pXML.setModel(femModel);
		pXML.setSolution(solution);
		pXML.init();
		pXML.getModel().addObserver(pXML);
		PersistenceAsXML.setPath("Área de Trabalho");
		PersistenceAsXML.setFileName("model");
		//PersistenceAsXML.setPath(frame.getPath());
		//PersistenceAsXML.setFileName(aux);

		PersistenceAsInsane pInsane = new PersistenceAsInsane();
		pInsane.setModel(femModel);
		pInsane.setSolution(solution);
		/***************************************************/
		pInsane.setCombinable(intFrame.getCombinable());
		/***************************************************/
		pXML.getModel().addObserver(pInsane);
		PersistenceAsInsane.setPath("Área de Trabalho");
		PersistenceAsInsane.setFileName("model");
		PersistenceAsInsane.setSimpleName("model");
		//PersistenceAsInsane.setPath(frame.getPath());
		//PersistenceAsInsane.setFileName(aux);
		//PersistenceAsInsane.setSimpleName(aux);
		
		final ShowConsoleWriter console = new ShowConsoleWriter(frame, pXML);
		//final SolverClassJOGL solver = new SolverClassJOGL(intFrame.getOwner(), pXML, pInsane, femModel);
		final SolverClass solver = new SolverClass(intFrame.getOwner(), pXML, pInsane);
		//final Solver solver = new Solver(pXML);
		final Thread t1 = new Thread(console);
		final Thread t2 = new Thread(solver);
		console.setCurrentThread(t2);
		t1.start();
		t2.start();
		Thread n = new Thread() {

			@Override
			public void run() {
				long startTime = System.currentTimeMillis();
				String str = "Start solve";
				console.getConsole().getTextArea().append(str + "\n\n");
				while (t2.isAlive()) {
					try {
						sleep(100);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				long endTime = System.currentTimeMillis();
				double dif = (endTime - startTime) / 1000.0;
				console.getConsole().getTextArea().append("\nSolved in " + dif + " seconds.");
				console.getConsole().getTextArea().append("\nEnd solve");
				console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
			}
		};
		n.start();

		if (nError == 0) {
			double loadFactor = 0;
			int stepLabel = 0;
			if (solution instanceof StaticEquilibriumPath) {
				loadFactor = ((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal();
				stepLabel = ((StaticEquilibriumPath) solution).getStep().getLabel();
			} else {
				loadFactor = 0;
				stepLabel = 0;
			}

			frame.getStatusBar().getPostBtn().setEnabled(true);

			StepModel stepModel = new StepModel(femModel, solution, loadFactor, intFrame.getCombinable());
			stepModel.setStepLabel(stepLabel);
			(frame).setStepModel(stepModel);

			String msg = bundle.getString("dlgProcessor_msg9");
			frame.getStatusBar().addText(msg);
			frame.setSolved(true);
			intFrame.setFemModel(null);
			//intFrame.updateMenuAndToolBarModel();
		}
	}


	/** {@inheritDoc} */
	public void undo() {
	}


	/** {@inheritDoc} */
	public void redo() {
	}

	/**
	 * This is a new thread.
	 * 
	 * @author Samuel Penna, Roque Pitangueira.
	 * @since March 2008.
	 */
	 class Solver implements Runnable {

		private final FemModel femModel;
		private final Solution solution;

		/**
		 * The Constructor.
		 * @param persistence the pesistence.
		 */
		public Solver(PersistenceAsXML persistence) {
			this.femModel = (FemModel) persistence.getModel();
			this.solution = persistence.getSolution();
		}

		/**
		 * Solve the model.
		 * 
		 * @param femModel The FemModel
		 * @param solution The Solution
		 */
		private void solver(FemModel femModel, Solution solution) {
			int nError = 0;
			Iterator<LoadCombination> it = femModel.getLoadCombinationsList().iterator();
			while (it.hasNext()) {
				solution.getAssembler().assignInitialState();
				LoadCombination lc = it.next();
				solution.setLoadCombination(lc);
				try {
					solution.execute();
				} catch (Exception e) {
					nError++;
					e.printStackTrace();
				}
			}
		}

		/** {@inheritDoc} */
		public void run() {
			solver(femModel, solution);
		}
	}
	
}
