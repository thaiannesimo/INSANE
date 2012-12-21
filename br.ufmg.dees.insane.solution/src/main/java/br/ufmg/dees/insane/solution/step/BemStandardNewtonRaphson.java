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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solverAdapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;

/** 
 * A class defining a Standard Newton-Rapson.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified August 2012
 */
public class BemStandardNewtonRaphson extends Observable implements Step, Cloneable, Serializable {

	private static final long serialVersionUID = 1L;

	private Assembler assembler; 
	private int numMaxIterations;
	private int currentIteration;
	private double currentError;
	private IVector dx;
	private IVector x;
	private IVector initialX;
	private IVector dxp;
	private IVector dxq;
	private IVector p;
	private IVector r;
	private IVector constantLoad;
	private IMatrix cuu;
	private IVector f;
	private IVector q;
	private double loadFactorTotal;
	private double initialLoadFactor;
	private int numEq;
	private double tolerance;
	private IterativeStrategy is;
	private boolean convResult;
	private byte convType;
	private byte equilibriumType = 1;
	private int label;
	public static final byte FORCE = 1;
	public static final byte DISPLACEMENT = 2;
	public static final byte BOTH = 3;
	private ToleranceControl toleranceControl = new ToleranceControl();
	private SolverAdapter solverAdapter;

	private int stepCount = 0;

	/**
	 * Constructor method.
	 */
	public BemStandardNewtonRaphson() {
		this.loadFactorTotal = 0.0;
		this.convResult = false;
	}    

	/**
	 * Constructor method.
	 * @param numMaxIterations numMaxIterations
	 * @param tolerance tolerance
	 * @param convType convType
	 */
	public BemStandardNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
		this.numMaxIterations = numMaxIterations;
		this.tolerance = tolerance;
		this.convType = convType;
		this.loadFactorTotal = 0.0;
		this.convResult = false;
	}

	/** {@inheritDoc} */
	public void execute() throws Exception {

		this.numEq = assembler.getSizeOfXu();

		this.dxq = new IVector(numEq);
		// this.dxp = new IVector(numEq);
		// this.dx = new IVector(numEq);
		this.r = new IVector(numEq);
		this.f = new IVector(numEq);
		this.q = new IVector(numEq);

		this.x = this.assembler.getXu();
		this.initialX = this.x;		

		double ifactor = this.is.getPredictor();
		
		if (stepCount == 0) {
			
			
			
		}




		// --------------------------------------------------------------------------
		// (* TEMPORARY! TESTS PURPOSES ONLY. *)
		// --------------------------------------------------------------------------

		if (stepCount == 0) {
			ifactor = 0.5;
			this.r.scale(ifactor, this.getProportionalLoad());	
			this.is.setLoadFactor((1.0 - ifactor) / ((1.0 / this.is.getPredictor()) - 1.0));
		}

		// --------------------------------------------------------------------------
		



		this.r.scale(ifactor, this.getProportionalLoad());

		dxq.zero();
		currentIteration = 1;

		stepCount++;
		System.out.print("\n\n\n -------------------- \n");
		System.out.print(" <<  STEP: " + stepCount + "  >>\n");
		System.out.print(" -------------------- \n");	

		for (int j = 0; j < numMaxIterations; j++) {

			System.out.print("\n <<  ITERATION: " + currentIteration + "  >> \n");


			// (* B *)
			System.out.print("  - Evaluating unbalanced field {q} vector: \n");
			this.f = assembler.getFp();
			q.sub(r, this.f);
			
			
			// (* Displacements evaluation. *)
			System.out.print("  - Evaluating displacement and boulndary solution increments. \n");
			if (currentIteration == 1) {
				((BemImplicit) assembler).evaluateVariables(ifactor, 0.0);
			} else {
				((BemImplicit) assembler).evaluateVariables(0.0, -1.0);
			}		
			
			
			// (* C e D*)
			System.out.print("  - Checking convergence... ");
			setConvergence();
			if (!convResult) {
				System.out.print(" ...Yet to converge!\n");
				currentIteration++;				
			} else {
				System.out.print(" ...Converged!\n");				
				this.loadFactorTotal += ifactor;
				return;
			}


			// (* E e F *)
			System.out.print("  - Evaluating global tangent operator [incrementalCuu] matrix: \n");
			this.cuu = assembler.getIncrementalCuu();


			// (* G *)
			System.out.print("  - Evaluating and strain increment solution {dE} vector. \n");
			dxq = this.solverAdapter.getXQ(this.cuu, this.q);
			
			// (* H *)
			System.out.print("  - Adding strain increment {dE} vector solution. \n");
			assembler.setXu(dxq);
			
	

			//this.getXQ();
			//this.getXP();

			System.out.print("  - Updating... \n");
			this.hasChanged();
			this.setChanged();
			this.notifyObservers();


		}

	}

	/** {@inheritDoc} */
	public IVector getXP() {
		dxp = this.solverAdapter.getXP(this.cuu, this.p);
		return dxp;
	}

	/** {@inheritDoc} */
	public IVector getXQ() throws Exception {
		dxq = this.solverAdapter.getXP(this.cuu, this.q);
		return dxq;		
	}

	/** {@inheritDoc} */
	public void assignStepState(double lambda) {
		//loadFactorTotal += lambda;
		//IVector aux1 = new IVector(this.numEq);
		//aux1.scale(lambda, p);
		//r.add(r, aux1);
		//IVector aux2 = new IVector(numEq);
		//aux2.scale(lambda, dxp);
		//dx.add(aux2, dxq);
		//x.add(x, dx);
		//assembler.setXu(x);
		assembler.setXu(dxq);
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

	/** {@inheritDoc} */
	public int getCurrentIteration() {
		return currentIteration;	
	}

	/** {@inheritDoc} */
	public int getNumMaxIterations() {
		return numMaxIterations;
	}

	/** {@inheritDoc} */
	public void setNumMaxIterations(int numMI) {
		numMaxIterations = numMI;
	}

	/**
	 * @return the initialX
	 */
	public IVector getInitialX() {
		return initialX;
	}

	/**
	 * @param initialX the initialX to set
	 */
	public void setInitialX(IVector initialX) {
		this.initialX = initialX;
	}

	/**
	 * @return the x
	 */
	public IVector getX() {
		return x;
	}

	/**
	 * @param x the x to set
	 */
	public void setX(IVector x) {
		this.x = x;
	}

	/**
	 * @return the dx
	 */
	public IVector getDx() {
		return dx;
	}

	/**
	 * @param dx the dx to set
	 */
	public void setDx(IVector dx) {
		this.dx = dx;
	}

	/**
	 * @return the dxp
	 */
	public IVector getDxp() {
		return dxp;
	}

	/**
	 * @param dxp the dxp to set
	 */
	public void setDxp(IVector dxp) {
		this.dxp = dxp;
	}

	/**
	 * @return the dxq
	 */
	public IVector getDxq() {
		return dxq;
	}

	/**
	 * @param dxq the dxq to set
	 */
	public void setDxq(IVector dxq) {
		this.dxq = dxq;
	}

	/**
	 * @return the p
	 */
	public IVector getP() {
		return p;
	}

	/**
	 * @param p the p to set
	 */
	public void setP(IVector p) {
		this.p = p;
	}

	/**
	 * @return the r
	 */
	public IVector getR() {
		return r;
	}

	/**
	 * @param r the r to set
	 */
	public void setR(IVector r) {
		this.r = r;
	}

	/**
	 * @return the cuu
	 */
	public IMatrix getCuu() {
		return cuu;
	}

	/**
	 * @param cuu the cuu to set
	 */
	public void setCuu(IMatrix cuu) {
		this.cuu = cuu;
	}

	/**
	 * @return the f
	 */
	public IVector getF() {
		return f;
	}

	/**
	 * @param f the f to set
	 */
	public void setF(IVector f) {
		this.f = f;
	}

	/**
	 * @return the unbalancedForce
	 */
	public IVector getQ() {
		return q;
	}

	/**
	 * @param unbalancedForce the unbalancedForce to set
	 */
	public void setQ(IVector unbalancedForce) {
		this.q = unbalancedForce;
	}

	/**
	 * @return the numEq
	 */
	public int getNumEq() {
		return numEq;
	}

	/**
	 * @param numEq the numEq to set
	 */
	public void setNumEq(int numEq) {
		this.numEq = numEq;
	}

	/**
	 * @return the is
	 */
	public IterativeStrategy getIs() {
		return is;
	}

	/**
	 * @param is the is to set
	 */
	public void setIs(IterativeStrategy is) {
		this.is = is;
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
	 * @param currentIteration the currentIteration to set
	 */
	public void setCurrentIteration(int currentIteration) {
		this.currentIteration = currentIteration;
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
		return this.solverAdapter.getLinearEquationSystems();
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
	public void setIterativeStrategy(IterativeStrategy itestr) {
		is = itestr;
	}

	/** {@inheritDoc} */
	public IterativeStrategy getIterativeStrategy() {
		return this.is;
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
	public IVector getProportionalLoad() {
		return p;
	}

	/** {@inheritDoc} */
	public void setProportionalLoad(IVector proportionalLoad) {
		this.p = proportionalLoad;
	}

	/** {@inheritDoc} */
	public IVector getConstantLoad() {
		return constantLoad;
	}

	/** {@inheritDoc} */
	public void setConstantLoad(IVector constantLoad) {
		this.constantLoad = constantLoad;
	}

	/** {@inheritDoc} */
	public void update() {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers();
	}

	/**The method return the getToleranceControl.
	 * @return the toleranceControl
	 */
	public ToleranceControl getToleranceControl() {
		return toleranceControl;
	}

	/**The method sets the ToleranceControl.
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

	/** (non-Javadoc).
	 * @see br.ufmg.dees.insane.solution.step.Step#getSolverAdapter()
	 * @return solver adapter. 
	 */
	public SolverAdapter getSolverAdapter() {
		return solverAdapter;
	}

	/** (non-Javadoc).
	 * @see br.ufmg.dees.insane.solution.step.Step#setSolverAdapter(br.ufmg.dees.insane.solution.solverAdapter.SolverAdapter)
	 * @param solverAdapter solverAdapter.
	 */
	public void setSolverAdapter(SolverAdapter solverAdapter) {
		this.solverAdapter = solverAdapter;
	}

}
