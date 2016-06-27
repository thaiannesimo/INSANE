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
import br.ufmg.dees.insane.model.gfemModel.crackGrowth.SIFcalculator.computeInteractionIntegral;
import br.ufmg.dees.insane.model.gfemModel.crackGrowth.SIFcalculator.stressMethod;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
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
	private stressMethod stressMethod;
	private computeInteractionIntegral interacIntegral;
	protected int stepCount = 0;
	
	public static final byte FORCE = 1;
	public static final byte DISPLACEMENT = 2;
	public static final byte BOTH = 3;
	
	protected int numMaxIterations;
	protected int currentIteration;
	protected double currentError;
	protected IVector dx;
	protected IVector x;
	protected IVector initialX;
	protected IVector dxp;
	protected IVector dxq;
	protected IVector p;
	protected IVector r;
	protected IVector constantLoad;
	protected IMatrix cuu;
	protected IVector f;
	protected IVector q;
	protected double loadFactorTotal;
	protected double initialLoadFactor;
	protected int numEq;
	protected double tolerance;
	protected IterativeStrategy is;
	protected boolean convResult;
	protected byte convType;
	protected byte equilibriumType = 1;
	protected int label;
	
	protected ToleranceControl toleranceControl = new ToleranceControl();
	protected SolverAdapter solverAdapter;
	protected double loadFactorMultiplier;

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
			stepCount++;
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
			System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(), (endTime - startTime));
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
//				if (this.getAssembler().getModel() instanceof GFemModel) {
//					// SuiteSparse
//					double[] w = new double[sel.getBVector().getSize()];
//					w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
//					sel.setXVector(new IVector(w));
//					solverName = "SuiteSparse/umfpack (Babuska)";
//				} else {
					sel.croutSolver(cuu, sel.getBVector());
					solverName = "Default (Crout)";
//				}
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
			
//			IVector desl = assembler.getXu();
//			IVector forc = assembler.getFp();
//			double strainEnergy = (desl.dot(forc)) / 2;
//			System.out.println("Strain Energy = " + strainEnergy);
			
//			System.out.println("J is = " + J_integral.J_integralCalculator());
			System.out.println("modeI SIF using stress method is = " + stressMethod.getKI());
			System.out.println("modeI SIF using interaction integral is = " + interacIntegral.getInteractionIntegral().get(0));
			System.out.println("modeII SIF using stress method is = " + stressMethod.getKII());
			System.out.println("modeII SIF using interaction integral is = " + interacIntegral.getInteractionIntegral().get(1));
//			System.out.println("modeII SIF is = " + stressMethod.getKII());
			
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
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BFSKirchhoffPlate || am instanceof CKZKirchhoffPlate || 
				am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis || 
				am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D || am instanceof MZCKirchhoffPlate || 
				am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || 
				am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate || am instanceof Solid || 
				am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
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
	 * @return solverType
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
	
	public stressMethod getStressMethod() {
		return stressMethod;
	}

	public void setStressMethod(stressMethod stressMethod) {
		this.stressMethod = stressMethod;
	}
	
	public computeInteractionIntegral getInteracIntegral() {
		return interacIntegral;
	}

	public void setInteracIntegral(computeInteractionIntegral interacIntegral) {
		this.interacIntegral = interacIntegral;
	}
	

	/** {@inheritDoc} */
	public boolean getConvergence() {
		return convResult;
	}

	/** {@inheritDoc} */
	public void setConvergence() {
		Convergence conv = new Convergence(tolerance);
		if (convType == FORCE) {
			convResult = conv.checkConvergence(q, r);
		} else if (convType == DISPLACEMENT) {
			convResult = conv.checkConvergence(dx, x);
		} else if (convType == BOTH) {
			convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
		}
		this.currentError = conv.getError();
	}
	
	/**
	 * @return the convResult
	 */
	public boolean isConvResult() {
		return convResult;
	}

	/**
	 * @param convResult the convResult to set
	 */
	public void setConvResult(boolean convResult) {
		this.convResult = convResult;
	}
	
	/**
	 * @param currentError the currentError to set
	 */
	public void setCurrentError(double currentError) {
		this.currentError = currentError;
	}

	/** {@inheritDoc} */
	public void setAssembler(Assembler assembler) {
		assembler.init();
		this.assembler = assembler;
	}

	/** {@inheritDoc} */
	public Assembler getAssembler() {
		return this.assembler;
	}

	/** {@inheritDoc} */
	public LinearEquationSystems getLES() {
		return new LinearEquationSystems();
	}

	/** {@inheritDoc} */
	public double getTolerance() {
		return tolerance;
	}

	/** {@inheritDoc} */
	public void setTolerance(double tol) {
		tolerance = tol;
	}
	

	/** {@inheritDoc} */
	public int getLabel() {
		return this.label;
	}

	/** {@inheritDoc} */
	public void setLabel(int lb) {
		this.label = lb;
	}

	/** {@inheritDoc} */
	public double getLoadFactorTotal() {
		return loadFactorTotal;
	}

	/** {@inheritDoc} */
	public byte getConvType() {
		return convType;
	}

	/** {@inheritDoc} */
	public void setConvType(byte convType) {
		this.convType = convType;
	}

	/** {@inheritDoc} */
	public double getCurrentError() {
		return currentError;
	}

	/** {@inheritDoc} */

	public double getInitialLoadFactor() {
		return initialLoadFactor;
	}

	/** {@inheritDoc} */
	public void setInitialLoadFactor(double initialLoadFactor) {
		this.initialLoadFactor = initialLoadFactor;
	}

	/** {@inheritDoc} */
	public void setLoadFactorTotal(double loadFactorTotal) {
		this.loadFactorTotal = loadFactorTotal;
	}
	
	/** {@inheritDoc} */
	public void update() {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers();
	}

	/**
	 * The method return the getToleranceControl.
	 * 
	 * @return the toleranceControl
	 */
	public ToleranceControl getToleranceControl() {
		return toleranceControl;
	}

	/**
	 * The method sets the ToleranceControl.
	 * 
	 * @param toleranceControl the toleranceControl to set
	 */
	public void setToleranceControl(ToleranceControl toleranceControl) {
		this.toleranceControl = toleranceControl;
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @see br.ufmg.dees.insane.solution.step.Step#getEquilibriumType()
	 * @return byte
	 */
	public byte getEquilibriumType() {
		return equilibriumType;
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @see br.ufmg.dees.insane.solution.step.Step#setEquilibriumType(byte)
	 * @param eqlType byte.
	 */
	public void setEquilibriumType(byte eqlType) {
		this.equilibriumType = eqlType;
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @see br.ufmg.dees.insane.solution.step.Step#getSolverAdapter()
	 * @return solver adapter.
	 */
	public SolverAdapter getSolverAdapter() {
		return solverAdapter;
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @see br.ufmg.dees.insane.solution.step.Step#setSolverAdapter(br.ufmg.dees.insane.solution.solverAdapter.SolverAdapter)
	 * @param solverAdapter solverAdapter.
	 */
	public void setSolverAdapter(SolverAdapter solverAdapter) {
		this.solverAdapter = solverAdapter;
	}
	
	/** {@inheritDoc} */
	public double getLoadFactorMultiplier() {
		return loadFactorMultiplier;
	}

	/** {@inheritDoc} */
	public void setLoadFactorMultiplier(double loadFactorMultiplier) {
		this.loadFactorMultiplier = loadFactorMultiplier;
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
	

}