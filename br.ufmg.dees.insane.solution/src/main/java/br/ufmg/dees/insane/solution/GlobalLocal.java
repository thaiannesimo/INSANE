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
import br.ufmg.dees.insane.analysisModel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Linear Solver using a Global-Local strategy.
 * 
 * @author Fel�cio Bruzzi, Phillipe Alves, Roque Pitangueira
 * @since June 2011
 */
public class GlobalLocal extends Solution implements Observer, Serializable {

	private static final long serialVersionUID = 1L;

	private final LinearEquationSystems sel = new LinearEquationSystems();
	private Assembler globalAssembler;
	// private Assembler localAssembler;
	private Assembler localAssembler;
	private ArrayList<Assembler> localAssemblerList;
	// private String localPath;
	private String globalPath;
	private ArrayList<String> localPath;
	private LoadCombination loadCombination;
	private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();

	private ValueCombination restraintCombination;
	private ArrayList<ValueCombination> restraintCombinationList = new ArrayList<ValueCombination>();
	private int solverType;
	// private ArrayList<Integer> localElements;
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

		// solving global problem
		if (globalAssembler.getSizeOfXu() != 0) {
			// System.out.println("Solving for Load Combination " +
			// loadCombination.getLabel());

			// begin - init global elements in GFemElement
			for (int i = 0; i < globalAssembler.getModel().getNumberOfElements(); i++) {
				ArrayList<Element> localElements = new ArrayList<Element>();
				localElements.add(globalAssembler.getModel().getElementsList().get(i));
				((GFemElement) globalAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
			}
			// end - creating ArrayList with labels

			sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
			globalAssembler.addLoading(loadCombination);
			if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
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

			} else if (solverType == 3) { // Pre-Conditioned Conjugate Gradients
											// method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (solverType == 4) { // Babuska Method
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			} else {
				sel.croutSolver();
			}

			globalAssembler.setXu(sel.getXVector());

			// test
			// IMatrix nodalDisplacement = new
			// IMatrix(sel.getXVector().getSize() / 2, 2);
			// for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
			// nodalDisplacement.setElement(a, 0, sel.getXVector().getElement(2
			// * a));
			// nodalDisplacement.setElement(a, 1, sel.getXVector().getElement(2
			// * a + 1));
			// }
			// double[] g = {0, 0};
			// Element abc = globalAssembler.getModel().getElement("E1");
			// IMatrix shapeF = ((EnrichedShape)
			// abc.getShape()).getShapeFunction(g, abc);
			// IVector desloca = shapeF.mulDiagonal(nodalDisplacement);
			// test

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

			// if (solverType == 4) {
			// IVector desl = globalAssembler.getX();
			// IVector forc = globalAssembler.getE();
			// double strainEnergy = (desl.dot(forc)) / 2;
			// System.out.print(strainEnergy);
			// }

			IVector desl = globalAssembler.getX();
			IVector forc = globalAssembler.getE();
			double strainEnergy = (desl.dot(forc)) / 2;
			System.out.println(" Strain Energy = " + strainEnergy);

			// //teste desloca
			// GFemElement e1 = ((GFemElement)
			// globalAssembler.getModel().getElement("E21"));
			// double[] b0 = {10, 0, 0};
			// System.out.println(this.giveMeDisplacement(b0, e1));
			// e1 = ((GFemElement)
			// globalAssembler.getModel().getElement("E26"));
			// System.out.println(this.giveMeDisplacement(b0, e1));
			// //fim teste desloca

			// teste desloca
			// GFemElement e1 = ((GFemElement)
			// globalAssembler.getModel().getElement("E5"));
			// double[] b0 = {0, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b0, e1));
			// double[] b1 = {0.05, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b1, e1));
			// double[] b2 = {0.1, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b2, e1));
			// double[] b3 = {0.15, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b3, e1));
			// double[] b4 = {0.2, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b4, e1));
			// double[] b5 = {0.25, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b5, e1));
			// double[] b6 = {0.3, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b6, e1));
			// double[] b7 = {0.35, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b7, e1));
			// double[] b8 = {0.4, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b8, e1));
			// double[] b9 = {0.45, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b9, e1));
			// double[] b10 = {0.5, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b10, e1));
			// double[] b11 = {0.55, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b11, e1));
			// double[] b12 = {0.6, 2.4, 0};
			// System.out.println(this.giveMeDisplacement(b12, e1));
			// fim teste desloca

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
		// end solve global problem

		for (int j = 0; j < localAssemblerList.size(); j++) {

			System.out.println("Solving Local " + j);

			this.setLocalAssembler(localAssemblerList.get(j));

			// LOCAL PROBLEM
			if (localAssembler.getSizeOfXu() != 0) {
				// System.out.println("Solving for Load Combination " +
				// loadCombination.getLabel());

				// begin - init local elements in GFemElement
				for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {
					ArrayList<Element> localElements = new ArrayList<Element>();
					localElements.add(localAssembler.getModel().getElementsList().get(i));
					((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
				}
				// end - creating ArrayList with labels

				localAssembler.addLoading(this.loadCombinationList.get(j));
				if ((localAssembler instanceof GFemAssembler) && (this.restraintCombinationList.get(j) != null)) {
					((GFemAssembler) localAssembler).addRestraints(restraintCombinationList.get(j));
				}

				// setting information from global elements to local elements
				ArrayList<Element> localElements = localAssembler.getModel().getElementsList();
				for (int i = 0; i < localElements.size(); i++) {
					String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT"));
					// getting element with label e
					Element e = globalAssembler.getModel().getElement(s);
					// putting information inside the local element
					localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
				}

				sel.setBVector(new IVector(localAssembler.getSizeOfXu()));

				IVector v = localAssembler.getNp();
				sel.addToBVector(v);
				sel.addToBVector(localAssembler.getEp());

				// System.out.println("Imprimindo Ep");
				// System.out.println(localAssembler.getEp());

				sel.addToBVector(this.getLocalCupXp());

				IMatrix cuu = localAssembler.getCuu();
				sel.setAMatrix(cuu);
				solverType = 4;

				// Choice of the solver:
				if (solverType == 1) { // Cholesky method
					sel.choleskySolver(cuu, sel.getBVector());

				} else if (solverType == 2) { // Crout method
					sel.croutSolver(cuu, sel.getBVector());

				} else if (solverType == 3) { // Pre-Conditioned Conjugate
												// Gradients method
					sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

				} else if (solverType == 4) { // Babuska Method
					sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

				} else {
					sel.croutSolver();
				}

				localAssembler.setXu(sel.getXVector());

				// //teste desloca
				// GFemElement e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E7"));
				// double[] b0 = {10, 0, 0};
				// System.out.println(this.giveMeDisplacement(b0, e1));
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E6"));
				// System.out.println(this.giveMeDisplacement(b0, e1));
				// //fim teste desloca

				// test
				// if(j==0){
				// double[] g = {0, 0};
				// Element abc = localAssembler.getModel().getElement("E3");
				// double[] nodalDisplacementOnDouble = abc.getStateVariables();
				// IMatrix nodalDisplacement = new
				// IMatrix(nodalDisplacementOnDouble.length / 2, 2);
				// for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				// nodalDisplacement.setElement(a, 0,
				// nodalDisplacementOnDouble[2 * a]);
				// nodalDisplacement.setElement(a, 1,
				// nodalDisplacementOnDouble[2 * a + 1]);
				// }
				// IMatrix shapeF = ((EnrichedShape)
				// abc.getShape()).getShapeFunction(g, abc);
				// IVector desloca = shapeF.mulDiagonal(nodalDisplacement);
				// System.out.println(desloca);
				// }
				// test

				//
				// abc = localAssembler.getModel().getElement("E18");
				// nodalDisplacementOnDouble = abc.getStateVariables();
				// nodalDisplacement = new
				// IMatrix(nodalDisplacementOnDouble.length / 2, 2);
				// for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				// nodalDisplacement.setElement(a, 0,
				// nodalDisplacementOnDouble[2 * a]);
				// nodalDisplacement.setElement(a, 1,
				// nodalDisplacementOnDouble[2 * a + 1]);
				// }
				// shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g,
				// abc);
				// desloca = shapeF.mulDiagonal(nodalDisplacement);
				// System.out.println(desloca);
				//
				// abc = localAssembler.getModel().getElement("E18");
				// nodalDisplacementOnDouble = abc.getStateVariables();
				// nodalDisplacement = new
				// IMatrix(nodalDisplacementOnDouble.length / 2, 2);
				// for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				// nodalDisplacement.setElement(a, 0,
				// nodalDisplacementOnDouble[2 * a]);
				// nodalDisplacement.setElement(a, 1,
				// nodalDisplacementOnDouble[2 * a + 1]);
				// }
				// shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g,
				// abc);
				// desloca = shapeF.mulDiagonal(nodalDisplacement);
				// System.out.println(desloca);
				//
				// abc = localAssembler.getModel().getElement("E20");
				// nodalDisplacementOnDouble = abc.getStateVariables();
				// nodalDisplacement = new
				// IMatrix(nodalDisplacementOnDouble.length / 2, 2);
				// for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				// nodalDisplacement.setElement(a, 0,
				// nodalDisplacementOnDouble[2 * a]);
				// nodalDisplacement.setElement(a, 1,
				// nodalDisplacementOnDouble[2 * a + 1]);
				// }
				// shapeF = ((EnrichedShape) abc.getShape()).getShapeFunction(g,
				// abc);
				// desloca = shapeF.mulDiagonal(nodalDisplacement);
				// System.out.println(desloca);
				// }
				// test

				// System.out.println("imprimindo vetor resposta");
				// System.out.println(sel.getXVector());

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

				// System.out.println("Strain Energy "+
				// ((GFemModel)localAssemblerList.get(j).getModel()).getStrainEnergy());

				// test resposta local
				// double[] b = {0, 2.45, 0};
				// GFemElement e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E17"));
				// double[] a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// IVector abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// test resposta local

				// if(j==1){
				//
				// double[] b0 = {0, 2.45, 0};
				// GFemElement e10 = ((GFemElement)
				// localAssembler.getModel().getElement("E17"));
				// double[] a0 = e10.getNaturalCoords(new IPoint3d(b0[0],
				// b0[1])).getCoords();
				// IVector abc0 = e10.getPointDualInternalVariables(a0);
				// System.out.println(abc0);
				// double[] bb = {0, 2.6, 0};
				// GFemElement e11 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// double[] aa = e11.getNaturalCoords(new IPoint3d(bb[0],
				// bb[1])).getCoords();
				// IVector abcd = e11.getPointDualInternalVariables(aa);
				// System.out.println(abcd);
				// double[] bbb = {0, 2.75, 0};
				// GFemElement e111 = ((GFemElement)
				// localAssembler.getModel().getElement("E19"));
				// double[] aaa = e111.getNaturalCoords(new IPoint3d(bbb[0],
				// bbb[1])).getCoords();
				// IVector abcde = e111.getPointDualInternalVariables(aaa);
				// System.out.println(abcde);
				// double[] bbbb = {0, 2.9, 0};
				// GFemElement e1111 = ((GFemElement)
				// localAssembler.getModel().getElement("E20"));
				// double[] aaaa = e1111.getNaturalCoords(new IPoint3d(bbbb[0],
				// bbbb[1])).getCoords();
				// IVector abcdef = e1111.getPointDualInternalVariables(aaaa);
				// System.out.println(abcdef);

				// double[] b = {7.95552, 0, 0};
				// GFemElement e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E14"));
				// double[] a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// IVector abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.986;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.992;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.994;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.995;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.996;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.997;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.9984;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E22"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.99896;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E22"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[0] = 7.99944;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E22"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);

				// double[] b = {0, 2.9, 0};
				// GFemElement e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E20"));
				// double[] a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// IVector abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[1] = 2.75;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E19"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[1] = 2.6;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E18"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[1] = 2.45;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E17"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				//
				// if(j==1){
				// b[1] = 2.3;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E16"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[1] = 2.15;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E15"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[1] = 2.0;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E14"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// b[1] = 1.85;
				// e1 = ((GFemElement)
				// localAssembler.getModel().getElement("E13"));
				// a = e1.getNaturalCoords(new IPoint3d(b[0],
				// b[1])).getCoords();
				// abc = e1.getPointDualInternalVariables(a);
				// System.out.println(abc);
				// }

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
			// end solve local problem
		}

		// begin enterlude

		// for (int i = 0; i < this.localAssemblerList.size(); i++) {
		// ArrayList<ArrayList<String>> fatherInfo =
		// this.getFatherInfo(this.localAssemblerList.get(i));
		// this.setLocalInGlobal(this.localAssemblerList.get(i), fatherInfo);
		// }

		ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
		// ArrayList<ArrayList<String>> finalFatherInfo = new
		// ArrayList<ArrayList<String>>();

		// for (int i = 0; i < this.localAssemblerList.size(); i++) {
		// finalFatherInfo = this.getFatherInfo(this.localAssemblerList.get(i),
		// fatherInfo);
		// }

		fatherInfo = this.getFatherInfo();

		this.setLocalInGlobal(fatherInfo);

		// /!!!!!!!!! retirando graus de liberdade do problema global inicial
		// --> somente para teste!!!
		// this.eraseGFemGlobalDofs();
		// /!!!!!!!!!

		this.createGLDofs();

		globalAssembler.numberEquations();

		// creating new degeneration and setting globalLocal information inside
		// each degeneration

		// for(int i=0; i<globalAssembler.getModel().getElementsList().size();
		// i++){
		// Element currentFatherElement =
		// globalAssembler.getModel().getElementsList().get(i);
		// ArrayList<Degeneration> newDegenerationList = new
		// ArrayList<Degeneration>();
		// if(((ArrayList<Element>)
		// currentFatherElement.getElementValues("LOCAL_ELEMENTS")).size()>1){
		// //se o elemento pai fizer parte do modelo local
		// currentFatherElement.getDegenerations().clear();//limpa a degenera��o
		// for(int j=0; j<((ArrayList<Element>)
		// currentFatherElement.getElementValues("LOCAL_ELEMENTS")).size();
		// j++){
		// Element currentSonElement = ((ArrayList<Element>)
		// currentFatherElement.getElementValues("LOCAL_ELEMENTS")).get(j);
		// ArrayList<ElementNode> incidence = currentSonElement.getIncidence();
		// AnalysisModel analysisModel = currentSonElement.getAnalysisModel();
		// ListIterator<Degeneration> gns =
		// currentSonElement.getDegenerations().listIterator();
		//
		// ArrayList<Double> nMul = new ArrayList<Double>();
		// ArrayList<Double> nMulX = new ArrayList<Double>();
		// ArrayList<Double> nMulY = new ArrayList<Double>();
		// ArrayList<Double> nMulZ = new ArrayList<Double>();
		// double jac;
		//
		// while (gns.hasNext()) {
		//
		// GFemDegeneration degeneration = ((GFemDegeneration) gns.next());
		// double[] naturalCoords =
		// degeneration.getRepresentation().getNaturalcoords().toDouble();
		// IVector nCgC =
		// currentSonElement.getCartesianPointCoords(naturalCoords);
		//
		// int numberOfNodes = currentSonElement.getIncidence().size();
		// ArrayList<EnrichmentType> enrichmentArray = new
		// ArrayList<EnrichmentType>();
		// for(int contNode=0; contNode<numberOfNodes; contNode++){
		// enrichmentArray =
		// incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE");
		// //taking all types of enrichments
		// int numberOfEnrichmentTypes = enrichmentArray.size();
		// for (int k=0; k<numberOfEnrichmentTypes; k++){
		// if (enrichmentArray.get(k) instanceof GlobalLocalEnrichment) {
		// //nMul = enrichmentArray.get(k).getEnrichmentMultipliers(nCgC,
		// incidence.get(contNode), currentSonElement);
		// nMulX = enrichmentArray.get(k).getXDerivedEnrichmentMultipliers(nCgC,
		// currentSonElement);
		// nMulY = enrichmentArray.get(k).getXDerivedEnrichmentMultipliers(nCgC,
		// currentSonElement);
		// nMulZ = enrichmentArray.get(k).getXDerivedEnrichmentMultipliers(nCgC,
		// currentSonElement);
		//
		// IMatrix cartesianNodalCoordsMatrix =
		// currentSonElement.getLocalCartesianNodalCoordsMatrix();
		// EnrichedShape shape = (EnrichedShape) currentSonElement.getShape();
		// IMatrix originalDerivedShapeFunction =
		// shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
		// cartesianNodalCoordsMatrix);
		// jac =
		// analysisModel.getJacobianTransformation(originalDerivedShapeFunction,
		// cartesianNodalCoordsMatrix);
		//
		// degeneration.setEnrichInfo("ENRICH_MULTIPLIERS", nMul);
		// degeneration.setEnrichInfo("XDEV_ENRICH_MULTIPLIERS", nMulX);
		// degeneration.setEnrichInfo("YDEV_ENRICH_MULTIPLIERS", nMulY);
		// degeneration.setEnrichInfo("ZDEV_ENRICH_MULTIPLIERS", nMulZ);
		// degeneration.setEnrichInfo("JACOBIAN", jac);
		// }
		// }
		// currentFatherElement.addDegeneration(degeneration);
		// }
		// }
		// }
		// }
		// }

		// end - setting elements from fatherInfo labels and informing the node
		// about the GlobalLocal enrichment

		// ends enterlude

		// BACK to global solution
		if (globalAssembler.getSizeOfXu() != 0) {
			// System.out.println("Solving for Load Combination " +
			// loadCombination.getLabel());

			sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
			globalAssembler.addLoading(loadCombination);
			if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
				((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
			}
			IVector v = globalAssembler.getNp();
			sel.addToBVector(v);
			sel.addToBVector(globalAssembler.getEp());
			sel.addToBVector(this.getCupXp());
			IMatrix cuu = globalAssembler.getCuu();
			sel.setAMatrix(cuu);
			solverType = 2;

			// Choice of the solver:
			if (solverType == 1) { // Cholesky method
				sel.choleskySolver(cuu, sel.getBVector());

			} else if (solverType == 2) { // Crout method
				sel.croutSolver(cuu, sel.getBVector());

			} else if (solverType == 3) { // Pre-Conditioned Conjugate Gradients
											// method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

			} else if (solverType == 4) { // Babuska Method
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

			} else {
				sel.croutSolver();
			}

			globalAssembler.setXu(sel.getXVector());

			GFemElement eGlobal = ((GFemElement) globalAssembler.getModel().getElement("E1"));

			// double[] b = {16.5204, 1.6504, 0};
			// GFemElement e1 = ((GFemElement)
			// localAssembler.getModel().getElement("E2"));
			// double[] a = e1.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);

			// test
			// setando em coordenadas globais
			// double[] a = {-0.339981, -0.339981, 0};
			// double[] a = {0.3333333, 0.3333333, 0};
			// double[] a = {0.09157621351, 0.09157621351, 0.81684757};
			// double[] b = {0, 2.45, 0};
			//
			// GFemElement e1 = ((GFemElement)
			// globalAssembler.getModel().getElement("E5"));
			// Element e2 = ((ArrayList<Element>)
			// e1.getElementValues("LOCAL_ELEMENTS")).get(0); //elemento local
			// em que a coordenada est� inserida
			//
			// //aqui eu forneco coordenadas globais e recebo local
			// double[] a = e2.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// //aqui eu recebo local
			//
			// IVector abc = e1.getPointInternalVariables(a, e2);
			// System.out.println(abc);
			//
			// abc = e1.getPointDualInternalVariables(a, e2);
			// System.out.println(abc);
			// test

			// double[] b0 = {0, 2.45, 0};
			// e2 = ((ArrayList<Element>)
			// e1.getElementValues("LOCAL_ELEMENTS")).get(0);
			// double[] a0 = e2.getNaturalCoords(new IPoint3d(b0[0],
			// b0[1])).getCoords();
			// IVector abc0 = e1.getPointDualInternalVariables(a0, e2);
			// System.out.println(abc0);
			//
			// double[] b1 = {0, 2.6, 0};
			// e2 = ((ArrayList<Element>)
			// e1.getElementValues("LOCAL_ELEMENTS")).get(1);
			// a0 = e2.getNaturalCoords(new IPoint3d(b1[0], b1[1])).getCoords();
			// abc0 = e1.getPointDualInternalVariables(a0, e2);
			// System.out.println(abc0);
			//
			// double[] b2 = {0, 2.75, 0};
			// e2 = ((ArrayList<Element>)
			// e1.getElementValues("LOCAL_ELEMENTS")).get(2);
			// a0 = e2.getNaturalCoords(new IPoint3d(b2[0], b2[1])).getCoords();
			// abc0 = e1.getPointDualInternalVariables(a0, e2);
			// System.out.println(abc0);
			//
			// double[] b3 = {0, 2.9, 0};
			// e2 = ((ArrayList<Element>)
			// e1.getElementValues("LOCAL_ELEMENTS")).get(3);
			// a0 = e2.getNaturalCoords(new IPoint3d(b3[0], b3[1])).getCoords();
			// abc0 = e1.getPointDualInternalVariables(a0, e2);
			// System.out.println(abc0);

			// GFemElement eGlobal = ((GFemElement)
			// globalAssembler.getModel().getElement("E20"));
			//
			// double[] b = {7.95552, 0, 0};
			// GFemElement e1 = ((GFemElement)
			// localAssembler.getModel().getElement("E14"));
			// double[] a = e1.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.986;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E18"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.992;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E18"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.994;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E18"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.995;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E18"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.996;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E18"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.997;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E18"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.9984;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E22"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.99896;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E22"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[0] = 7.99944;
			// e1 = ((GFemElement) localAssembler.getModel().getElement("E22"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);

			// GFemElement eGlobal = ((GFemElement)
			// globalAssembler.getModel().getElement("E4"));
			//
			// double[] b = {0, 1.85, 0};
			// GFemElement e1 = ((GFemElement)
			// localAssemblerList.get(1).getModel().getElement("E13"));
			// double[] a = e1.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// IVector abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[1] = 2.0;
			// e1 = ((GFemElement)
			// localAssemblerList.get(1).getModel().getElement("E14"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[1] = 2.15;
			// e1 = ((GFemElement)
			// localAssemblerList.get(1).getModel().getElement("E15"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[1] = 2.3;
			// e1 = ((GFemElement)
			// localAssemblerList.get(1).getModel().getElement("E16"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			//
			// eGlobal = ((GFemElement)
			// globalAssembler.getModel().getElement("E5"));
			//
			// b[1] = 2.45;
			// e1 = ((GFemElement)
			// localAssemblerList.get(0).getModel().getElement("E17"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[1] = 2.6;
			// e1 = ((GFemElement)
			// localAssemblerList.get(0).getModel().getElement("E18"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[1] = 2.75;
			// e1 = ((GFemElement)
			// localAssemblerList.get(0).getModel().getElement("E19"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			// b[1] = 2.9;
			// e1 = ((GFemElement)
			// localAssemblerList.get(0).getModel().getElement("E20"));
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a, e1);
			// System.out.println(abc);
			//
			// eGlobal = ((GFemElement)
			// globalAssembler.getModel().getElement("E1"));
			// b[1] = 0.3;
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a);
			// System.out.println(abc);
			//
			// eGlobal = ((GFemElement)
			// globalAssembler.getModel().getElement("E2"));
			// b[1] = 0.9;
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a);
			// System.out.println(abc);
			//
			// eGlobal = ((GFemElement)
			// globalAssembler.getModel().getElement("E3"));
			// b[1] = 1.5;
			// a = eGlobal.getNaturalCoords(new IPoint3d(b[0],
			// b[1])).getCoords();
			// abc = eGlobal.getPointDualInternalVariables(a);
			// System.out.println(abc);

			// IVector desl = globalAssembler.getX();
			// IVector forc = globalAssembler.getE();
			// double strainEnergy = (desl.dot(forc)) / 2;
			// System.out.print(strainEnergy);

			// System.out.println("Strain Energy global "+ ((GFemModel)
			// globalAssembler.getModel()).getStrainEnergy());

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
	 * 
	 * @return The Cup*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
	 *         execution when runned by web Service - substitution of
	 *         system.exit)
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
	 * 
	 * @return The Cup*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
	 *         execution when runned by web Service - substitution of
	 *         system.exit)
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
	 * 
	 * @return The Cpp*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
	 *         execution when runned by web Service - substitution of
	 *         system.exit)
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
	 * 
	 * @return The Cpp*Xp of this Assembler FemModel.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
	 *         execution when runned by web Service - substitution of
	 *         system.exit)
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
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BFSKirchhoffPlate || am instanceof CKZKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis || am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D || am instanceof MZCKirchhoffPlate || am instanceof PlaneFrame
				|| am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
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

	public void addRestraintCombinationList(ValueCombination restraintCombination) {
		this.restraintCombinationList.add(restraintCombination);
	}

	public ArrayList<ArrayList<String>> getFatherInfo(Assembler localAssembler, ArrayList<ArrayList<String>> fatherInfo) {

		ArrayList<String> elementsLocked = new ArrayList<String>();

		for (int i = 0; i < fatherInfo.size(); i++) {
			elementsLocked.add(fatherInfo.get(i).get(0));
		}

		// ArrayList<ArrayList<String>> fatherInfo = new
		// ArrayList<ArrayList<String>>();

		for (int i = 0; i < localAssembler.getModel().getNumberOfElements(); i++) {

			// setting the local model name in a certain local element
			String localName = localAssembler.getModel().getLabel();
			((GFemElement) localAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_NAME", localName);

			// getting the global element for a certain local element
			String fatherElementLabel = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(i)).getElementValues("GLOBAL_ELEMENT")).getLabel();

			boolean createLine = true;
			if (fatherInfo.size() != 0) {
				createLine = true;
				for (int j = 0; j < fatherInfo.size(); j++) { // !

					if (fatherInfo.get(j).get(0) == fatherElementLabel) {

						// verifica se � um dos elementos locked
						boolean locked = false;
						for (int k = 0; k < elementsLocked.size(); k++) {
							if (fatherElementLabel == elementsLocked.get(k)) {
								locked = true;
							}
						}

						// se n�o for um dos elementos locked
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

	public ArrayList<ArrayList<String>> getFatherInfo() {

		ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
		ArrayList<ArrayList<Element>> fatherInfoElm = new ArrayList<ArrayList<Element>>();

		for (int i = 0; i < this.localAssemblerList.size(); i++) {

			Assembler localAssembler = this.localAssemblerList.get(i);

			ArrayList<String> elementsLocked = new ArrayList<String>();
			ArrayList<Integer> elementsLockedDiv = new ArrayList<Integer>();
			int contElm = 0;

			// after each local model the elements locked are actualized
			for (int j = 0; j < fatherInfo.size(); j++) {
				elementsLocked.add(fatherInfo.get(j).get(0));
			}

			for (int j = elementsLockedDiv.size(); j < fatherInfo.size(); j++) {
				elementsLockedDiv.add(fatherInfo.get(j).size() - 1);
			}

			for (int j = 0; j < localAssembler.getModel().getNumberOfElements(); j++) {

				// setting the local model name from the current element
				String localName = localAssembler.getModel().getLabel();
				((GFemElement) localAssembler.getModel().getElementsList().get(j)).setElementValues("LOCAL_NAME", localName);

				// getting the global element from the current element
				Element fatherElement = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(j)).getElementValues("GLOBAL_ELEMENT"));
				String fatherElementLabel = ((GFemElement) ((GFemElement) localAssembler.getModel().getElementsList().get(j)).getElementValues("GLOBAL_ELEMENT")).getLabel();

				boolean createLine = true;
				if (fatherInfo.size() != 0) {
					createLine = true;
					for (int k = 0; k < fatherInfo.size(); k++) { // !

						if (fatherInfo.get(k).get(0) == fatherElementLabel) {

							// verifica se � um dos elementos locked
							boolean locked = false;
							for (int m = 0; m < elementsLocked.size(); m++) {
								if (fatherElementLabel == elementsLocked.get(m)) {
									locked = true;
									int numDiv = elementsLockedDiv.get(m);
									while (contElm < numDiv) {
										Element mainElementTwin = fatherInfoElm.get(k).get(contElm + 1);
										((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")).add(localAssembler.getModel().getElementsList().get(j));
										contElm++;
									}
									if (contElm == numDiv) {
										contElm = 0;
									}
								}
							}

							// se n�o for um dos elementos locked
							if (locked == false) {
								fatherInfo.get(k).add(localAssembler.getModel().getElementsList().get(j).getLabel());
								fatherInfoElm.get(k).add(localAssembler.getModel().getElementsList().get(j));

								// Element mainElementTwin =
								// fatherInfoElm.get(k).get(contElm);
								Element mainElementTwin = localAssembler.getModel().getElementsList().get(j);
								if (((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")) != null) {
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

	public void createGLDofs() {

		// creating a GlobalLocalEnrichment object and setting on GlobalModel

		EnrichmentType enrichGL = new GlobalLocalEnrichment();
		enrichGL.setLabel("GlobalLocalEnrichment");

		((GFemModel) this.globalAssembler.getModel()).add(enrichGL);

		for (int k = 0; k < this.globalAssembler.getModel().getNumberOfNodes(); k++) {
			for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {
				if (this.globalAssembler.getModel().getNodesList().get(k).getLabel().equals(this.globalEnrichedNodes.get(m))) {
					// add gl enrichment
					ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
					enrichmentArray.add(enrichGL);

					Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));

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

					// this.setNodeValues(DOF_LABELS, dofLabels);

					// informing LocalEnricher
					// StringPointValues localEnricher = new
					// StringPointValues();
					// localEnricher.addPointValue(this.localEnricherList.get(m));
					// currentNode.setNodeValues(currentNode.LOCAL_ENRICHER,
					// localEnricher);

					StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("LOCAL_ENRICHER"));
					localEnricher.addPointValue(this.localEnricherList.get(m));

					enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel().getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));

					int test = 0;
				}
			}
		}
	}

	public void eraseGFemGlobalDofs() {

		// erasing polynomial setted enrichment

		// for (int k = 0; k <
		// this.globalAssembler.getModel().getNumberOfNodes(); k++) {
		// //ArrayList<EnrichmentType> enrichmentArray =
		// ((ArrayList<EnrichmentType>)
		// this.globalAssembler.getModel().getNodesList().get(k).getArrayNodeValues("ENRICHMENT_TYPE"));
		//
		// StringPointValues newDofLabel = new StringPointValues();
		// newDofLabel.addPointValue("dx");
		// newDofLabel.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(k).setNodeValues(Node.DOF_LABELS,
		// newDofLabel);
		// BooleanPointValues newRestraints = new BooleanPointValues();
		// newRestraints.addPointValue(false);
		// newRestraints.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(k).setNodeValues(Node.RESTRAINTS,
		// newRestraints);
		// ArrayList<EnrichmentType> newEnrichmentArray = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(k).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray);
		// }

		// use para gerar o codigo e depois cole
		// for(int i=19; i<67; i++){
		// System.out.println("StringPointValues newDofLabel"+i+" = new StringPointValues();");
		// System.out.println("newDofLabel"+i+".addPointValue(\"dx\");");
		// System.out.println("newDofLabel"+i+".addPointValue(\"dy\");");
		// System.out.println("this.getAssembler().getModel().getNodesList().get("+i+").setNodeValues(Node.DOF_LABELS, newDofLabel"+i+");");
		// System.out.println("BooleanPointValues newRestraints"+i+" = new BooleanPointValues();");
		// System.out.println("newRestraints"+i+".addPointValue(false);");
		// System.out.println("newRestraints"+i+".addPointValue(false);");
		// System.out.println("this.getAssembler().getModel().getNodesList().get("+i+").setNodeValues(Node.RESTRAINTS, newRestraints"+i+");");
		// System.out.println("ArrayList<EnrichmentType> newEnrichmentArray"+i+" = new ArrayList<EnrichmentType>();");
		// System.out.println("this.getAssembler().getModel().getNodesList().get("+i+").setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray"+i+");");
		// System.out.println("");
		// }
		// use para gerar o codigo e depois cole

		StringPointValues newDofLabel = new StringPointValues();
		newDofLabel.addPointValue("dx");
		newDofLabel.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(0).setNodeValues(Node.DOF_LABELS, newDofLabel);
		BooleanPointValues newRestraints = new BooleanPointValues();
		newRestraints.addPointValue(false);
		newRestraints.addPointValue(false);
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
		newRestraints2.addPointValue(false);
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

		StringPointValues newDofLabel4 = new StringPointValues();
		newDofLabel4.addPointValue("dx");
		newDofLabel4.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.DOF_LABELS, newDofLabel4);
		BooleanPointValues newRestraints4 = new BooleanPointValues();
		newRestraints4.addPointValue(false);
		newRestraints4.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.RESTRAINTS, newRestraints4);
		ArrayList<EnrichmentType> newEnrichmentArray4 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(4).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray4);

		StringPointValues newDofLabel5 = new StringPointValues();
		newDofLabel5.addPointValue("dx");
		newDofLabel5.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.DOF_LABELS, newDofLabel5);
		BooleanPointValues newRestraints5 = new BooleanPointValues();
		newRestraints5.addPointValue(false);
		newRestraints5.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.RESTRAINTS, newRestraints5);
		ArrayList<EnrichmentType> newEnrichmentArray5 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(5).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray5);

		StringPointValues newDofLabel6 = new StringPointValues();
		newDofLabel6.addPointValue("dx");
		newDofLabel6.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.DOF_LABELS, newDofLabel6);
		BooleanPointValues newRestraints6 = new BooleanPointValues();
		newRestraints6.addPointValue(false);
		newRestraints6.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.RESTRAINTS, newRestraints6);
		ArrayList<EnrichmentType> newEnrichmentArray6 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(6).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray6);

		StringPointValues newDofLabel7 = new StringPointValues();
		newDofLabel7.addPointValue("dx");
		newDofLabel7.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.DOF_LABELS, newDofLabel7);
		BooleanPointValues newRestraints7 = new BooleanPointValues();
		newRestraints7.addPointValue(false);
		newRestraints7.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.RESTRAINTS, newRestraints7);
		ArrayList<EnrichmentType> newEnrichmentArray7 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(7).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray7);

		StringPointValues newDofLabel8 = new StringPointValues();
		newDofLabel8.addPointValue("dx");
		newDofLabel8.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.DOF_LABELS, newDofLabel8);
		BooleanPointValues newRestraints8 = new BooleanPointValues();
		newRestraints8.addPointValue(false);
		newRestraints8.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.RESTRAINTS, newRestraints8);
		ArrayList<EnrichmentType> newEnrichmentArray8 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(8).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray8);

		StringPointValues newDofLabel9 = new StringPointValues();
		newDofLabel9.addPointValue("dx");
		newDofLabel9.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(9).setNodeValues(Node.DOF_LABELS, newDofLabel9);
		BooleanPointValues newRestraints9 = new BooleanPointValues();
		newRestraints9.addPointValue(false);
		newRestraints9.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(9).setNodeValues(Node.RESTRAINTS, newRestraints9);
		ArrayList<EnrichmentType> newEnrichmentArray9 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(9).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray9);

		StringPointValues newDofLabel10 = new StringPointValues();
		newDofLabel10.addPointValue("dx");
		newDofLabel10.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(10).setNodeValues(Node.DOF_LABELS, newDofLabel10);
		BooleanPointValues newRestraints10 = new BooleanPointValues();
		newRestraints10.addPointValue(false);
		newRestraints10.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(10).setNodeValues(Node.RESTRAINTS, newRestraints10);
		ArrayList<EnrichmentType> newEnrichmentArray10 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(10).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray10);

		StringPointValues newDofLabel11 = new StringPointValues();
		newDofLabel11.addPointValue("dx");
		newDofLabel11.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(11).setNodeValues(Node.DOF_LABELS, newDofLabel8);
		BooleanPointValues newRestraints11 = new BooleanPointValues();
		newRestraints11.addPointValue(false);
		newRestraints11.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(11).setNodeValues(Node.RESTRAINTS, newRestraints11);
		ArrayList<EnrichmentType> newEnrichmentArray11 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(11).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray11);

		StringPointValues newDofLabel12 = new StringPointValues();
		newDofLabel12.addPointValue("dx");
		newDofLabel12.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(12).setNodeValues(Node.DOF_LABELS, newDofLabel12);
		BooleanPointValues newRestraints12 = new BooleanPointValues();
		newRestraints12.addPointValue(false);
		newRestraints12.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(12).setNodeValues(Node.RESTRAINTS, newRestraints12);
		ArrayList<EnrichmentType> newEnrichmentArray12 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(12).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray12);

		StringPointValues newDofLabel13 = new StringPointValues();
		newDofLabel13.addPointValue("dx");
		newDofLabel13.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(13).setNodeValues(Node.DOF_LABELS, newDofLabel13);
		BooleanPointValues newRestraints13 = new BooleanPointValues();
		newRestraints13.addPointValue(false);
		newRestraints13.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(13).setNodeValues(Node.RESTRAINTS, newRestraints13);
		ArrayList<EnrichmentType> newEnrichmentArray13 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(13).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray13);

		StringPointValues newDofLabel14 = new StringPointValues();
		newDofLabel14.addPointValue("dx");
		newDofLabel14.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(14).setNodeValues(Node.DOF_LABELS, newDofLabel14);
		BooleanPointValues newRestraints14 = new BooleanPointValues();
		newRestraints14.addPointValue(false);
		newRestraints14.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(14).setNodeValues(Node.RESTRAINTS, newRestraints14);
		ArrayList<EnrichmentType> newEnrichmentArray14 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(14).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray14);

		StringPointValues newDofLabel15 = new StringPointValues();
		newDofLabel15.addPointValue("dx");
		newDofLabel15.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(15).setNodeValues(Node.DOF_LABELS, newDofLabel15);
		BooleanPointValues newRestraints15 = new BooleanPointValues();
		newRestraints15.addPointValue(false);
		newRestraints15.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(15).setNodeValues(Node.RESTRAINTS, newRestraints15);
		ArrayList<EnrichmentType> newEnrichmentArray15 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(15).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray15);

		StringPointValues newDofLabel16 = new StringPointValues();
		newDofLabel16.addPointValue("dx");
		newDofLabel16.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(16).setNodeValues(Node.DOF_LABELS, newDofLabel16);
		BooleanPointValues newRestraints16 = new BooleanPointValues();
		newRestraints16.addPointValue(false);
		newRestraints16.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(16).setNodeValues(Node.RESTRAINTS, newRestraints16);
		ArrayList<EnrichmentType> newEnrichmentArray16 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(16).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray16);

		StringPointValues newDofLabel17 = new StringPointValues();
		newDofLabel17.addPointValue("dx");
		newDofLabel17.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(17).setNodeValues(Node.DOF_LABELS, newDofLabel17);
		BooleanPointValues newRestraints17 = new BooleanPointValues();
		newRestraints17.addPointValue(false);
		newRestraints17.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(17).setNodeValues(Node.RESTRAINTS, newRestraints17);
		ArrayList<EnrichmentType> newEnrichmentArray17 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(17).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray17);

		StringPointValues newDofLabel18 = new StringPointValues();
		newDofLabel18.addPointValue("dx");
		newDofLabel18.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(18).setNodeValues(Node.DOF_LABELS, newDofLabel18);
		BooleanPointValues newRestraints18 = new BooleanPointValues();
		newRestraints18.addPointValue(false);
		newRestraints18.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(18).setNodeValues(Node.RESTRAINTS, newRestraints18);
		ArrayList<EnrichmentType> newEnrichmentArray18 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(18).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray18);

		StringPointValues newDofLabel19 = new StringPointValues();
		newDofLabel19.addPointValue("dx");
		newDofLabel19.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(19).setNodeValues(Node.DOF_LABELS, newDofLabel19);
		BooleanPointValues newRestraints19 = new BooleanPointValues();
		newRestraints19.addPointValue(false);
		newRestraints19.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(19).setNodeValues(Node.RESTRAINTS, newRestraints19);
		ArrayList<EnrichmentType> newEnrichmentArray19 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(19).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray19);

		StringPointValues newDofLabel20 = new StringPointValues();
		newDofLabel20.addPointValue("dx");
		newDofLabel20.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(20).setNodeValues(Node.DOF_LABELS, newDofLabel20);
		BooleanPointValues newRestraints20 = new BooleanPointValues();
		newRestraints20.addPointValue(false);
		newRestraints20.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(20).setNodeValues(Node.RESTRAINTS, newRestraints20);
		ArrayList<EnrichmentType> newEnrichmentArray20 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(20).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray20);

		StringPointValues newDofLabel21 = new StringPointValues();
		newDofLabel21.addPointValue("dx");
		newDofLabel21.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(21).setNodeValues(Node.DOF_LABELS, newDofLabel21);
		BooleanPointValues newRestraints21 = new BooleanPointValues();
		newRestraints21.addPointValue(false);
		newRestraints21.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(21).setNodeValues(Node.RESTRAINTS, newRestraints21);
		ArrayList<EnrichmentType> newEnrichmentArray21 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(21).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray21);

		StringPointValues newDofLabel22 = new StringPointValues();
		newDofLabel22.addPointValue("dx");
		newDofLabel22.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(22).setNodeValues(Node.DOF_LABELS, newDofLabel22);
		BooleanPointValues newRestraints22 = new BooleanPointValues();
		newRestraints22.addPointValue(false);
		newRestraints22.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(22).setNodeValues(Node.RESTRAINTS, newRestraints22);
		ArrayList<EnrichmentType> newEnrichmentArray22 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(22).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray22);

		StringPointValues newDofLabel23 = new StringPointValues();
		newDofLabel23.addPointValue("dx");
		newDofLabel23.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(23).setNodeValues(Node.DOF_LABELS, newDofLabel23);
		BooleanPointValues newRestraints23 = new BooleanPointValues();
		newRestraints23.addPointValue(false);
		newRestraints23.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(23).setNodeValues(Node.RESTRAINTS, newRestraints23);
		ArrayList<EnrichmentType> newEnrichmentArray23 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(23).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray23);

		StringPointValues newDofLabel24 = new StringPointValues();
		newDofLabel24.addPointValue("dx");
		newDofLabel24.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(24).setNodeValues(Node.DOF_LABELS, newDofLabel24);
		BooleanPointValues newRestraints24 = new BooleanPointValues();
		newRestraints24.addPointValue(false);
		newRestraints24.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(24).setNodeValues(Node.RESTRAINTS, newRestraints24);
		ArrayList<EnrichmentType> newEnrichmentArray24 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(24).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray24);

		StringPointValues newDofLabel25 = new StringPointValues();
		newDofLabel25.addPointValue("dx");
		newDofLabel25.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(25).setNodeValues(Node.DOF_LABELS, newDofLabel25);
		BooleanPointValues newRestraints25 = new BooleanPointValues();
		newRestraints25.addPointValue(false);
		newRestraints25.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(25).setNodeValues(Node.RESTRAINTS, newRestraints25);
		ArrayList<EnrichmentType> newEnrichmentArray25 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(25).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray25);

		StringPointValues newDofLabel26 = new StringPointValues();
		newDofLabel26.addPointValue("dx");
		newDofLabel26.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(26).setNodeValues(Node.DOF_LABELS, newDofLabel26);
		BooleanPointValues newRestraints26 = new BooleanPointValues();
		newRestraints26.addPointValue(false);
		newRestraints26.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(26).setNodeValues(Node.RESTRAINTS, newRestraints26);
		ArrayList<EnrichmentType> newEnrichmentArray26 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(26).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray26);

		StringPointValues newDofLabel27 = new StringPointValues();
		newDofLabel27.addPointValue("dx");
		newDofLabel27.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(27).setNodeValues(Node.DOF_LABELS, newDofLabel27);
		BooleanPointValues newRestraints27 = new BooleanPointValues();
		newRestraints27.addPointValue(false);
		newRestraints27.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(27).setNodeValues(Node.RESTRAINTS, newRestraints27);
		ArrayList<EnrichmentType> newEnrichmentArray27 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(27).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray27);

		StringPointValues newDofLabel28 = new StringPointValues();
		newDofLabel28.addPointValue("dx");
		newDofLabel28.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(28).setNodeValues(Node.DOF_LABELS, newDofLabel28);
		BooleanPointValues newRestraints28 = new BooleanPointValues();
		newRestraints28.addPointValue(false);
		newRestraints28.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(28).setNodeValues(Node.RESTRAINTS, newRestraints28);
		ArrayList<EnrichmentType> newEnrichmentArray28 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(28).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray28);

		StringPointValues newDofLabel29 = new StringPointValues();
		newDofLabel29.addPointValue("dx");
		newDofLabel29.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(29).setNodeValues(Node.DOF_LABELS, newDofLabel29);
		BooleanPointValues newRestraints29 = new BooleanPointValues();
		newRestraints29.addPointValue(false);
		newRestraints29.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(29).setNodeValues(Node.RESTRAINTS, newRestraints29);
		ArrayList<EnrichmentType> newEnrichmentArray29 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(29).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray29);

		StringPointValues newDofLabel30 = new StringPointValues();
		newDofLabel30.addPointValue("dx");
		newDofLabel30.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(30).setNodeValues(Node.DOF_LABELS, newDofLabel30);
		BooleanPointValues newRestraints30 = new BooleanPointValues();
		newRestraints30.addPointValue(false);
		newRestraints30.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(30).setNodeValues(Node.RESTRAINTS, newRestraints30);
		ArrayList<EnrichmentType> newEnrichmentArray30 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(30).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray30);

		StringPointValues newDofLabel31 = new StringPointValues();
		newDofLabel31.addPointValue("dx");
		newDofLabel31.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(31).setNodeValues(Node.DOF_LABELS, newDofLabel31);
		BooleanPointValues newRestraints31 = new BooleanPointValues();
		newRestraints31.addPointValue(false);
		newRestraints31.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(31).setNodeValues(Node.RESTRAINTS, newRestraints31);
		ArrayList<EnrichmentType> newEnrichmentArray31 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(31).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray31);

		StringPointValues newDofLabel32 = new StringPointValues();
		newDofLabel32.addPointValue("dx");
		newDofLabel32.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(32).setNodeValues(Node.DOF_LABELS, newDofLabel32);
		BooleanPointValues newRestraints32 = new BooleanPointValues();
		newRestraints32.addPointValue(false);
		newRestraints32.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(32).setNodeValues(Node.RESTRAINTS, newRestraints32);
		ArrayList<EnrichmentType> newEnrichmentArray32 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(32).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray32);

		StringPointValues newDofLabel33 = new StringPointValues();
		newDofLabel33.addPointValue("dx");
		newDofLabel33.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(33).setNodeValues(Node.DOF_LABELS, newDofLabel33);
		BooleanPointValues newRestraints33 = new BooleanPointValues();
		newRestraints33.addPointValue(false);
		newRestraints33.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(33).setNodeValues(Node.RESTRAINTS, newRestraints33);
		ArrayList<EnrichmentType> newEnrichmentArray33 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(33).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray33);

		StringPointValues newDofLabel34 = new StringPointValues();
		newDofLabel34.addPointValue("dx");
		newDofLabel34.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(34).setNodeValues(Node.DOF_LABELS, newDofLabel34);
		BooleanPointValues newRestraints34 = new BooleanPointValues();
		newRestraints34.addPointValue(false);
		newRestraints34.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(34).setNodeValues(Node.RESTRAINTS, newRestraints34);
		ArrayList<EnrichmentType> newEnrichmentArray34 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(34).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray34);

		StringPointValues newDofLabel35 = new StringPointValues();
		newDofLabel35.addPointValue("dx");
		newDofLabel35.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(35).setNodeValues(Node.DOF_LABELS, newDofLabel35);
		BooleanPointValues newRestraints35 = new BooleanPointValues();
		newRestraints35.addPointValue(false);
		newRestraints35.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(35).setNodeValues(Node.RESTRAINTS, newRestraints35);
		ArrayList<EnrichmentType> newEnrichmentArray35 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(35).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray35);

		StringPointValues newDofLabel36 = new StringPointValues();
		newDofLabel36.addPointValue("dx");
		newDofLabel36.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(36).setNodeValues(Node.DOF_LABELS, newDofLabel36);
		BooleanPointValues newRestraints36 = new BooleanPointValues();
		newRestraints36.addPointValue(false);
		newRestraints36.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(36).setNodeValues(Node.RESTRAINTS, newRestraints36);
		ArrayList<EnrichmentType> newEnrichmentArray36 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(36).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray36);

		StringPointValues newDofLabel37 = new StringPointValues();
		newDofLabel37.addPointValue("dx");
		newDofLabel37.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(37).setNodeValues(Node.DOF_LABELS, newDofLabel37);
		BooleanPointValues newRestraints37 = new BooleanPointValues();
		newRestraints37.addPointValue(false);
		newRestraints37.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(37).setNodeValues(Node.RESTRAINTS, newRestraints37);
		ArrayList<EnrichmentType> newEnrichmentArray37 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(37).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray37);

		StringPointValues newDofLabel38 = new StringPointValues();
		newDofLabel38.addPointValue("dx");
		newDofLabel38.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(38).setNodeValues(Node.DOF_LABELS, newDofLabel38);
		BooleanPointValues newRestraints38 = new BooleanPointValues();
		newRestraints38.addPointValue(false);
		newRestraints38.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(38).setNodeValues(Node.RESTRAINTS, newRestraints38);
		ArrayList<EnrichmentType> newEnrichmentArray38 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(38).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray38);

		StringPointValues newDofLabel39 = new StringPointValues();
		newDofLabel39.addPointValue("dx");
		newDofLabel39.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(39).setNodeValues(Node.DOF_LABELS, newDofLabel39);
		BooleanPointValues newRestraints39 = new BooleanPointValues();
		newRestraints39.addPointValue(false);
		newRestraints39.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(39).setNodeValues(Node.RESTRAINTS, newRestraints39);
		ArrayList<EnrichmentType> newEnrichmentArray39 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(39).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray39);

		StringPointValues newDofLabel40 = new StringPointValues();
		newDofLabel40.addPointValue("dx");
		newDofLabel40.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(40).setNodeValues(Node.DOF_LABELS, newDofLabel40);
		BooleanPointValues newRestraints40 = new BooleanPointValues();
		newRestraints40.addPointValue(false);
		newRestraints40.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(40).setNodeValues(Node.RESTRAINTS, newRestraints40);
		ArrayList<EnrichmentType> newEnrichmentArray40 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(40).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray40);

		StringPointValues newDofLabel41 = new StringPointValues();
		newDofLabel41.addPointValue("dx");
		newDofLabel41.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(41).setNodeValues(Node.DOF_LABELS, newDofLabel41);
		BooleanPointValues newRestraints41 = new BooleanPointValues();
		newRestraints41.addPointValue(false);
		newRestraints41.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(41).setNodeValues(Node.RESTRAINTS, newRestraints41);
		ArrayList<EnrichmentType> newEnrichmentArray41 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(41).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray41);

		StringPointValues newDofLabel42 = new StringPointValues();
		newDofLabel42.addPointValue("dx");
		newDofLabel42.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(42).setNodeValues(Node.DOF_LABELS, newDofLabel42);
		BooleanPointValues newRestraints42 = new BooleanPointValues();
		newRestraints42.addPointValue(false);
		newRestraints42.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(42).setNodeValues(Node.RESTRAINTS, newRestraints42);
		ArrayList<EnrichmentType> newEnrichmentArray42 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(42).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray42);

		StringPointValues newDofLabel43 = new StringPointValues();
		newDofLabel43.addPointValue("dx");
		newDofLabel43.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(43).setNodeValues(Node.DOF_LABELS, newDofLabel43);
		BooleanPointValues newRestraints43 = new BooleanPointValues();
		newRestraints43.addPointValue(false);
		newRestraints43.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(43).setNodeValues(Node.RESTRAINTS, newRestraints43);
		ArrayList<EnrichmentType> newEnrichmentArray43 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(43).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray43);

		StringPointValues newDofLabel44 = new StringPointValues();
		newDofLabel44.addPointValue("dx");
		newDofLabel44.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(44).setNodeValues(Node.DOF_LABELS, newDofLabel44);
		BooleanPointValues newRestraints44 = new BooleanPointValues();
		newRestraints44.addPointValue(false);
		newRestraints44.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(44).setNodeValues(Node.RESTRAINTS, newRestraints44);
		ArrayList<EnrichmentType> newEnrichmentArray44 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(44).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray44);

		StringPointValues newDofLabel45 = new StringPointValues();
		newDofLabel45.addPointValue("dx");
		newDofLabel45.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(45).setNodeValues(Node.DOF_LABELS, newDofLabel45);
		BooleanPointValues newRestraints45 = new BooleanPointValues();
		newRestraints45.addPointValue(false);
		newRestraints45.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(45).setNodeValues(Node.RESTRAINTS, newRestraints45);
		ArrayList<EnrichmentType> newEnrichmentArray45 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(45).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray45);

		StringPointValues newDofLabel46 = new StringPointValues();
		newDofLabel46.addPointValue("dx");
		newDofLabel46.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(46).setNodeValues(Node.DOF_LABELS, newDofLabel46);
		BooleanPointValues newRestraints46 = new BooleanPointValues();
		newRestraints46.addPointValue(false);
		newRestraints46.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(46).setNodeValues(Node.RESTRAINTS, newRestraints46);
		ArrayList<EnrichmentType> newEnrichmentArray46 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(46).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray46);

		StringPointValues newDofLabel47 = new StringPointValues();
		newDofLabel47.addPointValue("dx");
		newDofLabel47.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(47).setNodeValues(Node.DOF_LABELS, newDofLabel47);
		BooleanPointValues newRestraints47 = new BooleanPointValues();
		newRestraints47.addPointValue(false);
		newRestraints47.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(47).setNodeValues(Node.RESTRAINTS, newRestraints47);
		ArrayList<EnrichmentType> newEnrichmentArray47 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(47).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray47);

		StringPointValues newDofLabel48 = new StringPointValues();
		newDofLabel48.addPointValue("dx");
		newDofLabel48.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(48).setNodeValues(Node.DOF_LABELS, newDofLabel48);
		BooleanPointValues newRestraints48 = new BooleanPointValues();
		newRestraints48.addPointValue(false);
		newRestraints48.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(48).setNodeValues(Node.RESTRAINTS, newRestraints48);
		ArrayList<EnrichmentType> newEnrichmentArray48 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(48).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray48);

		StringPointValues newDofLabel49 = new StringPointValues();
		newDofLabel49.addPointValue("dx");
		newDofLabel49.addPointValue("dy");
		this.getAssembler().getModel().getNodesList().get(49).setNodeValues(Node.DOF_LABELS, newDofLabel49);
		BooleanPointValues newRestraints49 = new BooleanPointValues();
		newRestraints49.addPointValue(false);
		newRestraints49.addPointValue(false);
		this.getAssembler().getModel().getNodesList().get(49).setNodeValues(Node.RESTRAINTS, newRestraints49);
		ArrayList<EnrichmentType> newEnrichmentArray49 = new ArrayList<EnrichmentType>();
		this.getAssembler().getModel().getNodesList().get(49).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray49);

		// StringPointValues newDofLabel50 = new StringPointValues();
		// newDofLabel50.addPointValue("dx");
		// newDofLabel50.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(50).setNodeValues(Node.DOF_LABELS,
		// newDofLabel50);
		// BooleanPointValues newRestraints50 = new BooleanPointValues();
		// newRestraints50.addPointValue(false);
		// newRestraints50.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(50).setNodeValues(Node.RESTRAINTS,
		// newRestraints50);
		// ArrayList<EnrichmentType> newEnrichmentArray50 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(50).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray50);
		//
		// StringPointValues newDofLabel51 = new StringPointValues();
		// newDofLabel51.addPointValue("dx");
		// newDofLabel51.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(51).setNodeValues(Node.DOF_LABELS,
		// newDofLabel51);
		// BooleanPointValues newRestraints51 = new BooleanPointValues();
		// newRestraints51.addPointValue(false);
		// newRestraints51.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(51).setNodeValues(Node.RESTRAINTS,
		// newRestraints51);
		// ArrayList<EnrichmentType> newEnrichmentArray51 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(51).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray51);
		//
		// StringPointValues newDofLabel52 = new StringPointValues();
		// newDofLabel52.addPointValue("dx");
		// newDofLabel52.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(52).setNodeValues(Node.DOF_LABELS,
		// newDofLabel52);
		// BooleanPointValues newRestraints52 = new BooleanPointValues();
		// newRestraints52.addPointValue(false);
		// newRestraints52.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(52).setNodeValues(Node.RESTRAINTS,
		// newRestraints52);
		// ArrayList<EnrichmentType> newEnrichmentArray52 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(52).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray52);
		//
		// StringPointValues newDofLabel53 = new StringPointValues();
		// newDofLabel53.addPointValue("dx");
		// newDofLabel53.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(53).setNodeValues(Node.DOF_LABELS,
		// newDofLabel53);
		// BooleanPointValues newRestraints53 = new BooleanPointValues();
		// newRestraints53.addPointValue(false);
		// newRestraints53.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(53).setNodeValues(Node.RESTRAINTS,
		// newRestraints53);
		// ArrayList<EnrichmentType> newEnrichmentArray53 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(53).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray53);
		//
		// StringPointValues newDofLabel54 = new StringPointValues();
		// newDofLabel54.addPointValue("dx");
		// newDofLabel54.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(54).setNodeValues(Node.DOF_LABELS,
		// newDofLabel54);
		// BooleanPointValues newRestraints54 = new BooleanPointValues();
		// newRestraints54.addPointValue(false);
		// newRestraints54.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(54).setNodeValues(Node.RESTRAINTS,
		// newRestraints54);
		// ArrayList<EnrichmentType> newEnrichmentArray54 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(54).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray54);
		//
		// StringPointValues newDofLabel55 = new StringPointValues();
		// newDofLabel55.addPointValue("dx");
		// newDofLabel55.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(55).setNodeValues(Node.DOF_LABELS,
		// newDofLabel55);
		// BooleanPointValues newRestraints55 = new BooleanPointValues();
		// newRestraints55.addPointValue(false);
		// newRestraints55.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(55).setNodeValues(Node.RESTRAINTS,
		// newRestraints55);
		// ArrayList<EnrichmentType> newEnrichmentArray55 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(55).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray55);
		//
		// StringPointValues newDofLabel56 = new StringPointValues();
		// newDofLabel56.addPointValue("dx");
		// newDofLabel56.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(56).setNodeValues(Node.DOF_LABELS,
		// newDofLabel56);
		// BooleanPointValues newRestraints56 = new BooleanPointValues();
		// newRestraints56.addPointValue(false);
		// newRestraints56.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(56).setNodeValues(Node.RESTRAINTS,
		// newRestraints56);
		// ArrayList<EnrichmentType> newEnrichmentArray56 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(56).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray56);
		//
		// StringPointValues newDofLabel57 = new StringPointValues();
		// newDofLabel57.addPointValue("dx");
		// newDofLabel57.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(57).setNodeValues(Node.DOF_LABELS,
		// newDofLabel57);
		// BooleanPointValues newRestraints57 = new BooleanPointValues();
		// newRestraints57.addPointValue(false);
		// newRestraints57.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(57).setNodeValues(Node.RESTRAINTS,
		// newRestraints57);
		// ArrayList<EnrichmentType> newEnrichmentArray57 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(57).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray57);
		//
		// StringPointValues newDofLabel58 = new StringPointValues();
		// newDofLabel58.addPointValue("dx");
		// newDofLabel58.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(58).setNodeValues(Node.DOF_LABELS,
		// newDofLabel58);
		// BooleanPointValues newRestraints58 = new BooleanPointValues();
		// newRestraints58.addPointValue(false);
		// newRestraints58.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(58).setNodeValues(Node.RESTRAINTS,
		// newRestraints58);
		// ArrayList<EnrichmentType> newEnrichmentArray58 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(58).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray58);
		//
		// StringPointValues newDofLabel59 = new StringPointValues();
		// newDofLabel59.addPointValue("dx");
		// newDofLabel59.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(59).setNodeValues(Node.DOF_LABELS,
		// newDofLabel59);
		// BooleanPointValues newRestraints59 = new BooleanPointValues();
		// newRestraints59.addPointValue(false);
		// newRestraints59.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(59).setNodeValues(Node.RESTRAINTS,
		// newRestraints59);
		// ArrayList<EnrichmentType> newEnrichmentArray59 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(59).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray59);
		//
		// StringPointValues newDofLabel60 = new StringPointValues();
		// newDofLabel60.addPointValue("dx");
		// newDofLabel60.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(60).setNodeValues(Node.DOF_LABELS,
		// newDofLabel60);
		// BooleanPointValues newRestraints60 = new BooleanPointValues();
		// newRestraints60.addPointValue(false);
		// newRestraints60.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(60).setNodeValues(Node.RESTRAINTS,
		// newRestraints60);
		// ArrayList<EnrichmentType> newEnrichmentArray60 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(60).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray60);
		//
		// StringPointValues newDofLabel61 = new StringPointValues();
		// newDofLabel61.addPointValue("dx");
		// newDofLabel61.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(61).setNodeValues(Node.DOF_LABELS,
		// newDofLabel61);
		// BooleanPointValues newRestraints61 = new BooleanPointValues();
		// newRestraints61.addPointValue(false);
		// newRestraints61.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(61).setNodeValues(Node.RESTRAINTS,
		// newRestraints61);
		// ArrayList<EnrichmentType> newEnrichmentArray61 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(61).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray61);
		//
		// StringPointValues newDofLabel62 = new StringPointValues();
		// newDofLabel62.addPointValue("dx");
		// newDofLabel62.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(62).setNodeValues(Node.DOF_LABELS,
		// newDofLabel62);
		// BooleanPointValues newRestraints62 = new BooleanPointValues();
		// newRestraints62.addPointValue(false);
		// newRestraints62.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(62).setNodeValues(Node.RESTRAINTS,
		// newRestraints62);
		// ArrayList<EnrichmentType> newEnrichmentArray62 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(62).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray62);
		//
		// StringPointValues newDofLabel63 = new StringPointValues();
		// newDofLabel63.addPointValue("dx");
		// newDofLabel63.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(63).setNodeValues(Node.DOF_LABELS,
		// newDofLabel63);
		// BooleanPointValues newRestraints63 = new BooleanPointValues();
		// newRestraints63.addPointValue(false);
		// newRestraints63.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(63).setNodeValues(Node.RESTRAINTS,
		// newRestraints63);
		// ArrayList<EnrichmentType> newEnrichmentArray63 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(63).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray63);
		//
		// StringPointValues newDofLabel64 = new StringPointValues();
		// newDofLabel64.addPointValue("dx");
		// newDofLabel64.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(64).setNodeValues(Node.DOF_LABELS,
		// newDofLabel64);
		// BooleanPointValues newRestraints64 = new BooleanPointValues();
		// newRestraints64.addPointValue(false);
		// newRestraints64.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(64).setNodeValues(Node.RESTRAINTS,
		// newRestraints64);
		// ArrayList<EnrichmentType> newEnrichmentArray64 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(64).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray64);
		//
		// StringPointValues newDofLabel65 = new StringPointValues();
		// newDofLabel65.addPointValue("dx");
		// newDofLabel65.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(65).setNodeValues(Node.DOF_LABELS,
		// newDofLabel65);
		// BooleanPointValues newRestraints65 = new BooleanPointValues();
		// newRestraints65.addPointValue(false);
		// newRestraints65.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(65).setNodeValues(Node.RESTRAINTS,
		// newRestraints65);
		// ArrayList<EnrichmentType> newEnrichmentArray65 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(65).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray65);
		//
		// StringPointValues newDofLabel66 = new StringPointValues();
		// newDofLabel66.addPointValue("dx");
		// newDofLabel66.addPointValue("dy");
		// this.getAssembler().getModel().getNodesList().get(66).setNodeValues(Node.DOF_LABELS,
		// newDofLabel66);
		// BooleanPointValues newRestraints66 = new BooleanPointValues();
		// newRestraints66.addPointValue(false);
		// newRestraints66.addPointValue(false);
		// this.getAssembler().getModel().getNodesList().get(66).setNodeValues(Node.RESTRAINTS,
		// newRestraints66);
		// ArrayList<EnrichmentType> newEnrichmentArray66 = new
		// ArrayList<EnrichmentType>();
		// this.getAssembler().getModel().getNodesList().get(66).setNodeValues(Node.ENRICHMENT_TYPE,
		// newEnrichmentArray66);

	}

	public void setLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
		// percorre elementos do modelo global
		for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {
			GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
			// Informing that now we are in step 3 analysis
			fatherElement.setElementValues(fatherElement.STEP_GL, 3);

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
					ArrayList<String> sonListString = fatherInfo.get(j);
					ArrayList<Element> sonListElement = this.stringToElement(sonListString);

					for (int m = 0; m < sonListElement.size(); m++) {
						((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
					}
				}
			}
		}
	}

	public ArrayList<Element> stringToElement(ArrayList<String> sonListString) {
		ArrayList<Element> sonListElement = new ArrayList<Element>();
		for (int i = 0; i < sonListString.size(); i++) {
			for (int j = 0; j < this.localAssemblerList.size(); j++) {
				for (int k = 0; k < this.localAssemblerList.get(j).getModel().getElementsList().size(); k++) {
					if (sonListString.get(i) == this.localAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()) {
						sonListElement.add(this.localAssemblerList.get(j).getModel().getElementsList().get(k));
					}
				}
			}
		}
		return sonListElement;
	}

	// b coordenada global e e1 elemento em que a coordenada global esta
	public IVector giveMeDisplacement(double[] b, GFemElement e1) {
		double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
		double[] nodalDisplacementOnDouble = e1.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
			nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
			nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
		}
		IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
		IVector desloca = shapeF.mulDiagonal(nodalDisplacement);
		return desloca;
	}

}
