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
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.DisplacementSuperposition;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.NewmarkBeta;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.WilsonTheta;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.solution.view.ShowConsoleWriter;

/**
 * This command calls a dialog to set processor parameters.
 * 
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/02/2008
 * @version 04/03/2008
 */

public class ProcessorCommand implements Command {

	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private ResourceBundle bundle;

	// ****************************************************************************

	/**
	 * This constructor receives frame.
	 * 
	 * @param owner
	 *            The owner InsaneInterface
	 */
	public ProcessorCommand(InsaneInterface owner) {
		this.frame = owner;
	}

	// ****************************************************************************
	/**
	 * Makes the model.
	 */
	public void execute() {
		this.intFrame = (InternalInterfaceMesh) this.frame.getActiveInternalFrame();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());

		MeshPrepModel meshModel = intFrame.getModel();

		if (meshModel.hasFile()) {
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
						solution = new NewmarkBeta();

					} else if (dlg.getSolutionId().equals("NewmarkBeta")) {
						solution = new WilsonTheta();

					} else if (dlg.getSolutionId().equals("AccelerationSuperposition")) {
						solution = new AccelerationSuperposition();

					} else if (dlg.getSolutionId().equals("DisplacementSuperposition")) {
						solution = new DisplacementSuperposition();
					}

					solution.setAssembler(a);

					if (dlg.getChkXml().isSelected() && dlg.getChkBin().isSelected()) {
						// this.makePersistenceAsXmlAndObj(femModel, meshModel,
						// solution);
						this.solver(femModel, solution);

					} else if (dlg.getChkXml().isSelected() && !dlg.getChkBin().isSelected()) {
						// this.makePersistenceAsXml(femModel, meshModel,
						// solution);
						this.solver(femModel, solution);

					} else if (!dlg.getChkXml().isSelected() && dlg.getChkBin().isSelected()) {
						// this.makePersistenceAsObj(femModel, meshModel,
						// solution);
						this.solver(femModel, solution);
					} else {
						this.solver(femModel, solution);
					}
				} // end of >> if (dlg.getOptionButton() == 0)
			} else {
				// {"dlgProcessor_msg6", "The Finite Elements Model wasn't
				// generated yet."},
				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
				String msg = bundle.getString("dlgProcessor_msg6");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			}
		} else {
			String msg = bundle.getString("dlgProcessor_msg10");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		}
	}

	// ****************************************************************************

	// /**
	// * Solve the model and makes the persistence as XML and Obj.
	// * @param femModel The FemModel
	// * @param meshModel The MeshPrepModel
	// * @param solution The Solution
	// */
	// private void makePersistenceAsXmlAndObj(FemModel femModel, MeshPrepModel
	// meshModel, Solution solution) {
	// String aux = meshModel.getName().replace(".msh", "");
	//		
	// PersistenceAsXML pAsXML = new PersistenceAsXML();
	// PersistenceAsXML.setPath(meshModel.getFileParent());
	// PersistenceAsXML.setFileName(aux);
	// pAsXML.setModel(femModel);
	// pAsXML.setSolution(solution);
	//
	// PersistenceAsInsane pAsIns = new PersistenceAsInsane();
	// PersistenceAsInsane.setPath(meshModel.getFileParent());
	// PersistenceAsInsane.setFileName(aux);
	// PersistenceAsInsane.setSimpleName(aux);
	// pAsIns.setModel(pAsXML.getModel());
	// pAsIns.setSolution(pAsXML.getSolution());
	//
	// femModel.addObserver(pAsXML);
	// femModel.addObserver(pAsIns);
	//
	// solution.addObserver(pAsXML);
	// solution.addObserver(pAsIns);
	// }

	// ****************************************************************************

	// /**
	// * Solve the model and makes the persistence as XML.
	// * @param femModel The FemModel
	// * @param meshModel The MeshPrepModel
	// * @param solution The Solution
	// */
	// private void makePersistenceAsXml(FemModel femModel, MeshPrepModel
	// meshModel, Solution solution) {
	// String aux = meshModel.getName().replace(".msh", "");
	//		
	// PersistenceAsXML pAsXML = new PersistenceAsXML();
	// PersistenceAsXML.setPath(meshModel.getFileParent());
	// PersistenceAsXML.setFileName(aux);
	// pAsXML.setModel(femModel);
	// pAsXML.setSolution(solution);
	//
	// femModel.addObserver(pAsXML);
	// solution.addObserver(pAsXML);
	// }

	// ****************************************************************************

	// /**
	// * Solve the model and makes the persistence as Obj.
	// * @param femModel The FemModel
	// * @param meshModel The MeshPrepModel
	// * @param solution The Solution
	// */
	// private void makePersistenceAsObj(FemModel femModel, MeshPrepModel
	// meshModel, Solution solution) {
	// String aux = meshModel.getName().replace(".msh", "");
	//		
	// PersistenceAsInsane pAsIns = new PersistenceAsInsane();
	// PersistenceAsInsane.setPath(meshModel.getFileParent());
	// PersistenceAsInsane.setFileName(aux);
	// PersistenceAsInsane.setSimpleName(aux);
	// pAsIns.setModel(femModel);
	// pAsIns.setSolution(solution);
	//
	// femModel.addObserver(pAsIns);
	// solution.addObserver(pAsIns);
	// }

	// ****************************************************************************

	/**
	 * Solve the model.
	 * 
	 * @param femModel
	 *            The FemModel
	 * @param solution
	 *            The Solution
	 */
	private void solver(FemModel femModel, Solution solution) {
		int nError = 0;

		String aux = intFrame.getModel().getName().replace(".msh", "");

		PersistenceAsXML pXML = new PersistenceAsXML();
		pXML.setModel(femModel);
		pXML.setSolution(solution);
		pXML.init();
		pXML.getModel().addObserver(pXML);
		PersistenceAsXML.setPath(frame.getPath());
		PersistenceAsXML.setFileName(aux);

		PersistenceAsInsane pInsane = new PersistenceAsInsane();
		pInsane.setModel(femModel);
		pInsane.setSolution(solution);
		pXML.getModel().addObserver(pInsane);
		PersistenceAsInsane.setPath(frame.getPath());
		PersistenceAsXML.setFileName(aux);

		frame.setMeshName(aux);

		final ShowConsoleWriter console = new ShowConsoleWriter(frame, pXML);
		final Solver solver = new Solver(pXML);
		final Thread t1 = new Thread(console);
		final Thread t2 = new Thread(solver);
		t1.start();
		t2.start();
		Thread n = new Thread() {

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

			StepModel stepModel = new StepModel(femModel, solution, loadFactor);
			stepModel.setStepLabel(stepLabel);
			((InsaneInterface) frame).setStepModel(stepModel);

			String msg = bundle.getString("dlgProcessor_msg9");
			frame.getStatusBar().addText(msg);
			// JOptionPane.showMessageDialog(frame, msg,
			// bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
			frame.setSolved(true);
			intFrame.setFemModel(null);
			intFrame.updateMenuAndToolBarModel();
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

		private FemModel femModel;
		private Solution solution;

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
					// frame.getStatusBar().addText("Solving for Load Combination "
					// + lc.getLabel());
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

