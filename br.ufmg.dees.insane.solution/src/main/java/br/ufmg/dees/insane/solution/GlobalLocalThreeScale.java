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
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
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
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichmentThreeScale;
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
 * A class representing a Linear Solver using a three-scale Global-Local strategy.
 * @author Mohammad Malekan, Felicio Bruzzi
 * @since July 2016, last modified April 2017
 */
public class GlobalLocalThreeScale extends GlobalLocal implements Observer, Serializable {
	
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
	private int SubLocalSolverType;
	private int GlobalLocalIterations;
  private int iterNumber;
  private int iterNumberSubLoc;
	private ArrayList<String> globalEnrichedNodes;
	// if information "0" local comes from global element
	private ArrayList<String> localEnricherList;
	private String enrichmentType;
	private IPoint3d crackTipPoint;
	//Sub-local
	private Assembler subLocalAssembler;
	private ArrayList<Assembler> subLocalAssemblerList;
	//private String subLocalPath;
	private ArrayList<String> subLocalPath;
	//private ArrayList<Integer> localElements;
	private ArrayList<String> localEnrichedNodes;
	// if information "0" subLocal comes from local element
	private ArrayList<String> subLocalEnricherList;
	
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
		if (this.iterNumber == 1) {
      asb.init();
    }
	}
	
	/** {@inheritDoc} */
	public void setSubLocalAssembler(Assembler asb) {
		this.subLocalAssembler = asb;
		if (this.iterNumberSubLoc == 1) {
      asb.init();
    }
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
		
	  this.crackTipPoint = new IPoint3d(250, 20, 0);
		//solving global problem
		if (globalAssembler.getSizeOfXu() != 0) {
			System.out.println("\nSolving Global, 1st step");

			//begin - init global elements in GFemElement
			for (int i = 0; i < globalAssembler.getModel().getNumberOfElements(); i++) {
				ArrayList<Element> localElements = new ArrayList<Element>();
				localElements.add(globalAssembler.getModel().getElementsList().get(i));				
				((GFemElement) globalAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
				((GFemElement) globalAssembler.getModel().getElementsList().get(i)).setElementValues("SUB_LOCAL_ELEMENTS", localElements);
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
			
			// Choice of the solver:
			long startTime = System.currentTimeMillis();
			if (this.GlobalSolverType == 1) { // Cholesky method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (this.GlobalSolverType == 2) { // Crout method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (this.GlobalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (this.GlobalSolverType == 4) { // Babuska Method with PCCG
        sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());

			}  else if (this.GlobalSolverType == 200) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));

			} else if (this.GlobalSolverType == 201) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));
			} else {
				sel.croutSolver();
			}
			long endTime = System.currentTimeMillis();
			System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");
			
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
			
			IVector desl = globalAssembler.getXu();
			IVector forc = globalAssembler.getFp();
			double strainEnergy = (desl.dot(forc)) / 2;
			System.out.println("Strain Energy, 1st step = " + strainEnergy);
			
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
      System.out.println("----  Global-Local iteration number " + String.format("%02d", this.iterNumber) + "   ----");
      System.out.println("---------------------------------------------");
      
      if (this.iterNumber > 1) {
         this.eraseGFemGlobalDofs();
      }
  		for (int j = 0; j < localAssemblerList.size(); j++) {
  			int locNum = j + 1;
  			System.out.println("\nSolving Local, 2nd step\nLocal problem number " + locNum);
  			
  			this.setLocalAssembler(localAssemblerList.get(j));
  
  			//LOCAL PROBLEM
  			if (localAssembler.getSizeOfXu() != 0) {
  				for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {
  					ArrayList<Element> localElements = new ArrayList<Element>();
  					localElements.add(localAssembler.getModel().getElementsList().get(i));				
  					((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
  					((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("SUB_LOCAL_ELEMENTS", localElements);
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
  					// getting element with label e
  					Element e = globalAssembler.getModel().getElement(s);
  					// putting information inside the local element
  					localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
  					localElements.get(i).setElementValues("GLOBAL_ELEMENT_LABEL", e.getLabel());
  				}
  				//
          if (this.iterNumber > 1) {
            for (int i = 0; i < localAssembler.getModel().getElementsList().size(); i++) {
              GFemElement fatherElem = (GFemElement) localAssembler.getModel().getElementsList().get(i).getElementValues("GLOBAL_ELEMENT");
              fatherElem.setElementValues(fatherElem.STEP_GL, 2);
            }
          }
          //
  
  				sel.setBVector(new IVector(localAssembler.getSizeOfXu()));
  				IVector v = localAssembler.getNp();
  				sel.addToBVector(v);
  				sel.addToBVector(localAssembler.getEp());
  				sel.addToBVector(this.getLocalCupXp());
  				IMatrix cuu = localAssembler.getCuu();
  				sel.setAMatrix(cuu);
  				
  				// Choice of the solver:
  				if (this.LocalSolverType == 1) { // Cholesky method
  					sel.choleskySolver(cuu, sel.getBVector());
  
  				} else if (this.LocalSolverType == 2) { // Crout method
  					sel.croutSolver(cuu, sel.getBVector());
  
  				} else if (this.LocalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
  					sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
  
  				} else if (this.LocalSolverType == 4) { // Babuska Method with PCCG
  	        sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
  
  				} else if (this.LocalSolverType == 200) { // SuiteSparse
  					double[] w = new double[sel.getBVector().getSize()];
  					w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
  					sel.setXVector(new IVector(w));
  
  				} else if (this.LocalSolverType == 201) { // SuiteSparse
  					double[] w = new double[sel.getBVector().getSize()];
  					w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
  					sel.setXVector(new IVector(w));
  				} else {
  					sel.croutSolver();
  				}
  
  				localAssembler.setXu(sel.getXVector());
  				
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
  				
  				IVector desl = localAssembler.getXu();
  				//Internal forces
  				IVector forc = localAssembler.getFp();
  				double strainEnergy = (desl.dot(forc)) / 2;
  				System.out.println("Strain Energy, 2nd step = " + strainEnergy);				
  				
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
  				
  			//=================================================================================================
  			//starting of sub-local problems
  			for (int glIterSubLoc = 0; glIterSubLoc < this.getGlobalLocalIterations(); glIterSubLoc++) {
  	      this.iterNumberSubLoc = glIterSubLoc + 1;
  	      System.out.println("\n---------------------------------------------");
  	      System.out.println("---  Local-SubLocal iteration number " + String.format("%02d", this.iterNumberSubLoc) + "   ---");
  	      System.out.println("---------------------------------------------");
  	      
  	      if (this.iterNumberSubLoc > 1) {
  	         this.eraseGFemGlobalDofSubLocal();
  	      }
    			for (int k = 0; k < subLocalAssemblerList.size(); k++) {
    				int subLocNum = k + 1;
    				System.out.println("\nSolving Sub-Local, 2nd step\nSub-Local problem number " + subLocNum);
    				
    				this.setSubLocalAssembler(subLocalAssemblerList.get(k));
    
    				//LOCAL PROBLEM
    				if (subLocalAssembler.getSizeOfXu() != 0) {
    					for (int i = 0; i < subLocalAssembler.getModel().getNumberOfElements(); i++) {
    						ArrayList<Element> localElements = new ArrayList<Element>();
    						localElements.add(subLocalAssembler.getModel().getElementsList().get(i));
    						((GFemElement) subLocalAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
    						((GFemElement) subLocalAssembler.getModel().getElementsList().get(i)).setElementValues("SUB_LOCAL_ELEMENTS", localElements);
    					}	
    					//end - creating ArrayList with labels
    					
    					subLocalAssembler.addLoading(this.loadCombinationList.get(j));
    					if ((subLocalAssembler instanceof GFemAssembler) && (this.restraintCombinationList.get(j) != null))  {
    						((GFemAssembler) subLocalAssembler).addRestraints(restraintCombinationList.get(j));
    					}
    					
    					//setting information from global elements to local elements
    					ArrayList<Element> localElements = subLocalAssembler.getModel().getElementsList();
    					for (int i = 0; i < localElements.size(); i++) {
    						String s = ((String) localElements.get(i).getElementValues("SUB_GLOBAL_ELEMENT_LABEL"));
    						// getting element with label e
    						Element e = localAssembler.getModel().getElement(s);
    						// putting information inside the local element
    						localElements.get(i).setElementValues("SUB_GLOBAL_ELEMENT", e);
    						localElements.get(i).setElementValues("SUB_GLOBAL_ELEMENT_LABEL", e.getLabel());
    					}
    					//
              if (this.iterNumberSubLoc > 1) {
                for (int i = 0; i < subLocalAssembler.getModel().getElementsList().size(); i++) {
                  GFemElement fatherElem = (GFemElement) subLocalAssembler.getModel().getElementsList().get(i).getElementValues("SUB_GLOBAL_ELEMENT");
                  fatherElem.setElementValues(fatherElem.STEP_GL_SUB, 2);
                }
              }
              //
              
    					sel.setBVector(new IVector(subLocalAssembler.getSizeOfXu()));
    					IVector v = subLocalAssembler.getNp();
    					sel.addToBVector(v);
    					sel.addToBVector(subLocalAssembler.getEp());
    					sel.addToBVector(this.getSubLocalCupXp());
    					IMatrix cuu = subLocalAssembler.getCuu();
    					sel.setAMatrix(cuu);
    					
    					// Choice of the solver:
    					if (this.SubLocalSolverType == 1) { // Cholesky method
    						sel.choleskySolver(cuu, sel.getBVector());
    
    					} else if (this.SubLocalSolverType == 2) { // Crout method
    						sel.croutSolver(cuu, sel.getBVector());
    
    					} else if (this.SubLocalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
    						sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
    
    					} else if (this.SubLocalSolverType == 4) { // Babuska Method with PCCG
    		        sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
    
    					} else if (this.SubLocalSolverType == 200) { // SuiteSparse
    						double[] w = new double[sel.getBVector().getSize()];
    						w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
    						sel.setXVector(new IVector(w));
    
    					} else if (this.SubLocalSolverType == 201) { // SuiteSparse
    						double[] w = new double[sel.getBVector().getSize()];
    						w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
    						sel.setXVector(new IVector(w));
    					} else {
    						sel.croutSolver();
    					}
    
    					subLocalAssembler.setXu(sel.getXVector());
    					
    					sel.setAMatrix(subLocalAssembler.getCpu());
    					sel.setXVector(subLocalAssembler.getXu());
    					sel.solverB();
    					sel.subFromBVector(subLocalAssembler.getEu());
    					sel.addToBVector(this.getSubLocalCppXp());
    					// Subtracting possibles dual variables previously set.
    					sel.subFromBVector(subLocalAssembler.getNu());
    
    					subLocalAssembler.setNu(sel.getBVector());
    					subLocalAssembler.setXp();
    					subLocalAssembler.update();
    					
    					IVector desl = subLocalAssembler.getXu();
    					//Internal forces
    					IVector forc = subLocalAssembler.getFp();
    					double strainEnergy = (desl.dot(forc)) / 2;
    					System.out.println("Strain Energy, 2nd step from sub-local approach = " + strainEnergy);				
    					
    				} else {
    					Iterator<LoadCombination> it = this.subLocalAssembler.getModel().getLoadCombinationsList().iterator();
    					while (it.hasNext()) {
    						subLocalAssembler.initLoading();
    						System.out.println("Solving for Load Combination " + loadCombination.getLabel());
    						sel.setBVector(new IVector(subLocalAssembler.getSizeOfXp()));
    						sel.setAMatrix(subLocalAssembler.getCpu());
    						sel.setXVector(subLocalAssembler.getXu());
    						sel.solverB();
    						sel.subFromBVector(subLocalAssembler.getEu());
    						sel.addToBVector(this.getCppXp());
    						// Subtracting possibles dual variables previously set.
    						sel.subFromBVector(subLocalAssembler.getNu());
    						subLocalAssembler.setNu(sel.getBVector());
    
    						subLocalAssembler.setXp();
    						subLocalAssembler.update();
    					}
    				}
    			}

    			ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
    			fatherInfo = this.getFatherInfo2();    			
    			this.setLocalInGlobal2(fatherInfo);    			
    			this.createGLDofSubLocal();
    			
    			localAssembler.numberEquations();
    			// rps
    			if (localAssembler instanceof GFemAssemblerSparse) { // createGLDofs() changes the sparse pattern. Thus, rebuild it. 
    				((GFemAssemblerSparse) localAssembler).setSparseDS();
    			}
    			
    			//Back to local
    			if (localAssembler.getSizeOfXu() != 0) {
    				System.out.println("\n\nSolving Local-SubLocal, 3rd step");
    				
    				sel.setBVector(new IVector(localAssembler.getSizeOfXu()));
    				localAssembler.addLoading(loadCombination);
    				if ((localAssembler instanceof GFemAssembler) && (this.restraintCombination != null))  {
    					((GFemAssembler) localAssembler).addRestraints(restraintCombination);
    				}
    				
    				IVector v = localAssembler.getNp();
    				sel.addToBVector(v);
    				sel.addToBVector(localAssembler.getEp());
    				sel.addToBVector(this.getLocalCupXp());
    				IMatrix cuu = localAssembler.getCuu();
    				sel.setAMatrix(cuu);
    				
    				// Choice of the solver:
    				if (this.LocalSolverType == 1) { // Cholesky method
    					sel.choleskySolver(cuu, sel.getBVector());
    
    				} else if (this.LocalSolverType == 2) { // Crout method
    					sel.croutSolver(cuu, sel.getBVector());
    
    				} else if (this.LocalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
    					sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
    
    				} else if (this.LocalSolverType == 4) { // Babuska Method with PCCG
    	        sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
    
    				} else if (this.LocalSolverType == 200) { // SuiteSparse
    					double[] w = new double[sel.getBVector().getSize()];
    					w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
    					sel.setXVector(new IVector(w));
    
    				} else if (this.LocalSolverType == 201) { // SuiteSparse
    					double[] w = new double[sel.getBVector().getSize()];
    					w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
    					sel.setXVector(new IVector(w));
    				} else {
    					sel.croutSolver();
    				}
    
    				localAssembler.setXu(sel.getXVector());
    				sel.setAMatrix(localAssembler.getCpu());
    				sel.setXVector(localAssembler.getXu());
    				sel.solverB();
    				sel.subFromBVector(localAssembler.getEu());
    				sel.addToBVector(this.getLocalCppXp());
    				// Subtracting possibles dual variables previously set.
    				sel.subFromBVector(localAssembler.getNu());
    
    				localAssembler.setNu(sel.getBVector());
    				localAssembler.setXp();
//    				localAssembler.update();
    				
    				IVector desl = localAssembler.getXu();
    				IVector forc = localAssembler.getFp();
    				double strainEnergy = (desl.dot(forc)) / 2;
    				System.out.println("Strain Energy, 3rd step from sub-local approach = " + strainEnergy);				
    				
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
    		}
  	  }
      //Remove GL DOFs, related to sub-local problem, from local problem
      this.eraseGFemGlobalDofSubLocal();
      //
  		//begin enterlude
  		ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
  		fatherInfo = this.getFatherInfo();
  		this.setLocalInGlobal(fatherInfo);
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
  			
  			// Choice of the solver:
  			long startTime = System.currentTimeMillis();
  			if (this.GlobalLocalSolverType == 1) { // Cholesky method
  				sel.choleskySolver(cuu, sel.getBVector());
  
  			} else if (this.GlobalLocalSolverType == 2) { // Crout method
  				sel.croutSolver(cuu, sel.getBVector());
  
  			} else if (this.GlobalLocalSolverType == 3) { // Pre-Conditioned Conjugate Gradients method
  				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
  
  			} else if (this.GlobalLocalSolverType == 4) { // Babuska Method with PCCG
          sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
  
  			}  else if (this.GlobalLocalSolverType == 200) { // SuiteSparse
  				double[] w = new double[sel.getBVector().getSize()];
  				w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
  				sel.setXVector(new IVector(w));
  
  			} else if (this.GlobalLocalSolverType == 201) { // SuiteSparse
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
   * Returns the Cup*Xp of SubLocal Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
   *         runned by web Service - substitution of system.exit)
   */
  private IVector getSubLocalCupXp() throws Exception {
    IMatrix cup = subLocalAssembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, subLocalAssembler.getXp());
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
	
	 /**
   * Returns the Cpp*Xp of subLocalAssembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
   *         runned by web Service - substitution of system.exit)
   */
  private IVector getSubLocalCppXp() throws Exception {
    IMatrix cpp = subLocalAssembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, subLocalAssembler.getXp());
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
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate
				|| am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D || 
				am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || 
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
	 * @return SubLocalSolverType
	 */
	public int getSubLocalSolverType() {
		return SubLocalSolverType;
	}

	/**
	 * @param SubLocalSolverType SubLocalSolverType
	 */
	public void setSubLocalSolverType(int subLocalSolverType) {
		this.SubLocalSolverType = subLocalSolverType;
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
   * @param globalLocalIterations
   *          globalLocalIterations
   */
  public void setGlobalLocalIterations(int globalLocalIterations) {
    this.GlobalLocalIterations = globalLocalIterations;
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
	 * @return path of the local file.
	 */
	public ArrayList<String> getLocalPath() {
		return localPath;
	}

	/**
	 * @param localPath path of local file.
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
	
	//Sub-local definition
	/**
	 * @return path of the local file.
	 */
	public ArrayList<String> getSubLocalPath() {
		return subLocalPath;
	}

	/**
	 * @param subLocalPath path of local file.
	 */
	public void setSubLocalPath(ArrayList<String> subLocalPath) {
		this.subLocalPath = subLocalPath;
	}
	
	/**
	 * @return localEnrichedNodes.
	 */
	public ArrayList<String> getLocalEnrichedNodes() {
		return localEnrichedNodes;
	}

	/**
	 * @param localEnrichedNodes localEnrichedNodes.
	 */
	public void setLocalEnrichedNodes(ArrayList<String> localEnrichedNodes) {
		this.localEnrichedNodes = localEnrichedNodes;
	}
	
	/**
	 * @param subLocalEnricherList subLocalEnricherList.
	 */
	public void setSubLocalEnricher(ArrayList<String> subLocalEnricherList) {
		this.subLocalEnricherList = subLocalEnricherList;
	}
	
	public ArrayList<String> getSubLocalEnricher() {
		return subLocalEnricherList;
	}
	
	public ArrayList<Assembler> getSubLocalAssemblerList() {
		return subLocalAssemblerList;
	}

	public void setSubLocalAssemblerList(ArrayList<Assembler> subLocalAssemblerList) {
		this.subLocalAssemblerList = subLocalAssemblerList;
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
	 * for subLocal problem
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<ArrayList<String>>  getFatherInfo2() {
	
	    ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
	    ArrayList<ArrayList<Element>> fatherInfoElm = new ArrayList<ArrayList<Element>>();
	
		for (int i = 0; i < this.subLocalAssemblerList.size(); i++) {
			
			Assembler subLocalAssembler = this.subLocalAssemblerList.get(i);
			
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
			
			for (int j = 0; j < subLocalAssembler.getModel().getNumberOfElements(); j++) {
				
				//setting the local model name from the current element
				String localName = subLocalAssembler.getModel().getLabel();
				((GFemElement) subLocalAssembler.getModel().getElementsList().get(j)).setElementValues("SUB_LOCAL_NAME", localName);
				
				//getting the global element from the current element
				Element fatherElement = ((GFemElement) ((GFemElement) subLocalAssembler.getModel().getElementsList().get(j)).getElementValues("SUB_GLOBAL_ELEMENT"));
				String fatherElementLabel = ((GFemElement) ((GFemElement) subLocalAssembler.getModel().getElementsList().get(j)).getElementValues("SUB_GLOBAL_ELEMENT")).getLabel();
			
				boolean createLine = true;
				if (fatherInfo.size() != 0) {
					createLine = true;
					for (int k = 0; k < fatherInfo.size(); k++) { //!
						
						if (fatherInfo.get(k).get(0) == fatherElementLabel) {
							
							//verifica se e um dos elementos locked
							boolean locked = false;
							for(int m = 0; m < elementsLocked.size(); m++){
								if(fatherElementLabel == elementsLocked.get(m)){
									locked = true; 
									int numDiv = elementsLockedDiv.get(m);
									while (contElm < numDiv) {
										Element mainElementTwin = fatherInfoElm.get(k).get(contElm+1);
										((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(subLocalAssembler.getModel().getElementsList().get(j));
										contElm++;	
									}
									if(contElm == numDiv) {
										contElm = 0;
									}
								}
							}	
								
							//se nao for um dos elementos locked
							if (locked == false) {
								fatherInfo.get(k).add(subLocalAssembler.getModel().getElementsList().get(j).getLabel());
								fatherInfoElm.get(k).add(subLocalAssembler.getModel().getElementsList().get(j));
								
								//Element mainElementTwin = fatherInfoElm.get(k).get(contElm);
								Element mainElementTwin = subLocalAssembler.getModel().getElementsList().get(j);
								if(((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))!=null){
									((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(subLocalAssembler.getModel().getElementsList().get(j));
								} else {
									ArrayList<Element> createMainTwin = new ArrayList<Element>();
									createMainTwin.add(subLocalAssembler.getModel().getElementsList().get(j));
									subLocalAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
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
						
						newLine.add(subLocalAssembler.getModel().getElementsList().get(j).getLabel());
						newLineElm.add(subLocalAssembler.getModel().getElementsList().get(j));
						
						ArrayList<Element> createMainTwin = new ArrayList<Element>();
						createMainTwin.add(subLocalAssembler.getModel().getElementsList().get(j));
						subLocalAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
						
						fatherInfo.add(newLine);
						fatherInfoElm.add(newLineElm);
					}
				}
				if (fatherInfo.size() == 0) {
					ArrayList<String> newLine = new ArrayList<String>();
					ArrayList<Element> newLineElm = new ArrayList<Element>();
					
					newLine.add(fatherElementLabel);
					newLineElm.add(fatherElement);
					
					newLine.add(subLocalAssembler.getModel().getElementsList().get(j).getLabel());
					newLineElm.add(subLocalAssembler.getModel().getElementsList().get(j));
					
					ArrayList<Element> createMainTwin = new ArrayList<Element>();
					createMainTwin.add(subLocalAssembler.getModel().getElementsList().get(j));
					subLocalAssembler.getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
					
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
      // default one
      enrichGL = new GlobalLocalEnrichment();
      enrichGL.setLabel("GlobalLocalEnrichment");
    } else if (this.enrichmentType.equals("SGFEMgl")) {
      enrichGL = new StableGlobalLocalEnrichment();
      enrichGL.setLabel("StableGlobalLocalEnrichment");
      ((StableGlobalLocalEnrichment) enrichGL).setModel((GFemModel) this.localAssembler.getModel());
    } else if (this.enrichmentType.equals("GFEMgl")) {
      enrichGL = new GlobalLocalEnrichment();
      enrichGL.setLabel("GlobalLocalEnrichment");
    }

    ((GFemModel) this.globalAssembler.getModel()).add(enrichGL);

    GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
    
    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.iterNumber);

    for (int k = 0; k < this.globalAssembler.getModel().getNumberOfNodes(); k++) {
      for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {
        if (this.globalAssembler.getModel().getNodesList().get(k).getLabel().equals(this.globalEnrichedNodes.get(m))) {
          // add gl enrichment
          ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel()
              .getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
          enrichmentArray.add(enrichGL);

          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));

          if (problemDimension == 2) {
            if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            } else {
              // add new dofs
              // int numberOfFEMDofs =
              // fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()
              // -
              // fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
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
            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }

          StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("LOCAL_ENRICHER"));
          localEnricher.addPointValue(this.localEnricherList.get(m));

          enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel()
              .getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
        }
      }
    }
  }
  
  /**
   * Creating GL for sublocal problem.
   */
  public void createGLDofSubLocal() {
    // creating a GlobalLocalEnrichment object and setting on GlobalModel
    EnrichmentType enrichGL = null;
    if (this.enrichmentType == null) {
      // default one
      enrichGL = new GlobalLocalEnrichmentThreeScale();
      enrichGL.setLabel("GlobalLocalEnrichmentThreeScale");
    } else if (this.enrichmentType.equals("SGFEMgl")) {
      enrichGL = new StableGlobalLocalEnrichment();
      enrichGL.setLabel("StableGlobalLocalEnrichment");
      ((StableGlobalLocalEnrichment) enrichGL).setModel((GFemModel) this.subLocalAssembler.getModel());
    } else if (this.enrichmentType.equals("GFEMgl")) {
      enrichGL = new GlobalLocalEnrichmentThreeScale();
      enrichGL.setLabel("GlobalLocalEnrichmentThreeScale");
    }

    ((GFemModel) this.localAssembler.getModel()).add(enrichGL);

    GFemElement e = (GFemElement) localAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
    
    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.iterNumberSubLoc);

    for (int k = 0; k < this.localAssembler.getModel().getNumberOfNodes(); k++) {
      for (int m = 0; m < this.localEnrichedNodes.size(); m++) {
        if (this.localAssembler.getModel().getNodesList().get(k).getLabel().equals(this.localEnrichedNodes.get(m))) {
          // add gl enrichment
          ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.localAssembler.getModel()
              .getNode(this.localEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
          enrichmentArray.add(enrichGL);

          Node currentNode = this.localAssembler.getModel().getNode(this.localEnrichedNodes.get(m));

          if (problemDimension == 2) {
            if (this.localAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1-Sub" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2-Sub" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3-Sub" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              
            } else {
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1-Sub" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2-Sub" + glCycle);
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
            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1-Sub" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2-Sub" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3-Sub" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }

          StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("SUB_LOCAL_ENRICHER"));
          localEnricher.addPointValue(this.subLocalEnricherList.get(m));

          enrichmentArray = ((ArrayList<EnrichmentType>) this.localAssembler.getModel().getNode(this.localEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
        }
      }
    }
  }

  /**
   * Erase GL dofs from the nodes, if the globalLocal iteration is bigger than one.
   * This is for local problem
   */
  @SuppressWarnings("unchecked")
  public void eraseGFemGlobalDofs() {
    GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
    
    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.iterNumber);

    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {
      for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
        if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));

          // storing the enrichment matrix
          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE");
          int numberOfEnrichTypes = enrichmentArray.size();

          GFemElement auxElemGlobal = null;
          boolean stop = false;
          for (int k = 0; k < this.globalAssembler.getModel().getElementsList().size(); k++) {
            for (int l = 0; l < this.globalAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {
              if (this.globalAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode()
                  .equals(currentNode)) {
                auxElemGlobal = (GFemElement) this.globalAssembler.getModel().getElementsList().get(k);
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS"))
              .listIterator();
          stop = false;
          GFemElement auxElement = null;
          do {
            auxElement = le.next();
            for (int k = 0; k < auxElement.getIncidence().size(); k++) {
              double x = currentNode.getCoords()[0];
              double y = currentNode.getCoords()[1];
              double z = currentNode.getCoords()[2];
              if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x
                  && auxElement.getIncidence().get(k).getNode().getCoords()[1] == y
                  && auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          if (numberOfEnrichTypes == 1) {
            // this node has only globalLocal enrichment function
            if (problemDimension == 2) {
              if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                StringPointValues newDofLabel = new StringPointValues();
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                newDofLabel.addPointValue(dof3);
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                BooleanPointValues newRestraints = new BooleanPointValues();
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
                
                IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              } else {
                StringPointValues newDofLabel = new StringPointValues();
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                BooleanPointValues newRestraints = new BooleanPointValues();
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

                IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              }
            }
            if (problemDimension == 3) {
              StringPointValues newDofLabel = new StringPointValues();
              String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
              BooleanPointValues newRestraints = new BooleanPointValues();
              newRestraints.addPointValue(false);
              newRestraints.addPointValue(false);
              newRestraints.addPointValue(false);
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
              currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

              IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

              // 1st dof
              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
            }
          } else {
            StringPointValues newDofLabel = new StringPointValues();
            // there are other enrichment types along with globalLocal
            // enrichment for this node
            if (problemDimension == 2) {
              if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                newDofLabel.addPointValue(dof3);
                for (int k = 3; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl3" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                  }
                }

                IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);

                for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                  stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              } else {
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                for (int k = 2; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                  }
                }
                
                IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                  stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              }
            }
            if (problemDimension == 3) {
              String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              for (int k = 3; k < numberOfNodalDofLabels; k++) {
                if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1" + glCycle)
                    && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2" + glCycle)
                    && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl3" + glCycle)) {
                  newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                }
              }
              
              IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

              // 1st dof
              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }
              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
            }
            currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
            
            BooleanPointValues newRestraints = new BooleanPointValues();
            for (int k = 0; k < newDofLabel.getSize(); k++) {
              newRestraints.addPointValue(false);
            }
            currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            for (int k = 0; k < numberOfEnrichTypes; k++) {
              if (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichment")
                  && !enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment")) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          }
        }
      }
    }
  }
  
  /**
   * Erase GL dofs from the nodes, if the globalLocal iteration is bigger than one.
   * This is for sub-local problem
   */
  @SuppressWarnings("unchecked")
  public void eraseGFemGlobalDofSubLocal() {

    GFemElement e = (GFemElement) localAssembler.getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
    
    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.iterNumberSubLoc);

    for (int i = 0; i < this.localAssembler.getModel().getNumberOfNodes(); i++) {
      for (int j = 0; j < this.localEnrichedNodes.size(); j++) {
        if (this.localAssembler.getModel().getNodesList().get(i).getLabel().equals(this.localEnrichedNodes.get(j))) {
          
          Node currentNode = this.localAssembler.getModel().getNode(this.localEnrichedNodes.get(j));
          // storing the enrichment matrix
          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE");
          int numberOfEnrichTypes = enrichmentArray.size();

          GFemElement auxElemGlobal = null;
          boolean stop = false;
          for (int k = 0; k < this.localAssembler.getModel().getElementsList().size(); k++) {
            for (int l = 0; l < this.localAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {
              if (this.localAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode().equals(currentNode)) {
                auxElemGlobal = (GFemElement) this.localAssembler.getModel().getElementsList().get(k);
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
          stop = false;
          GFemElement auxElement = null;
          do {
            auxElement = le.next();
            for (int k = 0; k < auxElement.getIncidence().size(); k++) {
              double x = currentNode.getCoords()[0];
              double y = currentNode.getCoords()[1];
              double z = currentNode.getCoords()[2];
              if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x
                  && auxElement.getIncidence().get(k).getNode().getCoords()[1] == y
                  && auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);
          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          if (numberOfEnrichTypes == 1) {
            // this node has only globalLocal enrichment function
            if (problemDimension == 2) {
              if (this.localAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                StringPointValues newDofLabel = new StringPointValues();
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                newDofLabel.addPointValue(dof3);
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                BooleanPointValues newRestraints = new BooleanPointValues();
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              } else {
                StringPointValues newDofLabel = new StringPointValues();
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                BooleanPointValues newRestraints = new BooleanPointValues();
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              }
            }
            if (problemDimension == 3) {
              StringPointValues newDofLabel = new StringPointValues();
              String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
              BooleanPointValues newRestraints = new BooleanPointValues();
              newRestraints.addPointValue(false);
              newRestraints.addPointValue(false);
              newRestraints.addPointValue(false);
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
              currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

              // 1st dof
              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
            }
          } else {
            StringPointValues newDofLabel = new StringPointValues();
            // there are other enrichment types along with globalLocal
            // enrichment for this node
            if (problemDimension == 2) {
              if (this.localAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                newDofLabel.addPointValue(dof3);
                for (int k = 3; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1-Sub" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2-Sub" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl3-Sub" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                  }
                }

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);

                for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                  stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              } else {
                String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
                String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
                newDofLabel.addPointValue(dof1);
                newDofLabel.addPointValue(dof2);
                for (int k = 2; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1-Sub" + glCycle)
                      && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2-Sub" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                  }
                }

                // 1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                  stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              }
            }
            if (problemDimension == 3) {
              String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              for (int k = 3; k < numberOfNodalDofLabels; k++) {
                if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1-Sub" + glCycle)
                    && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2-Sub" + glCycle)
                    && !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl3-Sub" + glCycle)) {
                  newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
                }
              }

              // 1st dof
              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }
              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
            }
            currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
            
            BooleanPointValues newRestraints = new BooleanPointValues();
            for (int k = 0; k < newDofLabel.getSize(); k++) {
              newRestraints.addPointValue(false);
            }
            currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            for (int k = 0; k < numberOfEnrichTypes; k++) {
              if (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichmentThreeScale")
                  && !enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment")) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          }
        }
      }
    }
  }

  @SuppressWarnings({ "unchecked", "static-access" })
  public void setLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
    // percorre elementos do modelo global
    for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
      GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
      // Informing that now we are in step 3 analysis
      fatherElement.setElementValues(fatherElement.STEP_GL, 3);
  
      // Informing who are the sonElement to the fatherElements
  
      // percorre o fatherInfo pra ver se o elemento � enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual s�o os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra s� os elementos
          // filhos
          fatherInfo.get(j).remove(0);
          if (this.iterNumber == 1) {
            ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
          
            // depois de descobrir o label dos filhos eu busco os filhos atrav�s
            // dos v�rios modelos locais
            ArrayList<String> sonListString = fatherInfo.get(j);
            ArrayList<Element> sonListElement = this.stringToElement(sonListString);
  
            for (int m = 0; m < sonListElement.size(); m++) {
              ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
            }
          }
        }
      }
    }
  }

  @SuppressWarnings({ "unchecked", "static-access" })
  public void setLocalInGlobal2 (ArrayList<ArrayList<String>> fatherInfo){
  	//percorre elementos do modelo global
  	for (int i = 0; i < this.localAssembler.getModel().getNumberOfElements(); i++) {
  		GFemElement fatherElement = ((GFemElement) this.localAssembler.getModel().getElementsList().get(i));
  		//Informing that now we are in step 3 analysis of the sub-local
  		fatherElement.setElementValues(fatherElement.STEP_GL_SUB, 3);
  		
  		//Informing who are the sonElement to the fatherElements
  		
  		//percorre o fatherInfo pra ver se o elemento � enriquecido
  		for (int j = 0; j < fatherInfo.size(); j++) {
  			//se o elemento deve ser enriquecido eu descubro qual s�o os filhos
  			if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
  				//removendo o primeiro elemento da lista - sobra s� os elementos filhos
  				fatherInfo.get(j).remove(0);
  				if (this.iterNumberSubLoc == 1) {
    				((ArrayList<Element>) fatherElement.getElementValues("SUB_LOCAL_ELEMENTS")).remove(0);
    				//
    				//depois de descobrir o label dos filhos eu busco os filhos atrav�s dos v�rios modelos locais
    				ArrayList<String> sonListString = fatherInfo.get(j);
    				ArrayList<Element> sonListElement = this.stringToElement1(sonListString);
    				
    				for (int m = 0; m < sonListElement.size(); m++) {
    					((ArrayList<Element>) fatherElement.getElementValues("SUB_LOCAL_ELEMENTS")).add(sonListElement.get(m));
    				}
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
	
	 public ArrayList<Element> stringToElement1 (ArrayList<String> sonListString){
	    ArrayList<Element> sonListElement = new ArrayList<Element>();
	    for (int i = 0; i < sonListString.size(); i++){
	      for (int j = 0; j < this.subLocalAssemblerList.size(); j++){
	        for (int k = 0; k < this.subLocalAssemblerList.get(j).getModel().getElementsList().size(); k++){
	          if(sonListString.get(i) == this.subLocalAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()){
	            sonListElement.add(this.subLocalAssemblerList.get(j).getModel().getElementsList().get(k));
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
		} else if (((GFemElement) e1).isStep3SubLocal()) {
		  e2 = ((GFemElement) e1.getElementValues("SUB_GLOBAL_ELEMENT"));
      e2.setElementValues(e2.STEP_GL_SUB , 2);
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
		} else if (((GFemElement) e1).isStep3SubLocal()) {
		  e2.setElementValues(e2.STEP_GL_SUB , 3);
		}
		return displacement;
	}
}