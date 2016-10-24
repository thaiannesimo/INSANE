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
package br.ufmg.dees.insane.solution;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import no.uib.cipr.matrix.Matrix;
import no.uib.cipr.matrix.Vector;
import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line_1D;
import br.ufmg.dees.insane.analysismodel.Line_2D;
import br.ufmg.dees.insane.analysismodel.Line_3D;
import br.ufmg.dees.insane.analysismodel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.computeInteractionIntegral;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.stressMethod;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Linear Solver using a Global-Local strategy.
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira, Mohammad Malekan
 * @since June 2011, last modified July 2016
 */
public class GlobalLocal extends Solution implements Observer, Serializable {

	private static final long serialVersionUID = 1L;

	private final LinearEquationSystems sel = new LinearEquationSystems();
	private Assembler globalAssembler;
	//private Assembler localAssembler;
	private Assembler localAssembler;
	private ArrayList<Assembler> localAssemblerList;
	//private String localPath;
	private String globalPath;
	private ArrayList<String> localPath;
	private LoadCombination loadCombination;
	private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();
	private ValueCombination restraintCombination;
	private ArrayList<ValueCombination> restraintCombinationList = new ArrayList<ValueCombination>();
	private int GlobalSolverType;
	private int LocalSolverType;
	private int GlobalLocalSolverType;
	private int GlobalLocalIterations;
	private int iterNumber;
	//private ArrayList<Integer> localElements;
	private ArrayList<String> globalEnrichedNodes;
	// if information "0" local comes from global element
	private ArrayList<String> localEnricherList;
	private String enrichmentType;
	private ArrayList<GFemElement> listOfElement;
	private IPoint3d crackTipPoint;
	
	/** {@inheritDoc} */
	public Assembler getAssembler() {
		return this.globalAssembler;
	}
	
	/** {@inheritDoc} */
	public Assembler getLocalAssembler() {
		return this.localAssembler;
	}

	/** {@inheritDoc} */
	public void setAssembler(Assembler asb) {
		this.globalAssembler = asb;
		asb.init();
	}
	
	/** {@inheritDoc} */
	public void setLocalAssembler(Assembler asb) {
		this.localAssembler = asb;
		asb.init();
	}

	/**
	 * @return keys
	 */
	public String[] getKeys() {
		String[] keys = new String[1];
		keys[0] = "Not Supported";
		return keys;
	}

	/** {@inheritDoc} */

	public void update(Observable o, Object arg) {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers(this);
	}

	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		computeInteractionIntegral interacIntegral;
		double thetaCrack = 0.0;//3.14159265359;
		this.crackTipPoint = new IPoint3d(5.0, 20, 0.0);
		double integRadius = 2.0;
		int[] fractureModes = {1, 2};
		
		stressMethod stressMeth;
		ArrayList<Element> listOfCrackTipElements = new ArrayList<Element>();
		listOfCrackTipElements.add(globalAssembler.getModel().getElement("F312"));
		listOfCrackTipElements.add(globalAssembler.getModel().getElement("F313"));
		
		//solving global problem
		if (globalAssembler.getSizeOfXu() != 0) {
			System.out.println("\nSolving Global, 1st step");

			//begin - init global elements in GFemElement
			for (int i = 0; i < globalAssembler.getModel().getNumberOfElements(); i++) {
				ArrayList<Element> localElements = new ArrayList<Element>();
				localElements.add(globalAssembler.getModel().getElementsList().get(i));				
				((GFemElement) globalAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
			}	
			//end - creating ArrayList with labels
			
			sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
			globalAssembler.addLoading(loadCombination);
			if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null))  {
				((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
			}
			IVector v = globalAssembler.getNp();
			sel.addToBVector(v);
			sel.addToBVector(globalAssembler.getEp());
			sel.addToBVector(this.getCupXp());
			IMatrix cuu = globalAssembler.getCuu();
			sel.setAMatrix(cuu);
//			solverType = 4;
			
			// Choice of the solver:
			long startTime = System.currentTimeMillis();
			if (this.GlobalSolverType == 1) { // Cholesky method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (this.GlobalSolverType == 2) { // Crout method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (this.GlobalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (this.GlobalSolverType == 4) { // Babuska Method
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			}  else if (this.getGlobalSolverType() == 200) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));

			} else if (this.getGlobalSolverType() == 201) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));
			} else {
				sel.croutSolver();
			}
			long endTime = System.currentTimeMillis();
			System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");
			
			globalAssembler.setXu(sel.getXVector());
//			System.out.println("Displacement, 1st step:\n" + sel.getXVector());
			
			sel.setAMatrix(globalAssembler.getCpu());
			sel.setXVector(globalAssembler.getXu());
			sel.solverB();
			sel.subFromBVector(globalAssembler.getEu());
			sel.addToBVector(this.getCppXp());
			// Subtracting possibles dual variables previously set.
			sel.subFromBVector(globalAssembler.getNu());

			globalAssembler.setNu(sel.getBVector());
			globalAssembler.setXp();
			globalAssembler.update();
//			
			IVector desl = globalAssembler.getXu();
			IVector forc = globalAssembler.getFp();
			double strainEnergy = (desl.dot(forc)) / 2;
			System.out.println("Strain Energy, 1st step = " + strainEnergy + "\n");
			
			interacIntegral = new computeInteractionIntegral(crackTipPoint, thetaCrack, integRadius, fractureModes, this.globalAssembler.getModel());
//			System.out.println("mode I SIF, 1st step = " + interacIntegral.getInteractionIntegral().get(0));
//			System.out.println("mode II SIF, 1st step = " + interacIntegral.getInteractionIntegral().get(1));
			System.out.println("mode I SIF, 1st step = " + interacIntegral.getInteractionIntegralPlate().get(0));
			System.out.println("mode II SIF, 1st step = " + interacIntegral.getInteractionIntegralPlate().get(1));
			
			stressMeth = new stressMethod(crackTipPoint, thetaCrack, listOfCrackTipElements, this.globalAssembler.getModel(), 0, 1.0);
//			System.out.println("modeI SIF is, stress method " + stressMeth.getKI());
//			System.out.println("modeII SIF is, stress method " + stressMeth.getKII());
			System.out.println("modeI SIF is, stress method " + stressMeth.getKiPlate());
			System.out.println("modeII SIF is, stress method " + stressMeth.getKiiPlate());
			
//			System.out.println("\nGlobal displacements, 1st step\n==============================");
////			GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F16"));
//			GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F63"));
//			
//			double[] b = {3.75, 5, 0};
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.0;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.5;
////			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F64"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.75;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.85;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.9;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.95;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.97;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.98;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 4.99;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
//			b[0] = 5.0;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
			
		} else {
			Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
			while (it.hasNext()) {
				globalAssembler.initLoading();
				System.out.println("Solving for Load Combination " + loadCombination.getLabel());
				sel.setBVector(new IVector(globalAssembler.getSizeOfXp()));
				sel.setAMatrix(globalAssembler.getCpu());
				sel.setXVector(globalAssembler.getXu());
				sel.solverB();
				sel.subFromBVector(globalAssembler.getEu());
				sel.addToBVector(this.getCppXp());
				// Subtracting possibles dual variables previously set.
				sel.subFromBVector(globalAssembler.getNu());
				globalAssembler.setNu(sel.getBVector());

				globalAssembler.setXp();
				globalAssembler.update();
			}
		}
		//end solve global problem

		for (int glIter = 0; glIter < this.getGlobalLocalIterations(); glIter++) {
			this.iterNumber = glIter + 1;
			System.out.println("\n---------------------------------------------");
			System.out.println("----   Global-Local iteration number " + this.iterNumber + "   ----");
			System.out.println("---------------------------------------------");
			
//			if (this.iterNumber > 1) {
//				ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
//				fatherInfo = this.getFatherInfo();
////				this.setLocalInGlobal(fatherInfo);
////				this.removeLocalInGlobal(fatherInfo);
////				this.eraseGFemGlobalDofs();
//				this.setStepGLForFather(fatherInfo);
//			}
			
			for (int j = 0; j < localAssemblerList.size(); j++) {
				int locNum = j + 1;
				System.out.println("\nSolving Local, 2nd step\nLocal problem number " + locNum);
				
				this.setLocalAssembler(localAssemblerList.get(j));

				//LOCAL PROBLEM
				if (localAssembler.getSizeOfXu() != 0) {
					// System.out.println("Solving for Load Combination " +
					// loadCombination.getLabel());
					
//					if (this.iterNumber <= 1) {
						//begin - init local elements in GFemElement
						for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {
							ArrayList<Element> localElements = new ArrayList<Element>();
							localElements.add(localAssembler.getModel().getElementsList().get(i));				
							((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
						}	
						//end - creating ArrayList with labels
						
						localAssembler.addLoading(this.loadCombinationList.get(j));
						if ((localAssembler instanceof GFemAssembler) && (this.restraintCombinationList.get(j) != null))  {
							((GFemAssembler) localAssembler).addRestraints(restraintCombinationList.get(j));
						}
						
						//setting information from global elements to local elements
						ArrayList<Element> localElements = localAssembler.getModel().getElementsList();
						for (int i = 0; i < localElements.size(); i++) {
							String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT_LABEL"));
	//						String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT"));
							// getting element with label e
							Element e = globalAssembler.getModel().getElement(s);
							// putting information inside the local element
							localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
							localElements.get(i).setElementValues("GLOBAL_ELEMENT_LABEL", e.getLabel());
						}
//					}
	
					sel.setBVector(new IVector(localAssembler.getSizeOfXu()));
					
					IVector v = localAssembler.getNp();
					sel.addToBVector(v);
					sel.addToBVector(localAssembler.getEp());
//					if (this.iterNumber > 1) {
//						for (int i = 0; i < localAssembler.getModel().getElementsList().size(); i++) {
//							GFemElement fatherElem = (GFemElement) localAssembler.getModel().getElementsList().get(i).getElementValues("GLOBAL_ELEMENT");
//							fatherElem.setElementValues(fatherElem.STEP_GL, 2);
//						}
//					}
					sel.addToBVector(this.getLocalCupXp());
					IMatrix cuu = localAssembler.getCuu();
					sel.setAMatrix(cuu);
	//				solverType = 4;
					
					// Choice of the solver:
					if (this.LocalSolverType == 1) { // Cholesky method
						sel.choleskySolver(cuu, sel.getBVector());
	
					} else if (this.LocalSolverType == 2) { // Crout method
						sel.croutSolver(cuu, sel.getBVector());
	
					} else if (this.LocalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
						sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
	
					} else if (this.LocalSolverType == 4) { // Babuska Method
						sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());
	
					} else if (this.getLocalSolverType() == 200) { // SuiteSparse
						double[] w = new double[sel.getBVector().getSize()];
						w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
						sel.setXVector(new IVector(w));
	
					} else if (this.getLocalSolverType() == 201) { // SuiteSparse
						double[] w = new double[sel.getBVector().getSize()];
						w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
						sel.setXVector(new IVector(w));
					} else {
						sel.croutSolver();
					}
	
					localAssembler.setXu(sel.getXVector());
	//				System.out.println("Displacement, 2nd step:\n" + sel.getXVector());
					
					sel.setAMatrix(localAssembler.getCpu());
					sel.setXVector(localAssembler.getXu());
					sel.solverB();
					sel.subFromBVector(localAssembler.getEu());
					sel.addToBVector(this.getLocalCppXp());
					// Subtracting possibles dual variables previously set.
					sel.subFromBVector(localAssembler.getNu());
	
					localAssembler.setNu(sel.getBVector());
					localAssembler.setXp();
					localAssembler.update();
					
	//				if (solverType == 4) {
						IVector desl = localAssembler.getXu();
						//Internal forces
						IVector forc = localAssembler.getFp();
						double strainEnergy = (desl.dot(forc)) / 2;
						System.out.println("Strain Energy, 2nd step = " + strainEnergy);
	//				}
					
					
					//--------------------------------------------------------------------------------------
	//				System.out.println("\nLocal stresses\n================");
					
	//				double[] b = {7.95552, 0, 0};
	//				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//				double[] a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				IVector abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.986;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.992;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.994;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.995;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.996;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.997;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.9984;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E27"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.99896;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E27"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 7.99944;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E27"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc + "\n");
					
					
					//--------------------------------------------------------------------------------------
	//				double[] b = {0.5, 0, 0};
	//				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
	//				double[] a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				IVector abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 0.75;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 1.0;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 0.5;
	//				b[1] = 0.5;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E3"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 0.75;
	//				b[1] = 0.5;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				b[0] = 1.0;
	//				b[1] = 0.5;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
	//				a = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//				abc = e1.getPointDualInternalVariables(a);
	//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//				System.out.println("\nLocal displacements\n====================");
	//				double[] b = {0.5, 0, 0};
	//				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 0.75;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 1.0;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 0.5;
	//				b[1] = 0.25;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 0.75;
	//				b[1] = 0.25;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 1.0;
	//				b[1] = 0.25;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E3"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 0.5;
	//				b[1] = 0.5;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E3"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 0.75;
	//				b[1] = 0.5;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
	//				b[0] = 1.0;
	//				b[1] = 0.5;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
	//				System.out.println(this.giveMeDisplacement(b, e1));
					
					
//					System.out.println("\nLocal displacements\n====================");
//					double[] b = {0.5, 0.5, 0};
//					GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E64"));
//					System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E6"));
	//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
	//				b[1] = 2.0;
	//				e1 = ((GFemElement) localAssembler.getModel().getElement("E7"));
	//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
					
					
				} else {
					Iterator<LoadCombination> it = this.localAssembler.getModel().getLoadCombinationsList().iterator();
					while (it.hasNext()) {
						localAssembler.initLoading();
						System.out.println("Solving for Load Combination " + loadCombination.getLabel());
						sel.setBVector(new IVector(localAssembler.getSizeOfXp()));
						sel.setAMatrix(localAssembler.getCpu());
						sel.setXVector(localAssembler.getXu());
						sel.solverB();
						sel.subFromBVector(localAssembler.getEu());
						sel.addToBVector(this.getCppXp());
						// Subtracting possibles dual variables previously set.
						sel.subFromBVector(localAssembler.getNu());
						localAssembler.setNu(sel.getBVector());
	
						localAssembler.setXp();
						localAssembler.update();
					}
				}
				//end solve local problem
				
			}
			
			//begin enterlude
			
			ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
			
			fatherInfo = this.getFatherInfo();
			
			this.setLocalInGlobal(fatherInfo);
			
			///!!!!!!!!! retirando graus de liberdade do problema global inicial --> somente para teste!!!
	//		this.eraseGFemGlobalDofs();
			///!!!!!!!!!
			
//			if (this.iterNumber > 1) {
//				this.eraseGFemGlobalDofs();
////				this.updateGLNodalDisplacement();
//			}
			
			this.createGLDofs();
			globalAssembler.numberEquations();
//			System.out.println("Size of X is: " + globalAssembler.getSizeOfX());
			// rps
			if (globalAssembler instanceof GFemAssemblerSparse) { // createGLDofs() changes the sparse pattern. Thus, rebuild it. 
				((GFemAssemblerSparse) globalAssembler).setSparseDS();
			}
			// rps
			
			//end - setting elements from fatherInfo labels and informing the node about the GlobalLocal enrichment
		
			//ends enterlude
			
			//BACK to global solution
			if (globalAssembler.getSizeOfXu() != 0) {
				System.out.println("\n\nSolving Global-Local, 3rd step");
	
				sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
				globalAssembler.addLoading(loadCombination);
				if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null))  {
					((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
				}
				IVector v = globalAssembler.getNp();
				sel.addToBVector(v);
				sel.addToBVector(globalAssembler.getEp());
				sel.addToBVector(this.getCupXp());
				IMatrix cuu = globalAssembler.getCuu();
				sel.setAMatrix(cuu);
	//			solverType = 4;
				
				// Choice of the solver:
				long startTime = System.currentTimeMillis();
				if (this.GlobalLocalSolverType == 1) { // Cholesky method
					sel.choleskySolver(cuu, sel.getBVector());
	
				} else if (this.GlobalLocalSolverType == 2) { // Crout method
					sel.croutSolver(cuu, sel.getBVector());
	
				} else if (this.GlobalLocalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
					sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
	
				} else if (this.GlobalLocalSolverType == 4) { // Babuska Method with PCCG
					sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());
	
				}  else if (this.getGlobalLocalSolverType() == 200) { // SuiteSparse
					double[] w = new double[sel.getBVector().getSize()];
					w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
					sel.setXVector(new IVector(w));
	
				} else if (this.getGlobalLocalSolverType() == 201) { // SuiteSparse
					double[] w = new double[sel.getBVector().getSize()];
					w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
					sel.setXVector(new IVector(w));
				} else {
					sel.croutSolver();
				}
				long endTime = System.currentTimeMillis();
				System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");
//				System.out.println("Norm 2 Condition Number is = " + cuu.cond());
				
				globalAssembler.setXu(sel.getXVector());
				
				sel.setAMatrix(globalAssembler.getCpu());
				sel.setXVector(globalAssembler.getXu());
				sel.solverB();
				sel.subFromBVector(globalAssembler.getEu());
				sel.addToBVector(this.getCppXp());
				// Subtracting possibles dual variables previously set.
				sel.subFromBVector(globalAssembler.getNu());
	
				globalAssembler.setNu(sel.getBVector());
				globalAssembler.setXp();
				globalAssembler.update();
				
				IVector desl = globalAssembler.getX();
				IVector forc = globalAssembler.getE();
				double strainEnergy = (desl.dot(forc)) / 2;
				System.out.println("\nStrain Energy, 3rd step = " + strainEnergy + "\n");
				
//				integRadius = 0.04;
				interacIntegral = new computeInteractionIntegral(crackTipPoint, thetaCrack, integRadius, fractureModes, this.globalAssembler.getModel());
//				System.out.println("mode I SIF, 3rd step = " + interacIntegral.getInteractionIntegral().get(0));
//				System.out.println("mode II SIF, 3rd step = " + interacIntegral.getInteractionIntegral().get(1));
				System.out.println("mode I SIF, 3rd step = " + interacIntegral.getInteractionIntegralPlate().get(0));
				System.out.println("mode II SIF, 3rd step = " + interacIntegral.getInteractionIntegralPlate().get(1));
				
				stressMeth = new stressMethod(crackTipPoint, thetaCrack, listOfCrackTipElements, this.globalAssembler.getModel(), 0, 0.75);
//				System.out.println("\nmodeI SIF is, stress method " + stressMeth.getKI());
//				System.out.println("modeII SIF is, stress method " + stressMeth.getKII());
				System.out.println("\nmodeI SIF is, stress method " + stressMeth.getKiPlate());
				System.out.println("modeII SIF is, stress method " + stressMeth.getKiiPlate());
				
//				if (this.iterNumber > 1) {
//					if (listOfElement != null) {
//						for (int k = 0; k < listOfElement.size(); k++) {
//							System.out.println(listOfElement.get(k).getLabel());
//							for (int l = 0; l < listOfElement.get(k).getStateVariables().length; l++) {
//								System.out.print(listOfElement.get(k).getStateVariables()[l] + " ");
//							}
//							System.out.println("\n");
//						}
//					}
//				}
//				GFemElement e22 = ((GFemElement) globalAssembler.getModel().getElement("F4"));
//				double[] b0 = {0.5, 0.5, 0};
//				System.out.println(this.giveMeDisplacement(b0, e22));
				
	//			--------------------------------------------------------------------------------------
	//			***For geometric mesh with 10% and N4 (geo10N4.xml) with 50 elements
				System.out.println("\n\nGlobal stresses\n================");
				GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F312"));
				
				double[] b = {5.2, 20, 0};
				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E1051"));
//				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E332"));
				double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.15;
				e1 = ((GFemElement) localAssembler.getModel().getElement("E432"));
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.05;
				e1 = ((GFemElement) localAssembler.getModel().getElement("E434"));
//				e1 = ((GFemElement) localAssembler.getModel().getElement("E334"));
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.02;
				e1 = ((GFemElement) localAssembler.getModel().getElement("E435"));
//				e1 = ((GFemElement) localAssembler.getModel().getElement("E335"));
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.01;
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.005;
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.001;
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.0005;
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				b[0] = 5.0001;
				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
				abc = eGlobal.getPointDualInternalVariables(a, e1);
				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			
	////			--------------------------------------------------------------------------------------			
	////			***For geometric mesh with 10% and N4 (geo10N4.xml) 200 elements
	//			GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("E93"));
	//			
	//			double[] b = {7.95552, 0, 0};
	//			GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E3"));
	//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.986;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.992;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.994;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.995;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.996;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.997;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.9984;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99896;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99944;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E27"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				
				
	//			--------------------------------------------------------------------------------------			
	//			***For geometric mesh with 10% and N4 (geo10N4.xml) 800 elements
//				GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("E481"));
	//			
	//			double[] b = {7.95552, 0, 0};
	//			GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.986;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.992;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.994;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.995;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.996;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.997;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.9984;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99896;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99944;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99995;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E27"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				
				
	//			System.out.println("\nGlobal displacements\n=====================");
	//			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("E21"));
	//			b[0] = 10.0;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E7"));
	//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
	//			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("E26"));
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E6"));
	//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
	//			b[1] = 2.0;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E7"));
	//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
	//			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("E1"));
	//			b[1] = 10.0;
	//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
	//			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("E46"));
	//			b[1] = -10.0;
	//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, eGlobal));
				
				
	//			double[] b = {7.95552, 0, 0};
	//			GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.986;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.992;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.994;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E11"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.995;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.996;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.997;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.9984;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99896;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99944;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E19"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
	//			b[0] = 7.99995;
	//			e1 = ((GFemElement) localAssembler.getModel().getElement("E34"));
	//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
	//			abc = eGlobal.getPointDualInternalVariables(a, e1);
	//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				
////				--------------------------------------------------------------------------------------
//				System.out.println("\nGlobal stresses\n=====================");
////				***For plate with 16 elements
//				GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F4"));
////				GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F16"));
////				GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F63"));
//				
//				double[] b = {3.75, 5, 0};
//				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
////				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E29"));
////				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E61"));
//				double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.0;
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E28"));
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.5;
////				eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F64"));
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E26"));
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E63"));
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.75;
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E5"));
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E64"));
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E66"));
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.85;
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E65"));
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.90;
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.95;
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E3"));
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E64"));
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.97;
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.98;
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 4.99;
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//				b[0] = 5.0;
//				a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//				abc = eGlobal.getPointDualInternalVariables(a, e1);
//				System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
				
//				System.out.println("\nGlobal displacements\n=====================");
//				GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F16"));
////				eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F63"));
//				double[] b = {3.75, 5, 0};
////				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
//				GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E61"));
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.0;
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.5;
////				eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F64"));
//				e1 = ((GFemElement) localAssembler.getModel().getElement("E63"));
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.75;
//				e1 = ((GFemElement) localAssembler.getModel().getElement("E64"));
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E66"));
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.85;
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E65"));
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.9;
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.95;
////				e1 = ((GFemElement) localAssembler.getModel().getElement("E64"));
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.97;
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.98;
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 4.99;
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//				b[0] = 5.0;
//				System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
				
//			--------------------------------------------------------------------------------------
//			System.out.println("\nGlobal stresses\n=====================");
////			***For L-shape plate with 216 local elements
////			GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F16"));
//			GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F56"));
//			
//			double[] b = {0.375, 0.5, 0};
//			GFemElement e1 = ((GFemElement) localAssembler.getModel().getElement("E41"));
//			double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("y = " + b[1]);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
////			b[0] = 0.395;
////			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
////			abc = eGlobal.getPointDualInternalVariables(a, e1);
////			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.415;
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E42"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.44;
//			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F64"));
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E28"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.47;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.485;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E15"));
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E22"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.49;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.492;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.494;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.495;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.496;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.498;
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.499;
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//			b[0] = 0.50;
//			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//			abc = eGlobal.getPointDualInternalVariables(a, e1);
//			System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
////			
////			b[0] = 0.485;
////			b[1] = 0.725;
////			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F15"));
//////			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F61"));
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E38"));
////			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
////			abc = eGlobal.getPointDualInternalVariables(a, e1);
////			System.out.println("Stress, x = " + b[0] + ", y = " + b[1] + " is:---> " + abc);
////			b[0] = 0.15;
////			b[1] = 0.85;
////			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F6"));
//////			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F19"));
////			a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
////			abc = eGlobal.getPointDualInternalVariables(a);
////			System.out.println("Stress, x = " + b[0] + ", y = " + b[1] + " is:---> " + abc);
//			
//			System.out.println("\nGlobal displacements\n=====================");
////			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F16"));
//			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F56"));
////			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F63"));
//			b[0] = 0.375;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E61"));
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E41"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.415;
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E42"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.44;
//			eGlobal = ((GFemElement) globalAssembler.getModel().getElement("F64"));
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E63"));
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E28"));
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E4"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.47;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E64"));
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E66"));
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.485;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E65"));
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E22"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.49;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.492;
////			e1 = ((GFemElement) localAssembler.getModel().getElement("E64"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.494;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.496;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.498;
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E1"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.499;
//			e1 = ((GFemElement) localAssembler.getModel().getElement("E2"));
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
//			b[0] = 0.50;
//			System.out.println("Displacements at x = " + b[0] + " and y = " + b[1] + " is:---> " + this.giveMeDisplacement(b, e1));
				
			} else {
				Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
				while (it.hasNext()) {
					globalAssembler.initLoading();
					System.out.println("Solving for Load Combination " + loadCombination.getLabel());
					sel.setBVector(new IVector(globalAssembler.getSizeOfXp()));
					sel.setAMatrix(globalAssembler.getCpu());
					sel.setXVector(globalAssembler.getXu());
					sel.solverB();
					sel.subFromBVector(globalAssembler.getEu());
					sel.addToBVector(this.getCppXp());
					// Subtracting possibles dual variables previously set.
					sel.subFromBVector(globalAssembler.getNu());
					globalAssembler.setNu(sel.getBVector());
	
					globalAssembler.setXp();
					globalAssembler.update();
				}
			}
		}
	}

	/**
	 * Returns the Cup*Xp of global Assembler FemModel.
	 * <p>
	 * The data is stored in the same order of equations.<br>
	 * Ex.: CupXp[0] is related to equation -1.
	 * @return The Cup*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
	 */
	private IVector getCupXp() throws Exception {
		IMatrix cup = globalAssembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, globalAssembler.getXp());
		fed.negate();
		return (fed);
	}
	
	/**
	 * Returns the Cup*Xp of local Assembler FemModel.
	 * <p>
	 * The data is stored in the same order of equations.<br>
	 * Ex.: CupXp[0] is related to equation -1.
	 * @return The Cup*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
	 */
	private IVector getLocalCupXp() throws Exception {
		IMatrix cup = localAssembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, localAssembler.getXp());
		fed.negate();
		return (fed);
	}

	/**
	 * Returns the Cpp*Xp of this Assembler FemModel.
	 * <p>
	 * The data is stored in the same order of equations.<br>
	 * Ex.: CppXp[0] is related to equation -1.
	 * @return The Cpp*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
	 */
	private IVector getCppXp() throws Exception {
		IMatrix cpp = globalAssembler.getCpp();
		IVector fed = new IVector(cpp.getNumRow());
		fed.mul(cpp, globalAssembler.getXp());
		return (fed);
	}
	
	/**
	 * Returns the Cpp*Xp of localAssembler FemModel.
	 * <p>
	 * The data is stored in the same order of equations.<br>
	 * Ex.: CppXp[0] is related to equation -1.
	 * @return The Cpp*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
	 */
	private IVector getLocalCppXp() throws Exception {
		IMatrix cpp = localAssembler.getCpp();
		IVector fed = new IVector(cpp.getNumRow());
		fed.mul(cpp, localAssembler.getXp());
		return (fed);
	}

	/** {@inheritDoc} */
	@Override
	public void addObserver(Observer arg0) {
	}

	/** {@inheritDoc} */
	@Override
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}
	
	/** {@inheritDoc} */
	@Override
	public ValueCombination getRestraintCombination() {
		return restraintCombination;
	}

	/** {@inheritDoc} */
	@Override
	public void setLoadCombination(LoadCombination lc) {
		this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
		this.loadCombination = lc;
	}
	
	/** {@inheritDoc} */
	@Override
	public void setRestraintCombination(ValueCombination lc) {
		((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
		this.restraintCombination = lc;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BFSKirchhoffPlate || am instanceof CKZKirchhoffPlate || am instanceof CowperKirchhoffPlate
				|| am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis || am instanceof Line_1D || am instanceof Line_2D || 
				am instanceof Line_3D || am instanceof MZCKirchhoffPlate || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || 
				am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate || 
				am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
			return true;
		}
		return false;
	}

	/**
	 * @return GlobalSolvertupe
	 */
	public int getGlobalSolverType() {
		return GlobalSolverType;
	}

	/**
	 * @param GlobalSolverType GlobalSolverType
	 */
	public void setGlobalSolverType(int GlobalSolverType) {
		this.GlobalSolverType = GlobalSolverType;
	}
	
	/**
	 * @return LocalSolvertupe
	 */
	public int getLocalSolverType() {
		return LocalSolverType;
	}

	/**
	 * @param LocalSolverType LocalSolverType
	 */
	public void setLocalSolverType(int LocalSolverType) {
		this.LocalSolverType = LocalSolverType;
	}
	
	/**
	 * @return GlobalLocalSolvertupe
	 */
	public int getGlobalLocalSolverType() {
		return GlobalLocalSolverType;
	}

	/**
	 * @param solverType solverType
	 */
	public void setGlobalLocalSolverType(int GlobalLocalSolverType) {
		this.GlobalLocalSolverType = GlobalLocalSolverType;
	}
	
	/**
	 * @return GlobalLocalIterations
	 */
	public int getGlobalLocalIterations() {
		if (this.GlobalLocalIterations == 0) {
			this.GlobalLocalIterations = 1;
		}
		return GlobalLocalIterations;
	}

	/**
	 * @param globalLocalIterations globalLocalIterations
	 */
	public void setGlobalLocalIterations(int globalLocalIterations) {
		GlobalLocalIterations = globalLocalIterations;
	}
	
	public String getEnrichmentType() {
		return enrichmentType;
	}

	public void setEnrichmentType(String enrichmentType) {
		this.enrichmentType = enrichmentType;
	}

	public IPoint3d getCrackTipPoint() {
		return crackTipPoint;
	}

	public void setCrackTipPoint(IPoint3d crackTipPoint) {
		this.crackTipPoint = crackTipPoint;
	}

	/**
	 * @return the sel
	 */
	public LinearEquationSystems getSel() {
		return sel;
	}

	/**
	 * @param iM IMatrix
	 * @param m Matrix
	 */
	public void iMatrixToMatrix(IMatrix iM, Matrix m) {
		for (int i = 0; i < m.numRows(); i++) {
			for (int j = 0; j < m.numColumns(); j++) {
				if (iM.getElement(i, j) != 0) {
					m.set(i, j, iM.getElement(i, j));
				}
			}
		}
	}

	/**
	 * @param iV IVector
	 * @param v vector
	 */
	public void iVectorToVector(IVector iV, Vector v) {
		for (int i = 0; i < v.size(); i++) {
			if (iV.getElement(i) != 0) {
				v.set(i, iV.getElement(i));
			}
		}
	}
	
	/**
	 * @return path of the global file.
	 */
	public ArrayList<String> getLocalPath() {
		return localPath;
	}

	/**
	 * @param localPath path of global file.
	 */
	public void setLocalPath(ArrayList<String> localPath) {
		this.localPath = localPath;
	}
	
	/**
	 * @return globalEnrichedNodes.
	 */
	public ArrayList<String> getGlobalEnrichedNodes() {
		return globalEnrichedNodes;
	}

	/**
	 * @param globalEnrichedNodes globalEnrichedNodes.
	 */
	public void setGlobalEnrichedNodes(ArrayList<String> globalEnrichedNodes) {
		this.globalEnrichedNodes = globalEnrichedNodes;
	}
	
	/**
	 * @param localEnricherList localEnricherList.
	 */
	public void setLocalEnricher(ArrayList<String> localEnricherList) {
		this.localEnricherList = localEnricherList;
	}
	
	public ArrayList<String> getLocalEnricher() {
		return localEnricherList;
	}
	
	public ArrayList<Assembler> getLocalAssemblerList() {
		return localAssemblerList;
	}

	public void setLocalAssemblerList(ArrayList<Assembler> localAssemblerList) {
		this.localAssemblerList = localAssemblerList;
	}

	public String getGlobalPath() {
		return globalPath;
	}

	public void setGlobalPath(String globalPath) {
		this.globalPath = globalPath;
	}
	
	public ArrayList<LoadCombination> getLoadCombinationList() {
		return loadCombinationList;
	}

	public void setLoadCombinationList(ArrayList<LoadCombination> loadCombinationList) {
		this.loadCombinationList = loadCombinationList;
	}

	public void addLoadCombinationList(LoadCombination loadCombination) {
		this.loadCombinationList.add(loadCombination);
	}
	
	public ArrayList<ValueCombination> getRestraintCombinationList() {
		return restraintCombinationList;
	}

	public void setRestraintCombinationList(ArrayList<ValueCombination> restraintCombinationList) {
		this.restraintCombinationList = restraintCombinationList;
	}
	
	public void addRestraintCombinationList(ValueCombination restraintCombination){
		this.restraintCombinationList.add(restraintCombination);
	}
	
public ArrayList<ArrayList<String>>  getFatherInfo(Assembler localAssembler, ArrayList<ArrayList<String>> fatherInfo){
		
		ArrayList<String> elementsLocked = new ArrayList<String>();
		
		for(int i=0; i<fatherInfo.size(); i++){
			elementsLocked.add(fatherInfo.get(i).get(0));
		}
		
//		ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
		
		for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {
			
			//setting the local model name in a certain local element
			String localName = localAssembler.getModel().getLabel();
			((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_NAME", localName);
			
			//getting the global element for a certain local element
			String fatherElementLabel = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(i)).getElementValues("GLOBAL_ELEMENT")).getLabel();
		
			boolean createLine = true;
			if (fatherInfo.size() != 0) {
				createLine = true;
				for (int j = 0; j < fatherInfo.size(); j++) { //!
					
					if (fatherInfo.get(j).get(0) == fatherElementLabel) {
						
						//verifica se � um dos elementos locked
						boolean locked = false;
						for(int k=0; k<elementsLocked.size(); k++){
							if(fatherElementLabel == elementsLocked.get(k)){
								locked = true; 
							}
						}	
							
						//se n�o for um dos elementos locked
						if (locked == false) {
							fatherInfo.get(j).add(localAssembler.getModel().getElementsList().get(i).getLabel());
						}
						
						createLine = false;

					} 
				}
				
				if (createLine) {
					ArrayList<String> newLine = new ArrayList<String>();
					newLine.add(fatherElementLabel);
					newLine.add(localAssembler.getModel().getElementsList().get(i).getLabel());
					fatherInfo.add(newLine);
				}
			}
			if (fatherInfo.size() == 0) {
				ArrayList<String> newLine = new ArrayList<String>();
				newLine.add(fatherElementLabel);
				newLine.add(localAssembler.getModel().getElementsList().get(i).getLabel());
				fatherInfo.add(newLine);
			}
		}
		
		return fatherInfo;
	}
	
@SuppressWarnings("unchecked")
public ArrayList<ArrayList<String>>  getFatherInfo() {
	
	    ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
	    ArrayList<ArrayList<Element>> fatherInfoElm = new ArrayList<ArrayList<Element>>();
	
		for (int i = 0; i < this.localAssemblerList.size(); i++) {
			
			Assembler localAssembler = this.localAssemblerList.get(i);
			
			ArrayList<String> elementsLocked = new ArrayList<String>();
			ArrayList<Integer> elementsLockedDiv = new ArrayList<Integer>();
			int contElm = 0;
			
			//after each local model the elements locked are actualized
			for (int j = 0; j < fatherInfo.size(); j++) {
				elementsLocked.add(fatherInfo.get(j).get(0));
			}
			
			for (int j = elementsLockedDiv.size(); j < fatherInfo.size(); j++){
				elementsLockedDiv.add(fatherInfo.get(j).size()-1);
			}
			
			for (int j = 0; j < localAssembler.getModel().getNumberOfElements(); j++) {
				
				//setting the local model name from the current element
				String localName = localAssembler.getModel().getLabel();
				((GFemElement) localAssembler.getModel().getElementsList().get(j)).setElementValues("LOCAL_NAME", localName);
				
				//getting the global element from the current element
				Element fatherElement = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(j)).getElementValues("GLOBAL_ELEMENT"));
				String fatherElementLabel = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(j)).getElementValues("GLOBAL_ELEMENT")).getLabel();
			
				boolean createLine = true;
				if (fatherInfo.size() != 0) {
					createLine = true;
					for (int k = 0; k < fatherInfo.size(); k++) { //!
						
						if (fatherInfo.get(k).get(0) == fatherElementLabel) {
							
							//verifica se � um dos elementos locked
							boolean locked = false;
							for(int m=0; m<elementsLocked.size(); m++){
								if(fatherElementLabel == elementsLocked.get(m)){
									locked = true; 
									int numDiv = elementsLockedDiv.get(m);
									while(contElm<numDiv){
										Element mainElementTwin = fatherInfoElm.get(k).get(contElm+1);
										((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(localAssembler.getModel().getElementsList().get(j));
										contElm++;	
									}
									if(contElm==numDiv) {
										contElm = 0;
									}
								}
							}	
								
							//se n�o for um dos elementos locked
							if (locked == false) {
								fatherInfo.get(k).add(localAssembler.getModel().getElementsList().get(j).getLabel());
								fatherInfoElm.get(k).add(localAssembler.getModel().getElementsList().get(j));
								
								//Element mainElementTwin = fatherInfoElm.get(k).get(contElm);
								Element mainElementTwin = localAssembler.getModel().getElementsList().get(j);
								if(((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))!=null){
									((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(localAssembler.getModel().getElementsList().get(j));
								} else {
									ArrayList<Element> createMainTwin = new ArrayList<Element>();
									createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
									localAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
								}
								
							}
							
							createLine = false;

						} 
					}
					
					if (createLine) {
						ArrayList<String> newLine = new ArrayList<String>();
						ArrayList<Element> newLineElm = new ArrayList<Element>();
						
						newLine.add(fatherElementLabel);
						newLineElm.add(fatherElement);
						
						newLine.add(localAssembler.getModel().getElementsList().get(j).getLabel());
						newLineElm.add(localAssembler.getModel().getElementsList().get(j));
						
						ArrayList<Element> createMainTwin = new ArrayList<Element>();
						createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
						localAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
						
						fatherInfo.add(newLine);
						fatherInfoElm.add(newLineElm);
					}
				}
				if (fatherInfo.size() == 0) {
					ArrayList<String> newLine = new ArrayList<String>();
					ArrayList<Element> newLineElm = new ArrayList<Element>();
					
					newLine.add(fatherElementLabel);
					newLineElm.add(fatherElement);
					
					newLine.add(localAssembler.getModel().getElementsList().get(j).getLabel());
					newLineElm.add(localAssembler.getModel().getElementsList().get(j));
					
					ArrayList<Element> createMainTwin = new ArrayList<Element>();
					createMainTwin.add(localAssembler.getModel().getElementsList().get(j));
					localAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
					
					fatherInfo.add(newLine);
					fatherInfoElm.add(newLineElm);
					
				}
			}
		}

		return fatherInfo;
	}
/**
 * Creating GL.
 */	
public void createGLDofs() {
	// creating a GlobalLocalEnrichment object and setting on GlobalModel
	EnrichmentType enrichGL = null;
	if (this.enrichmentType == null) {
		//default one
		enrichGL = new GlobalLocalEnrichment();
		enrichGL.setLabel("GlobalLocalEnrichment");
	} else if (this.enrichmentType.equals("SGFEMgl")) {
		enrichGL = new StableGlobalLocalEnrichment();
		enrichGL.setLabel("StableGlobalLocalEnrichment");
		((StableGlobalLocalEnrichment)enrichGL).setModel((GFemModel) this.localAssembler.getModel());
	} else if (this.enrichmentType.equals("GFEMgl")) {
		enrichGL = new GlobalLocalEnrichment();
		enrichGL.setLabel("GlobalLocalEnrichment");
	}

	((GFemModel) this.globalAssembler.getModel()).add(enrichGL);
	
	GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
	IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
	int problemDimension = cN.getNumCol();

	for (int k = 0; k < this.globalAssembler.getModel().getNumberOfNodes(); k++) {
		for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {
			if (this.globalAssembler.getModel().getNodesList().get(k).getLabel().equals(this.globalEnrichedNodes.get(m))) {
				// add gl enrichment
				ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
				enrichmentArray.add(enrichGL);

				Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));

				if (problemDimension == 2) {
					if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1");
						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2");
						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
						
						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3");
						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
					} else {
						// add new dofs
						// int numberOfFEMDofs =
						// fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()
						// -
						// fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1");
						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
	
						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2");
						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
					}
				
				} else if (problemDimension == 3) {
					// add new dofs
					// int numberOfFEMDofs =
					// fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()
					// -
					// fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
					((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1");
					((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
					((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
					((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

					((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2");
					((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
					((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
					((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
					
					((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3");
					((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
					((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
					((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
				}

				StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("LOCAL_ENRICHER"));
				localEnricher.addPointValue(this.localEnricherList.get(m));

				enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
			}
		}
	}
}

@SuppressWarnings("unchecked")
public void eraseGFemGlobalDofs(){
	
	GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
	IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
	int problemDimension = cN.getNumCol();
	listOfElement = new ArrayList<GFemElement>();

	for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {
		for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
			if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
				Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));
				
				ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing the enrichment matrix
				int numberOfEnrichTypes = enrichmentArray.size();
				
				GFemElement auxElemGlobal = null;
				boolean stop = false;
				for (int k = 0; k < this.globalAssembler.getModel().getElementsList().size(); k++) {
					for (int l = 0; l < this.globalAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {
						if (this.globalAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode().equals(currentNode)) {
							auxElemGlobal = (GFemElement) this.globalAssembler.getModel().getElementsList().get(k);
							stop = true;
							break;
						}
					}
					if (stop) {
						break;
					}
				}
				
				ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS")).listIterator();
				stop = false;
				GFemElement auxElement = null;
				do {
					auxElement = le.next();
					for (int k = 0; k < auxElement.getIncidence().size(); k++) {
						double x = currentNode.getCoords()[0];
						double y = currentNode.getCoords()[1];
						double z = currentNode.getCoords()[2];
						if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x && 
								auxElement.getIncidence().get(k).getNode().getCoords()[1] == y &&
									auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
							stop = true;
							break;
						}
					}
				} while(le.hasNext() && !stop);
				
				IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);
				int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
				DoublePointValues stateVariable = new DoublePointValues();
				
				if(numberOfEnrichTypes == 1) {
					//this node has only globalLocal enrichment function
					if (problemDimension == 2) {
						if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
							StringPointValues newDofLabel = new StringPointValues();
							newDofLabel.addPointValue("W");
							newDofLabel.addPointValue("Rx");
							newDofLabel.addPointValue("Ry");
							currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
							BooleanPointValues newRestraints = new BooleanPointValues();
							newRestraints.addPointValue(false);
							newRestraints.addPointValue(false);
							newRestraints.addPointValue(false);
							currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
							ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
							currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
						} else {
							StringPointValues newDofLabel = new StringPointValues();
							newDofLabel.addPointValue("dx");
							newDofLabel.addPointValue("dy");
							currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
							BooleanPointValues newRestraints = new BooleanPointValues();
							newRestraints.addPointValue(false);
							newRestraints.addPointValue(false);
							currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
							ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
							currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
							
							double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
							// nodal enriched displacement
							double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
							double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
							stateVariable.addDoublePointValue(0, finalNodalDisp);						
							
							//2nd dof
							stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
							glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
							finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
							stateVariable.addDoublePointValue(1, finalNodalDisp);
							
							currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
//							((DoublePointValues) currentNode.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(finalNodalDisp1);
//							currentNode.setNodeValues(Node.STATE_VARIABLE, finalNodalDisp);
//							currentNode.addNodeValues("STATE_VARIABLE", stateVariable);
							
							for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
								currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
							}
						}
					}
					if (problemDimension == 3) {
						StringPointValues newDofLabel = new StringPointValues();
						newDofLabel.addPointValue("dx");
						newDofLabel.addPointValue("dy");
						newDofLabel.addPointValue("dz");
						currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
						BooleanPointValues newRestraints = new BooleanPointValues();
						newRestraints.addPointValue(false);
						newRestraints.addPointValue(false);
						newRestraints.addPointValue(false);
						currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
						ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
						currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
					}
				} else {
					StringPointValues newDofLabel = new StringPointValues();
					//there are other enrichment types along with globalLocal enrichment for this node
					if (problemDimension == 2) {
						if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
							newDofLabel.addPointValue("W");
							newDofLabel.addPointValue("Rx");
							newDofLabel.addPointValue("Ry");
							for (int k = 3; k < numberOfNodalDofLabels; k++) {
								if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1") && 
										!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2") &&
										!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3")) {
									newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
								}
							}
							
//							currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
//							BooleanPointValues newRestraints = new BooleanPointValues();
//							for (int k = 0; k < newDofLabel.getSize(); k++) { 
//								newRestraints.addPointValue(false);
//							}
////							newRestraints.addPointValue(false);
////							newRestraints.addPointValue(false);
//							currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
//							ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
//							for (int k = 0; k < numberOfEnrichTypes; k++) {
//								if (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichment") &&
//										!enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment")) {
//									newEnrichmentArray.add(enrichmentArray.get(k));
//								}
//							}
//							currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
						} else {
							newDofLabel.addPointValue("dx");
							newDofLabel.addPointValue("dy");
							for (int k = 2; k < numberOfNodalDofLabels; k++) {
								if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1") && 
										!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2") &&
										!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3")) {
									newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
								}
							}
							currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
							
						}
					}
					if (problemDimension == 3) {
						newDofLabel.addPointValue("dx");
						newDofLabel.addPointValue("dy");
						newDofLabel.addPointValue("dz");
						for (int k = 3; k < numberOfNodalDofLabels; k++) {
							if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1") && 
									!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2") &&
									!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3")) {
								newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
							}
						}
					}
					BooleanPointValues newRestraints = new BooleanPointValues();
					for (int k = 0; k < newDofLabel.getSize(); k++) { 
						newRestraints.addPointValue(false);
					}
					currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
					ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
					for (int k = 0; k < numberOfEnrichTypes; k++) {
						if (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichment") &&
								!enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment")) {
							newEnrichmentArray.add(enrichmentArray.get(k));
						}
					}
					currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
				}
				
				if (listOfElement.size() == 0) {
					listOfElement.add(auxElemGlobal);
				} else {
					for (int k = 0; k < listOfElement.size(); k++) {
						if (!listOfElement.get(k).getLabel().equals(auxElemGlobal.getLabel())) {
							listOfElement.add(auxElemGlobal);
						}
					}
				}
			}
		}
	}
	for (int k = 0; k < listOfElement.size(); k++) {
		System.out.println(listOfElement.get(k).getLabel());
		for (int l = 0; l < listOfElement.get(k).getStateVariables().length; l++) {
			System.out.print(listOfElement.get(k).getStateVariables()[l] + " ");
		}
		System.out.println("\n");
	}
}

@SuppressWarnings("unchecked")
public void updateGLNodalDisplacement () {
	GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
	IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
	int problemDimension = cN.getNumCol();
	
	for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {
		for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
			if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
				Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));
				
				GFemElement auxElemGlobal = null;
				boolean stop = false;
				for (int k = 0; k < this.globalAssembler.getModel().getElementsList().size(); k++) {
					for (int l = 0; l < this.globalAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {
						if (this.globalAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode().equals(currentNode)) {
							auxElemGlobal = (GFemElement) this.globalAssembler.getModel().getElementsList().get(k);
							stop = true;
							break;
						}
					}
					if (stop) {
						break;
					}
				}
				
				ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS")).listIterator();
				stop = false;
				GFemElement auxElement = null;
				do {
					auxElement = le.next();
					for (int k = 0; k < auxElement.getIncidence().size(); k++) {
						double x = currentNode.getCoords()[0];
						double y = currentNode.getCoords()[1];
						double z = currentNode.getCoords()[2];
						if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x && 
								auxElement.getIncidence().get(k).getNode().getCoords()[1] == y &&
									auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
							stop = true;
							break;
						}
					}
				} while(le.hasNext() && !stop);
				
				IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);
				
				int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
				DoublePointValues stateVariable = new DoublePointValues();
				if (problemDimension == 2) {
					if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
						if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
							//1st dof
							//nodal displacement
							double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
							// nodal enriched displacement
							double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
							double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
							stateVariable.addDoublePointValue(0, finalNodalDisp);						
							
							//2nd dof
							stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
							glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
							finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
							stateVariable.addDoublePointValue(1, finalNodalDisp);
							
							//3rd dof
							stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
							// nodal enriched displacement
							glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
							finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
							stateVariable.addDoublePointValue(2, finalNodalDisp);
							
							currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
							
							for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
								currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
							}
						}
					} else {
						if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
							//1st dof
							//nodal displacement
							double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
							// nodal enriched displacement
							double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
							double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
							stateVariable.addDoublePointValue(0, finalNodalDisp);						
							
							//2nd dof
							stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
							glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
							finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
							stateVariable.addDoublePointValue(1, finalNodalDisp);
							
							currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
							
							for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
								currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
							}
						}
					}
				}
				if (problemDimension == 3) {
					if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
						//1st dof
						//nodal displacement
						double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
						// nodal enriched displacement
						double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
						double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
						stateVariable.addDoublePointValue(0, finalNodalDisp);						
						
						//2nd dof
						stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
						glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
						finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
						stateVariable.addDoublePointValue(1, finalNodalDisp);
						
						//3rd dof
						stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
						// nodal enriched displacement
						glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
						finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
						stateVariable.addDoublePointValue(2, finalNodalDisp);
						
						currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
						
						for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
							currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
						}
					}
				}			
			}
		}
	}
}
@SuppressWarnings({ "unchecked", "static-access" })
public void setLocalInGlobal (ArrayList<ArrayList<String>> fatherInfo){
	//percorre elementos do modelo global
	for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
		GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
		//Informing that now we are in step 3 analysis
		fatherElement.setElementValues(fatherElement.STEP_GL, 3);
		
		//Informing who are the sonElement to the fatherElements
		
		//percorre o fatherInfo pra ver se o elemento � enriquecido
		for (int j = 0; j < fatherInfo.size(); j++) {
			//se o elemento deve ser enriquecido eu descubro qual s�o os filhos
			if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
				//removendo o primeiro elemento da lista - sobra s� os elementos filhos
				fatherInfo.get(j).remove(0);
				if (this.iterNumber == 1) {
					((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
				}
				//
				//depois de descobrir o label dos filhos eu busco os filhos atrav�s dos v�rios modelos locais
				ArrayList<String> sonListString = fatherInfo.get(j);
				ArrayList<Element> sonListElement = this.stringToElement(sonListString);
				
				for (int m = 0; m < sonListElement.size(); m++) {
					((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
				}
			}	
		}		
	}
}
	
/**
 * @param removeFatherInfo info.
 */
@SuppressWarnings({ "unchecked", "static-access" })
public void removeLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
	// percorre elementos do modelo global
	for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
		GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
		// Informing that now we are in step 3 analysis
		fatherElement.setElementValues(fatherElement.STEP_GL, 2);

		// Informing who are the sonElement to the fatherElements

		// percorre o fatherInfo pra ver se o elemento � enriquecido
		for (int j = 0; j < fatherInfo.size(); j++) {
			// se o elemento deve ser enriquecido eu descubro qual s�o os
			// filhos
			if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
				// removendo o primeiro elemento da lista - sobra s� os
				// elementos filhos
				fatherInfo.get(j).remove(0);
				((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
				//
				// depois de descobrir o label dos filhos eu busco os filhos
				// atrav�s dos v�rios modelos locais
//					ArrayList<String> sonListString = fatherInfo.get(j);
//					ArrayList<Element> sonListElement = this.stringToElement(sonListString);

//					for (int m = 0; m < sonListElement.size(); m++) {
//						((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
//					}
			}
		}
	}
}

@SuppressWarnings("unchecked")
public void setStepGLForFather(ArrayList<ArrayList<String>> fatherInfo){
	// percorre elementos do modelo global
	for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
		GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
		//Informing that now we are in step 3 analysis
		fatherElement.setElementValues(fatherElement.STEP_GL, 2);
		
		//Informing who are the sonElement to the fatherElements
		
		//percorre o fatherInfo pra ver se o elemento � enriquecido
		for (int j = 0; j < fatherInfo.size(); j++) {
			//se o elemento deve ser enriquecido eu descubro qual s�o os filhos
			if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
				//removendo o primeiro elemento da lista - sobra s� os elementos filhos
				fatherInfo.get(j).remove(0);
				//
				//depois de descobrir o label dos filhos eu busco os filhos atrav�s dos v�rios modelos locais
				ArrayList<String> sonListString = fatherInfo.get(j);
				ArrayList<Element> sonListElement = this.stringToElement(sonListString);
				
				for (int m = 0; m < sonListElement.size(); m++) {
					((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
				}
			}	
		}		
	}
}
	
	public ArrayList<Element> stringToElement (ArrayList<String> sonListString){
		ArrayList<Element> sonListElement = new ArrayList<Element>();
		for (int i = 0; i < sonListString.size(); i++){
			for (int j = 0; j < this.localAssemblerList.size(); j++){
				for (int k = 0; k < this.localAssemblerList.get(j).getModel().getElementsList().size(); k++){
					if(sonListString.get(i) == this.localAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()){
						sonListElement.add(this.localAssemblerList.get(j).getModel().getElementsList().get(k));
					}
				}
			}
		}
		return sonListElement;
	}
	
	//b is global coordinate and e1 is the element where global coordinate lies on that
	@SuppressWarnings("static-access")
	public IVector giveMeDisplacement (double[] b , GFemElement e1){
		GFemElement e2 = e1;
		if (((GFemElement) e1).isStep3()) {
			e2 = ((GFemElement) e1.getElementValues("GLOBAL_ELEMENT"));
			e2.setElementValues(e2.STEP_GL , 2);
		}
		double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
		double[] nodalDisplacementOnDouble = e1.getStateVariables();
		IVector displacement = null;
		IMatrix shapeFunction = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
		IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
		IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
		IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
		int problemDimension = cN.getNumCol();
		//
		if (problemDimension == 2) {
			if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
				displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);	
			//
			} else {
				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
				}
				IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
				displacement = shapeF.mulDiagonal(nodalDisplacement);
			}
		} else if (problemDimension == 3) {
			IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
			displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
		}
		if (((GFemElement) e1).isStep3()) {
			e2.setElementValues(e2.STEP_GL , 3);
		}
		return displacement;
	}
}