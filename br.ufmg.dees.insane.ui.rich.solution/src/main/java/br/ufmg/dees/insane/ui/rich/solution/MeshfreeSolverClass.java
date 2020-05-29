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

package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions2D;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.RPimPolyReproductionShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.RPimShape;
import br.ufmg.dees.insane.persistence.datamodelpersistence.DiscreteModelPersistenceAsXml;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.radialfunction.ExponentialRf;

import java.awt.Toolkit;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * Solver class for meshfree problems.
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class MeshfreeSolverClass implements Runnable {

	private final Interface parent;
	private boolean isSynchSolver;
	private SynchronizedSolverManager syncSolverManager;
	private final DiscreteModelPersistenceAsXml dmP;

	/**
	 * Constructor.
	 * @param parent parent interface.
	 * @param dmP persistence.
	 */
	public MeshfreeSolverClass(Interface parent, DiscreteModelPersistenceAsXml dmP) {
		this.parent = parent;
		this.syncSolverManager = new SynchronizedSolverManager();
		this.dmP = dmP;  
	}

	@Override
	public void run() {

		ResourceBundle bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());

		try {

			//Initialization of the assembler
			Assembler a = null;
			if (this.dmP.getDiscreteModel() instanceof CoupledSmoothedPimMeshfreeFemModel) {
				if (dmP.getSolution().getSolverType().getIndex() == 200) {
					a = new CoupledSmoothedMeshfreeFemAssemblerSparse();
				} else {
					a = new CoupledSmoothedMeshfreeFemAssembler();
				}
			} else if (this.dmP.getDiscreteModel() instanceof SmoothedPimMeshfreeModel) {
				if (dmP.getSolution().getSolverType().getIndex() == 200) {
					a = new SmoothedMeshfreeAssemblerSparse();
				} else {
					a = new SmoothedMeshfreeAssembler();
				}
			} else if (this.dmP.getDiscreteModel() instanceof CoupledMeshfreeFemModel) {
				if (dmP.getSolution().getSolverType().getIndex() == 200) {
					a = new CoupledMeshfreeFemAssemblerSparse();
				} else {
					a = new CoupledMeshfreeFemAssembler();
				}
			} else if (this.dmP.getDiscreteModel() instanceof MeshfreeModel) {
				if (dmP.getSolution().getSolverType().getIndex() == 200) {
					a = new MeshfreeAssemblerSparse();
				} else {
					a = new MeshfreeAssembler();
				}
			}

			dmP.setId("Main");
			dmP.init();
			a.setModel(dmP.getDiscreteModel());
			dmP.getDiscreteModel().addObserver(dmP);
			if (isSynchSolver) {
				dmP.addObserver(syncSolverManager);
			}
			dmP.getSolution().setAssembler(a);

			Iterator<LoadCombination> it = dmP.getDiscreteModel().getLoadCombinationsList().iterator();

			while (it.hasNext()) {
				LoadCombination loadCombination = it.next();
				dmP.getSolution().setLoadCombination(loadCombination);

				try {
					//Loop over shape function parameters
					double expLev1 = 1.0E-5;
					double expStep1 = 1.0E-6;
					double expLev2 = 1.0E-4;
					double expStep2 = 1.0E-5;
					double expLev3 = 1.0E-3;
					double expStep3 = 1.0E-4;
					double expLev4 = 1.0E-2;
					double expStep4 = 1.0E-3;
					double expLev5 = 1.0E-1;
					double expStep5 = 1.0E-2;
					double expLev6 = 1.0;
					double expStep6 = 1.0E-1;
					double expLev7 = 10.0;
					double expStep7 = 1.0;
					double expLev8 = 100;
					
//					double minExpCoeff = 1E-3;
//					double maxExpCoeff = 100;
//					double expCoeffStep1 = 0.001;
//					double expCoeffStep2 = 0.1;
					double expCoeff = expLev1;
					while (expCoeff <= expLev8) {
						//Setting the shape function parameter
						//TODO
						MeshfreeShape shape = dmP.getDiscreteModel().getShape();
						RadialBasisFunctions radialBasisFunction = null;
						if (shape instanceof RPimShape) {
							radialBasisFunction = (RadialBasisFunctions) ((RPimShape) shape).getBasisFunction();
						} else if (shape instanceof RPimPolyReproductionShape ) {
							radialBasisFunction = (RadialBasisFunctions) ((RPimPolyReproductionShape) shape).getBasisFunction();
						}
						((ExponentialRf) radialBasisFunction.getRf()).setcParameter(expCoeff);

						//Calculation of the shape function
						dmP.getDiscreteModel().computeShapeFunctions();

						//Analysis
						dmP.getSolution().execute();

						//Cleaning the results before repeating the analysis
						//Reset the model degenerations
						ListIterator<IntegrationDomain> integrationDomains = dmP.getDiscreteModel().getIntegrationDomains().listIterator();
						while (integrationDomains.hasNext()) {
							IntegrationDomain integrationDomain = integrationDomains.next();
							if (integrationDomain instanceof IntegrationDomain) {
								ListIterator<IntegrationCell> integrationCells = integrationDomain.getIntegrationCells().listIterator();
								while (integrationCells.hasNext()) {
									IntegrationCell integrationCell = integrationCells.next();
									ListIterator<Degeneration> degenerations = integrationCell.getDegenerations().listIterator();
									while (degenerations.hasNext()) {
										Degeneration degeneration = degenerations.next();
										degeneration.init();
									}
								}
							} else if (integrationDomain instanceof SmoothingDomain) {
								Degeneration degeneration = ((SmoothingDomain) integrationDomain).getDg();
								degeneration.init();
							}
						}

						//Reset the nodes
						ListIterator<Node> nodes = dmP.getDiscreteModel().getNodesList().listIterator();
						PointValues dofLabels = dmP.getDiscreteModel().getGlobalAnalysisModel().getDofLabels();
						while (nodes.hasNext()) {
							Node node = nodes.next();
							DoublePointValues stateVar = new DoublePointValues();
							for (int j = 0; j < dofLabels.getSize(); j++) {
								stateVar.addPointValue(0.0);
							}
							node.setNodeValues(Node.STATE_VARIABLE, stateVar);        			
						}

//						if (expCoeff < 1.0) {
//							expCoeff += expCoeffStep1;
//						} else {
//							expCoeff += expCoeffStep2;
//						}
						
						if (expCoeff < expLev2) {
							expCoeff += expStep1;
						} else if (expCoeff < expLev3) {
							expCoeff += expStep2;
						} else if (expCoeff < expLev4) {
							expCoeff += expStep3;
						} else if (expCoeff < expLev5) {
							expCoeff += expStep4;
						} else if (expCoeff < expLev6) {
							expCoeff += expStep5;
						} else if (expCoeff < expLev7) {
							expCoeff += expStep6;
						} else {
							expCoeff += expStep7;
						}
						
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(null, bundle.getString("gmException") + "\n" + e.getClass(),
					bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
		}

	}

	/**
	 * .
	 * @return true or false
	 */
	public boolean isSynchSolver() {
		return isSynchSolver;
	}

	/**
	 * .
	 * @param isSynchSolver true or false
	 */
	public void setSynchSolver(boolean isSynchSolver) {
		this.isSynchSolver = isSynchSolver;
	}

}
