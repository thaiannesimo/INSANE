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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearAlgebra.TestedeDesempenho;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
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
	private int solverType;
	//private ArrayList<Integer> localElements;
	private ArrayList<String> globalEnrichedNodes;
	// if information "0" local comes from global element
	private ArrayList<String> localEnricherList;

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
			solverType = 4;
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
			
			//test
//			IMatrix nodalDisplacement = new IMatrix(sel.getXVector().getSize() / 2, 2);
//			for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//				nodalDisplacement.setElement(a, 0, sel.getXVector().getElement(2 * a));
//				nodalDisplacement.setElement(a, 1, sel.getXVector().getElement(2 * a + 1));
//			}
//			double[] g = {0, 0};
//			Element abc = globalAssembler.getModel().getElement("E1");
//			IMatrix shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g, abc);
//			IVector desloca = shapeF.mulDiagonal(nodalDisplacement);
			//test
			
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
			
//			if (solverType == 4) {
//				IVector desl = globalAssembler.getX();
//				IVector forc = globalAssembler.getE();
//				double strainEnergy = (desl.dot(forc)) / 2;
//				System.out.print(strainEnergy);
//			}
			
			IVector desl = globalAssembler.getX();
			IVector forc = globalAssembler.getE();
			double strainEnergy = (desl.dot(forc)) / 2;
			System.out.println(" Strain Energy = " + strainEnergy);
			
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
		
		for (int j = 0; j < localAssemblerList.size(); j++) {
			
			System.out.println("Solving Local " + j);
			
			this.setLocalAssembler(localAssemblerList.get(j));
			
			//LOCAL PROBLEM
			if (localAssembler.getSizeOfXu() != 0) {
				// System.out.println("Solving for Load Combination " +
				// loadCombination.getLabel());
				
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
					String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT")); 
					//getting element with label e
					Element e = globalAssembler.getModel().getElement(s);
					//putting information inside the local element
					localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);     
				}

				sel.setBVector(new IVector(localAssembler.getSizeOfXu()));
				
				IVector v = localAssembler.getNp();
				sel.addToBVector(v);
				sel.addToBVector(localAssembler.getEp());
				
//				System.out.println("Imprimindo Ep");
//				System.out.println(localAssembler.getEp());
				
				sel.addToBVector(this.getLocalCupXp());
				
//				System.out.println("Imprimindo CupXp");
//				System.out.println(this.getLocalCupXp());
				
				IMatrix cuu = localAssembler.getCuu();
				sel.setAMatrix(cuu);
				solverType = 4;
				System.out.println(cuu);
				
//				System.out.println("Imprimindo A");
//				System.out.println(sel.getAMatrix());
//				
//				System.out.println("Imprimindo B");
//				System.out.println(sel.getBVector());
				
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
				
				//test
//				if(j==0){
//				double[] g = {0, 0};
//				Element abc = localAssembler.getModel().getElement("E3");
//				double[] nodalDisplacementOnDouble = abc.getStateVariables();
//				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//				}
//				IMatrix shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g, abc);
//				IVector desloca = shapeF.mulDiagonal(nodalDisplacement);
//				System.out.println(desloca);
//				}
				//test
				
//				
//				abc = localAssembler.getModel().getElement("E18");
//				nodalDisplacementOnDouble = abc.getStateVariables();
//				nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//				}
//				shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g, abc);
//				desloca = shapeF.mulDiagonal(nodalDisplacement);
//				System.out.println(desloca);
//				
//				abc = localAssembler.getModel().getElement("E19");
//				nodalDisplacementOnDouble = abc.getStateVariables();
//				nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//				}
//				shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g, abc);
//				desloca = shapeF.mulDiagonal(nodalDisplacement);
//				System.out.println(desloca);
//				
//				abc = localAssembler.getModel().getElement("E20");
//				nodalDisplacementOnDouble = abc.getStateVariables();
//				nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//				}
//				shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g, abc);
//				desloca = shapeF.mulDiagonal(nodalDisplacement);
//				System.out.println(desloca);
//				}
				//test
				
				System.out.println("imprimindo vetor resposta");
				System.out.println(sel.getXVector());
				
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
		}
		
		//begin enterlude
		
//		for (int i = 0; i < this.localAssemblerList.size(); i++) {
//			ArrayList<ArrayList<String>> fatherInfo = this.getFatherInfo(this.localAssemblerList.get(i));
//			this.setLocalInGlobal(this.localAssemblerList.get(i), fatherInfo);
//		}
		
		ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
//		ArrayList<ArrayList<String>> finalFatherInfo = new ArrayList<ArrayList<String>>();
		
//		for (int i = 0; i < this.localAssemblerList.size(); i++) {
//			finalFatherInfo = this.getFatherInfo(this.localAssemblerList.get(i), fatherInfo);
//		}
		
		fatherInfo = this.getFatherInfo();
		
		this.setLocalInGlobal(fatherInfo);
		
		///!!!!!!!!! retirando graus de liberdade do problema global inicial --> somente para teste!!!
		//this.eraseGFemGlobalDofs();
		///!!!!!!!!!
		
		this.createGLDofs();
		
		globalAssembler.numberEquations();
		
		//creating new degeneration and setting globalLocal information inside each degeneration
		
//		for(int i=0; i<globalAssembler.getModel().getElementsList().size(); i++){
//			Element currentFatherElement = globalAssembler.getModel().getElementsList().get(i);
//			ArrayList<Degeneration> newDegenerationList = new ArrayList<Degeneration>();
//			if(((ArrayList<Element>) currentFatherElement.getElementValues("LOCAL_ELEMENTS")).size()>1){ //se o elemento pai fizer parte do modelo local
//				currentFatherElement.getDegenerations().clear();//limpa a degeneração
//				for(int j=0; j<((ArrayList<Element>) currentFatherElement.getElementValues("LOCAL_ELEMENTS")).size(); j++){
//					Element currentSonElement = ((ArrayList<Element>) currentFatherElement.getElementValues("LOCAL_ELEMENTS")).get(j);
//					ArrayList<ElementNode> incidence = currentSonElement.getIncidence();
//					AnalysisModel analysisModel = currentSonElement.getAnalysisModel();
//					ListIterator<Degeneration> gns = currentSonElement.getDegenerations().listIterator();
//					
//					ArrayList<Double> nMul = new ArrayList<Double>();
//					ArrayList<Double> nMulX = new ArrayList<Double>();
//					ArrayList<Double> nMulY = new ArrayList<Double>();
//					ArrayList<Double> nMulZ = new ArrayList<Double>();	
//					double jac;
//					
//					while (gns.hasNext()) {
//						
//						GFemDegeneration degeneration = ((GFemDegeneration) gns.next());
//						double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//						IVector nCgC = currentSonElement.getCartesianPointCoords(naturalCoords);
//						
//						int numberOfNodes = currentSonElement.getIncidence().size();
//						ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();
//						for(int contNode=0; contNode<numberOfNodes; contNode++){
//							enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); //taking all types of enrichments
//							int numberOfEnrichmentTypes = enrichmentArray.size();
//							for (int k=0; k<numberOfEnrichmentTypes; k++){
//								if (enrichmentArray.get(k) instanceof GlobalLocalEnrichment) {
//									//nMul = enrichmentArray.get(k).getEnrichmentMultipliers(nCgC, incidence.get(contNode), currentSonElement);
//									nMulX = enrichmentArray.get(k).getXDerivedEnrichmentMultipliers(nCgC, currentSonElement);
//									nMulY = enrichmentArray.get(k).getXDerivedEnrichmentMultipliers(nCgC, currentSonElement);
//									nMulZ = enrichmentArray.get(k).getXDerivedEnrichmentMultipliers(nCgC, currentSonElement);
//									
//									IMatrix cartesianNodalCoordsMatrix = currentSonElement.getLocalCartesianNodalCoordsMatrix();
//									EnrichedShape shape = (EnrichedShape) currentSonElement.getShape();
//									IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//									jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
//								
//									degeneration.setEnrichInfo("ENRICH_MULTIPLIERS", nMul);
//									degeneration.setEnrichInfo("XDEV_ENRICH_MULTIPLIERS", nMulX);
//									degeneration.setEnrichInfo("YDEV_ENRICH_MULTIPLIERS", nMulY);
//									degeneration.setEnrichInfo("ZDEV_ENRICH_MULTIPLIERS", nMulZ);
//									degeneration.setEnrichInfo("JACOBIAN", jac);
//								}
//							}
//							currentFatherElement.addDegeneration(degeneration);
//						}	
//					}
//				}
//			}
//		}
		
		
		//end - setting elements from fatherInfo labels and informing the node about the GlobalLocal enrichment
	
		//ends enterlude
		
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
			solverType = 2;
			System.out.println(sel.getAMatrix());
			System.out.println(sel.getBVector());
			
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
			
			//test
			//setando em coordenadas globais
			//double[] a = {-0.339981, -0.339981, 0};
			//double[] a = {0.3333333, 0.3333333, 0};
			//double[] a = {0.09157621351, 0.09157621351, 0.81684757};
			double[] a = {0, 0, 1};
			
			GFemElement e1 = ((GFemElement) globalAssembler.getModel().getElement("E5"));
			Element e2 = ((ArrayList<Element>) e1.getElementValues("LOCAL_ELEMENTS")).get(0); //elemento local em que a coordenada está inserida
			
			//aqui eu forneco coordenadas globais e recebo local 
			//double[] b = e.getNaturalCoords(new IPoint3d(locFatherInGlobal.getElement(0), locFatherInGlobal.getElement(1))).getCoords();
			//aqui eu recebo local
			
			IVector abc = e1.getPointInternalVariables(a, e2);
			System.out.println(abc);
			
			abc = e1.getPointDualInternalVariables(a, e2);
			System.out.println(abc);
			//test
			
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
						
						//verifica se é um dos elementos locked
						boolean locked = false;
						for(int k=0; k<elementsLocked.size(); k++){
							if(fatherElementLabel == elementsLocked.get(k)){
								locked = true; 
							}
						}	
							
						//se não for um dos elementos locked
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
							
							//verifica se é um dos elementos locked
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
								
							//se não for um dos elementos locked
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
	
	public void createGLDofs(){
		
		//creating a GlobalLocalEnrichment object and setting on GlobalModel
		
		EnrichmentType enrichGL = new GlobalLocalEnrichment(); 
		enrichGL.setLabel("GlobalLocalEnrichment");
			
		((GFemModel) this.globalAssembler.getModel()).add(enrichGL);
		
		for (int k = 0; k < this.globalAssembler.getModel().getNumberOfNodes(); k++) {
			for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {
				if (this.globalAssembler.getModel().getNodesList().get(k).getLabel().equals(this.globalEnrichedNodes.get(m))) {
					//add gl enrichment
					ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE")); 
					enrichmentArray.add(enrichGL);
					
					Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));
					
					//add new dofs
					//int numberOfFEMDofs = fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom() - fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
					((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1");
					((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
					
					((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2");
					((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
					//this.setNodeValues(DOF_LABELS, dofLabels);
					
					//informing LocalEnricher
					//StringPointValues localEnricher = new StringPointValues();
					//localEnricher.addPointValue(this.localEnricherList.get(m));
					//currentNode.setNodeValues(currentNode.LOCAL_ENRICHER, localEnricher);
					
					StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("LOCAL_ENRICHER"));
					localEnricher.addPointValue(this.localEnricherList.get(m));
					
					enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE")); 
					
					int test = 0;
				}
			}
		}
	}
	
public void eraseGFemGlobalDofs(){
		
		//erasing polynomial setted enrichment

//		for (int k = 0; k < this.globalAssembler.getModel().getNumberOfNodes(); k++) {
//			//ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNodesList().get(k).getArrayNodeValues("ENRICHMENT_TYPE"));
//			
//			StringPointValues newDofLabel = new StringPointValues();
//			newDofLabel.addPointValue("dx");
//			newDofLabel.addPointValue("dy");
//			this.getAssembler().getModel().getNodesList().get(k).setNodeValues(Node.DOF_LABELS, newDofLabel);
//			BooleanPointValues newRestraints = new BooleanPointValues();
//			newRestraints.addPointValue(false);
//			newRestraints.addPointValue(false);
//			this.getAssembler().getModel().getNodesList().get(k).setNodeValues(Node.RESTRAINTS, newRestraints);
//			ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
//			this.getAssembler().getModel().getNodesList().get(k).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
//		}
		
		StringPointValues newDofLabel = new StringPointValues();
		newDofLabel.addPointValue("dx");
		newDofLabel.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(0).setNodeValues(Node.DOF_LABELS, newDofLabel);
		BooleanPointValues newRestraints = new BooleanPointValues();
		newRestraints.addPointValue(true);
		newRestraints.addPointValue(true);
		this.getAssembler().getModel().getNodesList().get(0).setNodeValues(Node.RESTRAINTS, newRestraints);
		ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(0).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
		
		StringPointValues newDofLabel1 = new StringPointValues();
		newDofLabel1.addPointValue("dx");
		newDofLabel1.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(1).setNodeValues(Node.DOF_LABELS, newDofLabel1);
		BooleanPointValues newRestraints1 = new BooleanPointValues();
		newRestraints1.addPointValue(false);
		newRestraints1.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(1).setNodeValues(Node.RESTRAINTS, newRestraints1);
		ArrayList<EnrichmentType> newEnrichmentArray1 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(1).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray1);
		
		StringPointValues newDofLabel2 = new StringPointValues();
		newDofLabel2.addPointValue("dx");
		newDofLabel2.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(2).setNodeValues(Node.DOF_LABELS, newDofLabel2);
		BooleanPointValues newRestraints2 = new BooleanPointValues();
		newRestraints2.addPointValue(true);
		newRestraints2.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(2).setNodeValues(Node.RESTRAINTS, newRestraints2);
		ArrayList<EnrichmentType> newEnrichmentArray2 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(2).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray2);
		
		StringPointValues newDofLabel3 = new StringPointValues();
		newDofLabel3.addPointValue("dx");
		newDofLabel3.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(3).setNodeValues(Node.DOF_LABELS, newDofLabel3);
		BooleanPointValues newRestraints3 = new BooleanPointValues();
		newRestraints3.addPointValue(false);
		newRestraints3.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(3).setNodeValues(Node.RESTRAINTS, newRestraints3);
		ArrayList<EnrichmentType> newEnrichmentArray3 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(3).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray3);
		
//		StringPointValues newDofLabel4 = new StringPointValues();
//		newDofLabel4.addPointValue("dx");
//		newDofLabel4.addPointValue("dy");
//		this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.DOF_LABELS, newDofLabel4);
//		BooleanPointValues newRestraints4 = new BooleanPointValues();
//		newRestraints4.addPointValue(false);
//		newRestraints4.addPointValue(false);
//		this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.RESTRAINTS, newRestraints4);
//		ArrayList<EnrichmentType> newEnrichmentArray4 = new ArrayList<EnrichmentType>();
//		this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray4);
//		
//		StringPointValues newDofLabel5 = new StringPointValues();
//		newDofLabel5.addPointValue("dx");
//		newDofLabel5.addPointValue("dy");
//		this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.DOF_LABELS, newDofLabel5);
//		BooleanPointValues newRestraints5 = new BooleanPointValues();
//		newRestraints5.addPointValue(false);
//		newRestraints5.addPointValue(false);
//		this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.RESTRAINTS, newRestraints5);
//		ArrayList<EnrichmentType> newEnrichmentArray5 = new ArrayList<EnrichmentType>();
//		this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray5);
//		
//		StringPointValues newDofLabel6 = new StringPointValues();
//		newDofLabel6.addPointValue("dx");
//		newDofLabel6.addPointValue("dy");
//		this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.DOF_LABELS, newDofLabel6);
//		BooleanPointValues newRestraints6 = new BooleanPointValues();
//		newRestraints6.addPointValue(false);
//		newRestraints6.addPointValue(false);
//		this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.RESTRAINTS, newRestraints6);
//		ArrayList<EnrichmentType> newEnrichmentArray6 = new ArrayList<EnrichmentType>();
//		this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray6);
//		
//		StringPointValues newDofLabel7 = new StringPointValues();
//		newDofLabel7.addPointValue("dx");
//		newDofLabel7.addPointValue("dy");
//		this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.DOF_LABELS, newDofLabel7);
//		BooleanPointValues newRestraints7 = new BooleanPointValues();
//		newRestraints7.addPointValue(false);
//		newRestraints7.addPointValue(false);
//		this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.RESTRAINTS, newRestraints7);
//		ArrayList<EnrichmentType> newEnrichmentArray7 = new ArrayList<EnrichmentType>();
//		this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray7);
//		
//		StringPointValues newDofLabel8 = new StringPointValues();
//		newDofLabel8.addPointValue("dx");
//		newDofLabel8.addPointValue("dy");
//		this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.DOF_LABELS, newDofLabel8);
//		BooleanPointValues newRestraints8 = new BooleanPointValues();
//		newRestraints8.addPointValue(false);
//		newRestraints8.addPointValue(false);
//		this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.RESTRAINTS, newRestraints8);
//		ArrayList<EnrichmentType> newEnrichmentArray8 = new ArrayList<EnrichmentType>();
//		this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray8);
		
	}
	
	public void setLocalInGlobal (ArrayList<ArrayList<String>> fatherInfo){
		//percorre elementos do modelo global
		for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
			GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
			//Informing that now we are in step 3 analysis
			fatherElement.setElementValues(fatherElement.STEP_GL, 3);
			
			//Informing who are the sonElement to the fatherElements
			
			//percorre o fatherInfo pra ver se o elemento é enriquecido
			for (int j = 0; j < fatherInfo.size(); j++) {
				//se o elemento deve ser enriquecido eu descubro qual são os filhos
				if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
					//removendo o primeiro elemento da lista - sobra só os elementos filhos
					fatherInfo.get(j).remove(0);
					((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
					//
					//depois de descobrir o label dos filhos eu busco os filhos através dos vários modelos locais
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
		for (int i=0; i<sonListString.size(); i++){
			for (int j=0; j<this.localAssemblerList.size(); j++){
				for (int k=0; k<this.localAssemblerList.get(j).getModel().getElementsList().size(); k++){
					if(sonListString.get(i)==this.localAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()){
						sonListElement.add(this.localAssemblerList.get(j).getModel().getElementsList().get(k));
					}
				}
			}
		}
		return sonListElement;
	}
	
}

