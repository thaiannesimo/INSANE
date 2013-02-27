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
import br.ufmg.dees.insane.solution.solverAdapter.BEMSolverAdapter;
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

	private IVector initialB;
	private IVector b;
	private IVector db;
	private IVector bp;
	private IVector dbq;

	private IVector initialU;
	private IVector u;
	private IVector du;
	private IVector up;
	private IVector duq;

	private IVector initialX;
	private IVector x;
	private IVector dx;
	private IVector xp;
	private IVector dxq;

	private IVector initialE;
	private IVector e;
	private IVector de;
	private IVector ep;
	private IVector deq;

	private IVector r;
	private IVector q;
	private IVector p;
	private IVector f;

	private IVector constantLoad;
	private IMatrix cuu;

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

	/** Temporary. For timing tests.*/
	private long startingTime;

	private int stepCount = 0;
	private boolean print = false;

	/**
	 * Constructor method.
	 */
	public BemStandardNewtonRaphson() {

		loadFactorTotal = 0.0;
		convResult = false;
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
		loadFactorTotal = 0.0;
		convResult = false;

	}

	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {

		b = ((BemImplicit) assembler).getBoundarySolutionVector();
		initialB = b;
		db = new IVector(b.getSize());
		bp = new IVector(b.getSize());
		dbq = new IVector(b.getSize());

		u = ((BemImplicit) assembler).getInternalDisplacementSolutionVector();
		initialU = x;
		du = new IVector(u.getSize());
		up = new IVector(u.getSize());
		duq = new IVector(u.getSize());

		x = ((BemImplicit) assembler).getBoundaryDisplacementSolutionVector();
		initialX = x;
		dx = new IVector(x.getSize());
		xp = new IVector(x.getSize());
		dxq = new IVector(x.getSize());

		e = ((BemImplicit) assembler).getStrainSolutionVector();
		initialE = e;
		de = new IVector(e.getSize());
		ep = new IVector(e.getSize());
		deq = new IVector(e.getSize());

		r = new IVector(e.getSize());
		f = new IVector(e.getSize());
		q = new IVector(e.getSize());



		// (* TEMPORARY! TESTS PURPOSES ONLY. *)
		((BEMSolverAdapter) solverAdapter).setInitialFactor(is, stepCount);
		// -------------------------------------



		r.scale(loadFactorTotal, getProportionalLoad());
		r.add(getConstantLoad());

		currentIteration = 1;
		double lf = 0.0;

		stepCount++;
		System.out.print("\n");
		print("\n\n\n-------------------- ");
		System.out.print("\n <<  STEP: " + stepCount);
		print("\n-------------------- \n");

		for (int j = 0; j < numMaxIterations; j++) {

			startTimer("\n <<  ITERATION: " + currentIteration + "  >>");

			// -------------------------------------------------

			print("\n  - Evaluating global tangent operator [incrementalCuu] matrix: \n");
			cuu = assembler.getIncrementalCuu();

			getXPXQ();

			//getXP();
			//getXQ();

			print("  - Defining new lambda(i): ");
			if (currentIteration == 1) {
				lf = is.getPredictor();
			} else {
				lf = is.getCorrector();
			}
			print(lf + " \n");

			assignStepState(lf);

			// -------------------------------------------------

			print("  - Evaluating unbalanced field {q} vector: \n");
			f = assembler.getFp();
			q.sub(r, f);

			// -------------------------------------------------

			print("  - Updating... \n");
			if (toleranceControl.isControled()) { tolerance = toleranceControl.getTolerance(tolerance, j); }
			setConvergence();
			hasChanged();
			setChanged();
			this.notifyObservers();

			print("  - Checking [T" + convType + "] convergence...");
			System.out.print(" E: " + currentError);
			if (!convResult) {
				print(" ...Yet to converge!\n");
				endTimer();
				currentIteration++;
			} else {
				print(" ...Converged!\n");
				endTimer();
				initialLoadFactor = loadFactorTotal;
				return;
			}

		}

	}

	/** Evaluates XP and XQ. */
	private void getXPXQ() {

		Thread[] threads = new Thread[2];

		threads[0] = new Thread() {

			@Override
			public void run() {
				getXP();
			}

		};

		threads[1] = new Thread() {

			@Override
			public void run() {
				getXQ();
			}

		};

		try {
			for (int i = 0; i < 2; i++) { threads[i].start(); }
			for (int i = 0; i < 2; i++) { threads[i].join(); }
		} catch (Exception e) { e.printStackTrace(); }

	}


	/** {@inheritDoc} */
	@Override
	public IVector getXP() {

		print("  - Due to P \n");

		//print("     - Evaluating strain {ep}. \n");
		ep = (new LinearEquationSystems()).croutSolver(cuu, p);

		//print("     - Evaluating boundary solution {bp}. \n");
		bp = ((BemImplicit) assembler).evaluateBoundarySolutionVectorDueToP(cuu, ep);

		//print("     - Evaluating internal displacements solution {up}. \n");
		up = ((BemImplicit) assembler).evaluateInternalDisplacementSolutionVectorDueToP(cuu, ep);

		//print("     - Collecting boundary displacement solution {xp}. \n");
		xp = ((BemImplicit) assembler).collectBoundaryDisplacementSolutionVector(bp);

		return null;

	}

	/** {@inheritDoc} */
	@Override
	public IVector getXQ() {

		print("  - Due to Q \n");

		//print("     - Evaluating strain increment {deq}. \n");
		deq = (new LinearEquationSystems()).croutSolver(cuu, q);

		//print("     - Evaluating boundary solution increment {dbq}. \n");
		dbq = ((BemImplicit) assembler).evaluateBoundarySolutionVectorDueToQ(deq);

		//print("     - Evaluating internal displacements solution increment {duq}. \n");
		duq = ((BemImplicit) assembler).evaluateInternalDisplacementSolutionVectorDueToQ(deq);

		//print("     - Collecting boundary displacement solution increment {dxq}. \n");
		dxq = ((BemImplicit) assembler).collectBoundaryDisplacementSolutionVector(dbq);

		return null;

	}

	/** {@inheritDoc} */
	@Override
	public void assignStepState(double lambda) {

		print("  - Evaluating lambda(i) * {p} + {dq} \n");

		print("     - for the boundary solution increment {db}. \n");
		db.add(bp.scale2(lambda), dbq);
		b.add(db);
		((BemImplicit) assembler).setBoundarySolutionOnNodes(b);

		print("     - for the internal displacements increment {du}. \n");
		du.add(up.scale2(lambda), duq);
		u.add(du);
		((BemImplicit) assembler).setInternalDisplacementSolutionOnNodes(u);

		print("     - for the displacement solution increment {dx}. \n");
		dx.add(xp.scale2(lambda), dxq);
		x.add(dx);

		print("     - for the strain increment {de}. \n");
		de.add(ep.scale2(lambda), deq);
		e.add(de);
		((BemImplicit) assembler).setStrainSolutionOnNodes(e);

		r.add(p.scale2(lambda));

		loadFactorTotal += lambda;

	}

	/** {@inheritDoc} */
	@Override
	public boolean getConvergence() {
		return convResult;
	}

	/** {@inheritDoc} */
	@Override
	public void setConvergence() {
		Convergence conv = new Convergence(tolerance);
		if (convType == FORCE) {
			convResult = conv.checkConvergence(q, r);
		} else if (convType == DISPLACEMENT) {
			convResult = conv.checkConvergence(dx, x);
		} else if (convType == BOTH) {
			convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
		}
		currentError = conv.getError();
	}

	/** {@inheritDoc} */
	@Override
	public int getCurrentIteration() {
		return currentIteration;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumMaxIterations() {
		return numMaxIterations;
	}

	/** {@inheritDoc} */
	@Override
	public void setNumMaxIterations(int numMI) {
		numMaxIterations = numMI;
	}



	/** @return the initialX. */
	public IVector getInitialX() { return initialX; }

	/** @return the initialB. */
	public IVector getInitialB() { return initialB; }

	/** @return the initialU. */
	public IVector getInitialU() { return initialU; }

	/** @return the initialE. */
	public IVector getInitialE() { return initialE; }

	/** @param initialX the initialX to set. */
	public void setInitialX(IVector initialX) { this.initialX = initialX; }

	/** @param initialB the initialB to set. */
	public void setInitialB(IVector initialB) { this.initialB = initialB; }

	/** @param initialU the initialU to set. */
	public void setInitialU(IVector initialU) { this.initialU = initialU; }

	/** @param initialE the initialE to set. */
	public void setInitialE(IVector initialE) { this.initialE = initialE; }



	/** @return the x. */
	@Override
	public IVector getX() { return x; }

	/** @return the dx. */
	@Override
	public IVector getDx() { return dx; }

	/** @return the xp. */
	@Override
	public IVector getDxp() { return xp; }

	/** @return the dxq. */
	@Override
	public IVector getDxq() { return dxq; }

	/** @return the p. */
	public IVector getP() { return p; }

	/** @return the r. */
	public IVector getR() { return r; }

	/** @return the f. */
	public IVector getF() { return f; }

	/** @return the q. */
	public IVector getQ() { return q; }

	/** @param x the x to set. */
	public void setX(IVector x) { this.x = x; }

	/** @param dx the dx to set. */
	public void setDx(IVector dx) { this.dx = dx; }

	/** @param xp the xp to set. */
	public void setDxp(IVector xp) { this.xp = xp; }

	/** @param dxq the dxq to set. */
	public void setDxq(IVector dxq) { this.dxq = dxq; }

	/** @param p the p to set. */
	public void setP(IVector p) { this.p = p; }

	/** @param r the r to set. */
	public void setR(IVector r) { this.r = r; }

	/** @param f the f to set. */
	public void setF(IVector f) { this.f = f; }

	/** @param q the q to set. */
	public void setQ(IVector q) { this.q = q; }


	/** @param s A string containing the header to be printed. */
	public void startTimer(String s) {
		startingTime = System.currentTimeMillis();
		System.out.print(s);
	}

	/** */
	public void endTimer() {
		long end = System.currentTimeMillis();
		float seconds = (end - startingTime) / 1000F;
		System.out.print(" [" + Float.toString(seconds) + " seconds]\n");
	}


	/** Just to organize printing while verifying code.
	 * @param s A string to be printed. */
	public void print(String s) {
		if (print) { System.out.print(s); }
	}

	/** @param a The boolean to be set as attribute. */
	public void setPrint(boolean a) { print = a; }

	/**
	 * @return the cuu
	 */
	@Override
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
	@Override
	public void setAssembler(Assembler assembler) {
		assembler.init();
		this.assembler = assembler;
	}

	/** {@inheritDoc} */
	@Override
	public Assembler getAssembler() {
		return assembler;
	}

	/** {@inheritDoc} */
	@Override
	public LinearEquationSystems getLES() {
		return solverAdapter.getLinearEquationSystems();
	}

	/** {@inheritDoc} */
	@Override
	public double getTolerance() {
		return tolerance;
	}

	/** {@inheritDoc} */
	@Override
	public void setTolerance(double tol) {
		tolerance = tol;
	}

	/** {@inheritDoc} */
	@Override
	public void setIterativeStrategy(IterativeStrategy itestr) {
		is = itestr;
	}

	/** {@inheritDoc} */
	@Override
	public IterativeStrategy getIterativeStrategy() {
		return is;
	}

	/** {@inheritDoc} */
	@Override
	public int getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(int lb) {
		label = lb;
	}

	/** {@inheritDoc} */
	@Override
	public double getLoadFactorTotal() {
		return loadFactorTotal;
	}

	/** {@inheritDoc} */
	@Override
	public byte getConvType() {
		return convType;
	}

	/** {@inheritDoc} */
	@Override
	public void setConvType(byte convType) {
		this.convType = convType;
	}

	/** {@inheritDoc} */
	@Override
	public double getCurrentError() {
		return currentError;
	}

	/** {@inheritDoc} */

	@Override
	public double getInitialLoadFactor() {
		return initialLoadFactor;
	}

	/** {@inheritDoc} */
	@Override
	public void setInitialLoadFactor(double initialLoadFactor) {
		this.initialLoadFactor = initialLoadFactor;
	}

	/** {@inheritDoc} */
	@Override
	public void setLoadFactorTotal(double loadFactorTotal) {
		this.loadFactorTotal = loadFactorTotal;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getProportionalLoad() {
		return p;
	}

	/** {@inheritDoc} */
	@Override
	public void setProportionalLoad(IVector proportionalLoad) {
		p = proportionalLoad;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getConstantLoad() {
		return constantLoad;
	}

	/** {@inheritDoc} */
	@Override
	public void setConstantLoad(IVector constantLoad) {
		this.constantLoad = constantLoad;
	}

	/** {@inheritDoc} */
	@Override
	public void update() {
		hasChanged();
		setChanged();
		this.notifyObservers();
	}

	/**The method return the getToleranceControl.
	 * @return the toleranceControl
	 */
	@Override
	public ToleranceControl getToleranceControl() {
		return toleranceControl;
	}

	/**The method sets the ToleranceControl.
	 * @param toleranceControl the toleranceControl to set
	 */
	@Override
	public void setToleranceControl(ToleranceControl toleranceControl) {
		this.toleranceControl = toleranceControl;
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @see br.ufmg.dees.insane.solution.step.Step#getEquilibriumType()
	 * @return byte
	 */
	@Override
	public byte getEquilibriumType() {
		return equilibriumType;
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @see br.ufmg.dees.insane.solution.step.Step#setEquilibriumType(byte)
	 * @param eqlType byte.
	 */
	@Override
	public void setEquilibriumType(byte eqlType) {
		equilibriumType = eqlType;
	}

	/** (non-Javadoc).
	 * @see br.ufmg.dees.insane.solution.step.Step#getSolverAdapter()
	 * @return solver adapter.
	 */
	@Override
	public SolverAdapter getSolverAdapter() {
		return solverAdapter;
	}

	/** (non-Javadoc).
	 * @see br.ufmg.dees.insane.solution.step.Step#setSolverAdapter(br.ufmg.dees.insane.solution.solverAdapter.SolverAdapter)
	 * @param solverAdapter solverAdapter.
	 */
	@Override
	public void setSolverAdapter(SolverAdapter solverAdapter) {
		this.solverAdapter = solverAdapter;
	}

}
