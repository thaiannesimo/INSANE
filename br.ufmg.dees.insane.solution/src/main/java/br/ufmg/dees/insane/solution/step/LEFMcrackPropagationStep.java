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
package br.ufmg.dees.insane.solution.step;

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.GFemReissnerMindlinPlate;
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
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpCloudModel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.solution.J_integral.J_integral;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.parser.femParser;
import br.ufmg.dees.insane.solution.solverAdapter.SolverAdapter;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearAlgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearAlgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Linear Solver for LEFM crack propagation process for each step.
 * It's based on SteadyState class.
 * @author Mohammad Malekan, Samuel Penna, Felicio Barros, Roque Pitangueira
 * @since June 2016
 */
public class LEFMcrackPropagationStep extends Observable implements Step, Cloneable, Serializable {

	private static final long serialVersionUID = 1L;
	
	private int solverType;
	private final LinearEquationSystems sel = new LinearEquationSystems();
	private Assembler assembler;
	private LoadCombination loadCombination;
	private ValueCombination restraintCombination;
	private J_integral J_integral;
	private femParser femPars;

	/** {@inheritDoc} */
	@Override
	public Assembler getAssembler() {
		return this.assembler;
	}

	/** {@inheritDoc} */
	@Override
	public void setAssembler(Assembler asb) {
		this.assembler = asb;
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
		if (assembler.getSizeOfXu() != 0) {
			sel.setBVector(new IVector(assembler.getSizeOfXu()));
			assembler.addLoading(loadCombination);
			if ((assembler instanceof GFemAssembler) && (this.restraintCombination != null))  {
				((GFemAssembler) assembler).addRestraints(restraintCombination);
			}
			IVector v = assembler.getNp();
			sel.addToBVector(v);
			sel.addToBVector(assembler.getEp());		
			sel.addToBVector(this.getCupXp());
	
			if (this.assembler.getModel() instanceof MfreeModel || this.assembler.getModel() instanceof HpCloudModel) {
				if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
					IVector f = null;
					if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
						f = ((MfreeAssembler) this.assembler).getQlm();
					} else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
						f = ((MfreeAssembler) this.assembler).getRpm();
					} else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
						f = ((MfreeAssembler) this.assembler).getRNm();
					}
					sel.addToBVector(f);
				}
			}
			
			long startTime = System.currentTimeMillis();
			IMatrix cuu = assembler.getCuu();
			long endTime = System.currentTimeMillis();
			//System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(), (endTime - startTime));
			sel.setAMatrix(cuu);
			
			// Choice of the solver:
			startTime = System.currentTimeMillis();
			String solverName = new String();
			if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned Conjugate Gradients
				sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());
				solverName = "babuskaSolverWithPCCGDiag";
			} else if (this.getSolverType() == 2) { // Babuska Method with Crout
				sel.babuskaSolverWithCrout(cuu, sel.getBVector());
				solverName = "babuskaSolverWithCrout";
	
			} else if (this.getSolverType() == 3) { // Babuska Method with Cholesky
				sel.babuskaSolverWithCholesky(cuu, sel.getBVector());
				solverName = "babuskaSolverWithCholesky";
	
			} else if (this.getSolverType() == 4) { // Babuska Method with with Pre-Conditioned Conjugate Gradients and Cholesky
				sel.babuskaSolverWithPCCGCholInc(cuu, sel.getBVector());
				solverName = "babuskaSolverWithPCCGCholInc";
	
			} else if (this.getSolverType() == 5) { // Cholesky Method
				sel.choleskySolver(cuu, sel.getBVector());
				solverName = "Cholesky";
	
			} else if (this.getSolverType() == 6) { // Crout Method
				sel.croutSolver(cuu, sel.getBVector());
				solverName = "Crout";
	
			} else if (this.getSolverType() == 7) { // Pre-Conditioned Conjugate Gradients Method
				sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
				solverName = "preconditionedConjugateGradientsSolver";
	
			} else if (this.getSolverType() == 9) { // LDL^T Skyline
				sel.setXVector(((SkylineMatrix) cuu).ldltSolver(sel.getBVector(), 3));
				solverName = "LDL^T Skyline";
	
			} else if (this.getSolverType() == 100) { // Flame 
				double[] w = new double[sel.getBVector().getSize()];
				w = ((FlameMatrix) cuu).flameSolve(sel.getBVector().getVector(), w, sel.getBVector().getSize(), 1);
				sel.setXVector(new IVector(w));
				solverName = "Flame";
	
			} else if (this.getSolverType() == 200) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).sparseSolver2(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));
				solverName = "SuiteSparse/umfpack";
	
			} else if (this.getSolverType() == 201) { // SuiteSparse
				double[] w = new double[sel.getBVector().getSize()];
				w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
				sel.setXVector(new IVector(w));
				solverName = "SuiteSparse/umfpack (Babuska)";
	
			} else {
				sel.croutSolver(cuu, sel.getBVector());
				solverName = "Default (Crout)";
			}
	
			endTime = System.currentTimeMillis();			
			System.out.println("Solver type: " + solverName + " took " + (endTime - startTime) + "ms");
	//				System.out.println("Condition number is: " + cuu.cond2norm());
			if (!(cuu instanceof SparseMatrix) && !(cuu instanceof SkylineMatrix)) {
	//					IConsole.println("\nCondition number is: " + cuu.normInf() * cuu.inverse().normInf());
			}
			if (cuu instanceof SparseMatrix) { 
				IConsole.println("Umfpack condition number estimate is: " + ((SparseMatrix) cuu).getConditionNumber());
			}
			assembler.setXu(sel.getXVector());
				
			sel.setAMatrix(assembler.getCpu());
			sel.setXVector(assembler.getXu());
			sel.solverB();
			sel.subFromBVector(assembler.getEu());
			sel.addToBVector(this.getCppXp());
			// Subtracting possibles dual variables previously set.
			sel.subFromBVector(assembler.getNu());
	
			assembler.setNu(sel.getBVector());
			assembler.setXp();
			assembler.update();
			
			IVector desl = assembler.getXu();
			IVector forc = assembler.getFp();
			double strainEnergy = (desl.dot(forc)) / 2;
			System.out.println("Strain Energy = " + strainEnergy);
			
			System.out.println("J is = " + J_integral.J_integralCalculator());
			System.out.println("Elements = " + femPars.getElementsAroundCrackTip1().get(0).getLabel());
			
		} else {			
				assembler.addLoading(loadCombination);
				sel.setBVector(new IVector(assembler.getSizeOfXp()));
				
//					sel.setAMatrix(assembler.getCpu());
//					sel.setXVector(assembler.getXu());
//					sel.solverB();
				sel.subFromBVector(assembler.getEu());
				sel.addToBVector(this.getCppXp());
				// Subtracting possibles dual variables previously set.
				sel.subFromBVector(assembler.getNu());
				
				assembler.setNu(sel.getBVector());
				assembler.setXp();
				assembler.update();
//				}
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
		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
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
		IMatrix cpp = assembler.getCpp();
		IVector fed = new IVector(cpp.getNumRow());
		fed.mul(cpp, assembler.getXp());
		return (fed);
	}

	/** {@inheritDoc} */
	@Override
	public void addObserver(Observer arg0) {
	}

	/** {@inheritDoc} */
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}

	/** {@inheritDoc} */
	public ValueCombination getRestraintCombination() {
		return restraintCombination;
	}

	/** {@inheritDoc} */
	public void setLoadCombination(LoadCombination lc) {
		this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
		this.loadCombination = lc;
	}

	/** {@inheritDoc} */
	public void setRestraintCombination(ValueCombination lc) {
		((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
		this.restraintCombination = lc;
	}

	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BFSKirchhoffPlate || am instanceof CKZKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis || am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D || am instanceof MZCKirchhoffPlate || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss
				|| am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
			return true;
		}
		return false;
	}

	/**
	 * @return the sel
	 */
	public LinearEquationSystems getSel() {
		return sel;
	}

	// b is global coordinate and e1 is the element that b lies on it.
	/**
	 * @param b global coordinate
	 * @param e1 is the element that b lies on it
	 * @return Ivector.
	 */
	public IVector giveMeDisplacement(double[] b, GFemElement e1) {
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
		return displacement;
	}

	/**
	 * @return solvertupe
	 */
	public int getSolverType() {
		return solverType;
	}

	/**
	 * @param solverType solverType
	 */
	public void setSolverType(int solverType) {
		this.solverType = solverType;
	}
	
	@Override
	public IVector getXP() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getX() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getCurrentIteration() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumMaxIterations() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setNumMaxIterations(int numMI) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public IVector getXQ() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void assignStepState(double lambda) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public boolean getConvergence() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void setConvergence() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public double getTolerance() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getCurrentError() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setTolerance(double tol) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setIterativeStrategy(IterativeStrategy itestr) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public IterativeStrategy getIterativeStrategy() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getProportionalLoad() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getConstantLoad() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getLabel() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getLoadFactorTotal() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setLoadFactorTotal(double totalLoadFactor) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public LinearEquationSystems getLES() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setLabel(int lb) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public byte getConvType() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public byte getEquilibriumType() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setConvType(byte convType) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setEquilibriumType(byte eqlType) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public double getInitialLoadFactor() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setInitialLoadFactor(double initialLoadFactor) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void update() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setProportionalLoad(IVector proportionalLoad) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setConstantLoad(IVector constantLoad) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public IVector getDxp() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getDxq() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getCuu() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getDx() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ToleranceControl getToleranceControl() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setToleranceControl(ToleranceControl tolCtrl) {
		// TODO Auto-generated method stub
	}

	@Override
	public SolverAdapter getSolverAdapter() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setSolverAdapter(SolverAdapter sA) {
		// TODO Auto-generated method stub	
	}

	@Override
	public double getLoadFactorMultiplier() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setLoadFactorMultiplier(double loadFactorMultiplier) {
		// TODO Auto-generated method stub	
	}

	public femParser getFemPars() {
		return femPars;
	}

	public void setFemPars(femParser femPars) {
		this.femPars = femPars;
	}

	public J_integral getJ_integral() {
		return J_integral;
	}

	public void setJ_integral(J_integral j_integral) {
		J_integral = j_integral;
	}
}