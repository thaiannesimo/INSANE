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
import java.util.Observable;
import java.util.Observer;

import no.uib.cipr.matrix.Matrix;
import no.uib.cipr.matrix.Vector;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.Heterosis;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearAlgebra.TestedeDesempenho;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Linear Solver using a Global-Local strategy.
 * @author Felício Bruzzi, Phillipe Alves, Roque Pitangueira 
 * @since June 2011
 */
public class GlobalLocal extends Solution implements Observer, Serializable {

	private static final long serialVersionUID = 1L;

	private final LinearEquationSystems sel = new LinearEquationSystems();
	private Assembler globalAssembler;
	private Assembler localAssembler;
	private String localPath;
	private LoadCombination loadCombination;
	private ValueCombination restraintCombination;
	private int solverType;
	//private ArrayList<Integer> localElements;
	private ArrayList<String> globalEnrichedNodes;
	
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
		
		//solving global problem
		if (globalAssembler.getSizeOfXu() != 0) {
			// System.out.println("Solving for Load Combination " +
			// loadCombination.getLabel());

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
			solverType = 4;
			System.out.println(cuu);
			// Choice of the solver:
			if (solverType == 1) { // Cholesky method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (solverType == 2) { // Crout method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (solverType == 3) { // Pre-Conditioned Conjugate Gradients method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (solverType == 4) { // Babuska Method
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			} else if (solverType == 5) { // Teste de Desemepenho
				TestedeDesempenho teste = new TestedeDesempenho(sel);
				teste.testeCholeskyXCrout();
				teste.testeCholeskyXGradientesPC();
				teste.testeGradientesPCXGradientesMTJ();
				teste.testeGradientesPCXGradientesMTJPCJacobi();
				teste.testeGradientesMTJPCJacobiXGradientesMTJPCICP();

				sel.choleskySolver(cuu, sel.getBVector());

			} else {
				sel.croutSolver();
			}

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
			
			if (solverType == 4) {
				IVector desl = globalAssembler.getX();
				IVector forc = globalAssembler.getE();
				double strainEnergy = (desl.dot(forc)) / 2;
				System.out.print(strainEnergy);
			}
			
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
		
		//LOCAL PROBLEM
		if (localAssembler.getSizeOfXu() != 0) {
			// System.out.println("Solving for Load Combination " +
			// loadCombination.getLabel());
			
			//setting information from global elements to local elements
			
			ArrayList<Element> localElements = localAssembler.getModel().getElementsList();
			for (int i = 0; i < localElements.size(); i++) {
				String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT")); 
				//getting element with label e
				Element e = globalAssembler.getModel().getElement(s);
				//putting information inside the local element
				localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);     
			}

			sel.setBVector(new IVector(localAssembler.getSizeOfXu()));
			localAssembler.addLoading(loadCombination);

			IVector v = localAssembler.getNp();
			sel.addToBVector(v);
			sel.addToBVector(localAssembler.getEp());
			sel.addToBVector(this.getCupXp());
			IMatrix cuu = localAssembler.getCuu();
			sel.setAMatrix(cuu);
			solverType = 4;
			System.out.println(cuu);
			// Choice of the solver:
			if (solverType == 1) { // Cholesky method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (solverType == 2) { // Crout method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (solverType == 3) { // Pre-Conditioned Conjugate Gradients method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (solverType == 4) { // Babuska Method
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			} else if (solverType == 5) { // Teste de Desemepenho
				TestedeDesempenho teste = new TestedeDesempenho(sel);
				teste.testeCholeskyXCrout();
				teste.testeCholeskyXGradientesPC();
				teste.testeGradientesPCXGradientesMTJ();
				teste.testeGradientesPCXGradientesMTJPCJacobi();
				teste.testeGradientesMTJPCJacobiXGradientesMTJPCICP();

				sel.choleskySolver(cuu, sel.getBVector());

			} else {
				sel.croutSolver();
			}

			localAssembler.setXu(sel.getXVector());
			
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
			
			if (solverType == 4) {
				IVector desl = localAssembler.getX();
				IVector forc = localAssembler.getE();
				double strainEnergy = (desl.dot(forc)) / 2;
				System.out.print(strainEnergy);
			}
			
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
		
		//begins interlude
		
		//creating a GlobalLocalEnrichment object and setting on GlobalModel
		
		EnrichmentType enrichGL = new GlobalLocalEnrichment(); 
		enrichGL.setLabel("GlobalLocalEnrichment");
		
		((GFemModel) this.globalAssembler.getModel()).add(enrichGL);
	
		//reverse information --> FatherElement containing information from SonElement
	
		ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
		
		for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {
			String fatherElementLabel = ((String) ((GFemElement) localAssembler.getModel().getElementsList().get(i)).getElementValues("GLOBAL_ELEMENT"));
			for (int j = 0; j < fatherInfo.size(); j++) {
				if (fatherInfo.get(j).get(0) == fatherElementLabel) {
					fatherInfo.get(j).add(fatherElementLabel);
				} else {
					ArrayList<String> line = new ArrayList<String>();
					line.add(fatherElementLabel);
					line.add(((GFemElement) localAssembler.getModel().getElementsList().get(i)).getLabel());
					fatherInfo.add(line);
				}
			}
		}	
			
		for (int i = 0; i < globalAssembler.getModel().getNumberOfElements(); i++) {
			GFemElement fatherElement = ((GFemElement) globalAssembler.getModel().getElementsList().get(i));
			//Informing who are the sonElement to fatherElements
			for (int j = 0; j < fatherInfo.size(); j++) {
				if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
					fatherInfo.get(j).remove(0);
					for (int k = 0; k < fatherInfo.get(j).size(); k++) {
						fatherElement.setElementValues("LOCAL_ELEMENTS", this.localAssembler.getModel().getElement(fatherInfo.get(j).get(k)));
					}
				}	
			}		
			//Informing which global nodes will be enriched by Local solution
			for (int k = 0; k < fatherElement.getIncidence().size(); k++) {
				for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {
					if (fatherElement.getIncidence().get(k).getLabel() == this.globalEnrichedNodes.get(m)) {
						ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) fatherElement.getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE")); 
						enrichmentArray.add(enrichGL);
					}
				}
			}
		}
	
		//Creating new degenerations on FatherElements
		
		for(int i=0; i<fatherInfo.size(); i++){
			Element fatherElement = this.globalAssembler.getModel().getElement(fatherInfo.get(i).get(0));
			//fatherElement.
		}
		
		
		
		//ends interlude
		
		//BACK to global solution
		if (globalAssembler.getSizeOfXu() != 0) {
			// System.out.println("Solving for Load Combination " +
			// loadCombination.getLabel());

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
			solverType = 4;
			System.out.println(cuu);
			// Choice of the solver:
			if (solverType == 1) { // Cholesky method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (solverType == 2) { // Crout method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (solverType == 3) { // Pre-Conditioned Conjugate Gradients method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (solverType == 4) { // Babuska Method
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			} else if (solverType == 5) { // Teste de Desemepenho
				TestedeDesempenho teste = new TestedeDesempenho(sel);
				teste.testeCholeskyXCrout();
				teste.testeCholeskyXGradientesPC();
				teste.testeGradientesPCXGradientesMTJ();
				teste.testeGradientesPCXGradientesMTJPCJacobi();
				teste.testeGradientesMTJPCJacobiXGradientesMTJPCICP();

				sel.choleskySolver(cuu, sel.getBVector());

			} else {
				sel.croutSolver();
			}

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
			
			if (solverType == 4) {
				IVector desl = globalAssembler.getX();
				IVector forc = globalAssembler.getE();
				double strainEnergy = (desl.dot(forc)) / 2;
				System.out.print(strainEnergy);
			}
			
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

	/**
	 * Returns the Cup*Xp of this Assembler FemModel.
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
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BFSKirchhoffPlate || am instanceof CKZKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis || am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D || am instanceof MZCKirchhoffPlate || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss
				|| am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoSpaceFrame) {
			return true;
		}
		return false;
	}

	/**
	 * @return int.
	 */
	public int getSolverType() {
		return solverType;
	}

	/**
	 * @param solverType int
	 */
	public void setSolverType(int solverType) {
		this.solverType = solverType;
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
	public String getLocalPath() {
		return localPath;
	}

	/**
	 * @param localPath path of global file.
	 */
	public void setLocalPath(String localPath) {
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
	
}

