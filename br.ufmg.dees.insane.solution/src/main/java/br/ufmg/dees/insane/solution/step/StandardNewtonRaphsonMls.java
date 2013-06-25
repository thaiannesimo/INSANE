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
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solverAdapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;

/** 
 * A class defining a Standard Newton-Rapson.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified November 2007
 */
public class StandardNewtonRaphsonMls extends Observable implements Step, Cloneable, Serializable {

	private static final long serialVersionUID = 1L;

	private Assembler assembler; 
	private final LinearEquationSystems sel;
	private int numMaxIterations;
	private int currentIteration;
	private double currentError;
	private IVector dx;
	private IVector x;
	private IVector initialX;
	private IVector dxp;
	private IVector dxq;
//	private IVector dxMfree;
//	private IVector xMfree;
//	private IVector initialXMfree;
//	private IVector dxpMfree;
//	private IVector dxqMfree;
	private IVector p;
	private IVector r;
	private IVector rPhysical;
	private IVector constantLoad;
	private IMatrix cuu;
	private IVector f;
	private IVector fPhysical;
	private IVector q;
	private IVector qPhysical;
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
	
	/**
	 * Constructor method.
	 */
	public StandardNewtonRaphsonMls() {
		this.loadFactorTotal = 0.0;
		this.sel = new LinearEquationSystems();             
		this.convResult = false;
	}    

	/**
	 * Constructor method.
	 * @param numMaxIterations numMaxIterations
	 * @param tolerance tolerance
	 * @param convType convType
	 */
	public StandardNewtonRaphsonMls(int numMaxIterations, double tolerance, byte convType) {
		this.numMaxIterations = numMaxIterations;
		this.tolerance = tolerance;
		this.convType = convType;
		this.loadFactorTotal = 0.0;
		this.sel = new LinearEquationSystems();				
		this.convResult = false;
	}    

	/** {@inheritDoc} */
	
	public IVector getXP() {
		dxp = sel.croutSolver(this.cuu, p);
		return dxp;
	}
	
	/** {@inheritDoc} */
	public IVector getXQ() throws Exception {
		dxq = sel.croutSolver(this.cuu, q);
		return dxq;
	}

	/**
	 * Evaluates vectors dxp and dxq using Crout. 
	 * @throws Exception e
	 */
	private void setXPXQ() throws Exception {
		IMatrix lu = new IMatrix(this.cuu.getNumRow(), this.cuu.getNumCol());
		IVector permutation = new IVector(this.cuu.getNumRow());
		this.cuu.lud(lu, permutation);
		
//		if (assembler instanceof MfreeAssembler) {
//			dxpMfree = sel.croutSolver(this.cuu, p, lu, permutation);
//			dxp = ((MfreeAssembler) assembler).getXuFromMLS(dxpMfree);
//			dxqMfree = sel.croutSolver(this.cuu, q, lu, permutation);
//			dxq = ((MfreeAssembler) assembler).getXuFromMLS(dxqMfree);
//		} else {
			dxp = sel.croutSolver(this.cuu, p, lu, permutation);
			dxq = sel.croutSolver(this.cuu, q, lu, permutation);
//		}
	}
	
	/** {@inheritDoc} */
	public void assignStepState(double lambda) {
		loadFactorTotal += lambda;
		IVector aux1 = new IVector(this.numEq);
		aux1.scale(lambda, p);
		r.add(r, aux1);
		rPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(r);
		IVector aux2 = new IVector(numEq);
		aux2.scale(lambda, dxp);
		dx.add(aux2, dxq);
		x.add(x, dx);
//		if (assembler instanceof MfreeAssembler) {
//			IVector aux3 = new IVector(numEq);
//			aux3.scale(lambda, dxpMfree);
//			dxMfree.add(aux3, dxqMfree);
//			xMfree.add(xMfree, dxMfree);
//			assembler.setXu(xMfree);
//		} else {
			assembler.setXu(x);
			((MfreeAssembler) assembler).setXu1(x);
			((MfreeAssembler) assembler).setXu2(x);
//		}
	}

	/** {@inheritDoc} */
	public boolean getConvergence() {
		return convResult;
	}

//	/** {@inheritDoc} */
//	public void setConvergence() {
//		Convergence conv = new Convergence(tolerance);
//
//		if (convType == FORCE) {
//			if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
//				convResult = conv.checkConvergence(qPhysical, rPhysical);
//			} else {
//				convResult = conv.checkConvergence(q, r);
//			}
//		} else if (convType == DISPLACEMENT) {
//			convResult = conv.checkConvergence(dx, x);
//		} else if (convType == BOTH) {
//			convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
//		}
//
//		this.currentError = conv.getError();
//	}

	/** {@inheritDoc} */
	public void setConvergence() {
		Convergence conv = new Convergence(tolerance);

		if (convType == FORCE) {
			if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
//				convResult = conv.checkConvergence(qPhysical, rPhysical);
				convResult = conv.checkConvergence(q, r);
			} else {
				convResult = conv.checkConvergence(q, r);
			}
		} else if (convType == DISPLACEMENT) {

			IVector dx2 = this.dx;
			IVector xu2 = assembler.getXu();
			((MfreeAssembler) this.assembler).clearNonPhysicalFromPhysicalVector(dx2);
			((MfreeAssembler) this.assembler).clearNonPhysicalFromPhysicalVector(xu2);
			convResult = conv.checkConvergence(dx2, xu2);

			//convResult = conv.checkConvergence(dx, assembler.getXu());
		} else if (convType == BOTH) {
			convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, assembler.getXu());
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
		if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			return ((MfreeAssembler) this.assembler).getPhysicalVector(dxp);
		} else {
			return dxp;
		}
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
		if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			return ((MfreeAssembler) this.assembler).getPhysicalVector(dxq);
		} else {
			return dxq;
		}
	}

	/**
	 * @param dxq the dxq to set
	 */
	public void setDxq(IVector dxq) {
		this.dxq = dxq;
	}

//	/**
//	 * @return the initialXMfree
//	 */
//	public IVector getInitialXMfree() {
//		return initialXMfree;
//	}
//
//	/**
//	 * @param initialXMfree the initialXMfree to set
//	 */
//	public void setInitialXMfree(IVector initialXMfree) {
//		this.initialXMfree = initialXMfree;
//	}
//	
//	/**
//	 * @return the xMfree
//	 */
//	public IVector getXMfree() {
//		return xMfree;
//	}
//
//	/**
//	 * @param xMfree the xMfree to set
//	 */
//	public void setXMfree(IVector xMfree) {
//		this.xMfree = xMfree;
//	}
//
//	/**
//	 * @return the dxpMfree
//	 */
//	public IVector getDxpMfree() {
//		return dxpMfree;
//	}
//
//	/**
//	 * @param dxp the dxpMfree to set
//	 */
//	public void setDxpMfree(IVector dxp) {
//		this.dxpMfree = dxp;
//	}
//	
//	/**
//	 * @return the dxqMfree
//	 */
//	public IVector getDxqMfree() {
//		return dxqMfree;
//	}
//
//	/**
//	 * @param dxq the dxqMfree to set
//	 */
//	public void setDxqMfree(IVector dxq) {
//		this.dxqMfree = dxq;
//	}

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
	 * @return the sel
	 */
	public LinearEquationSystems getSel() {
		return sel;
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
		return this.sel;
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
	public void execute() throws Exception {
		this.numEq = assembler.getSizeOfXu();
		this.dxq = new IVector(numEq);
		this.dxp = new IVector(numEq);
		this.dx = new IVector(numEq);
		this.r = new IVector(numEq);
		this.f = new IVector(numEq);
		this.q = new IVector(numEq);
		this.qPhysical = new IVector(numEq);
		this.qPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(qPhysical);
		if (assembler instanceof MfreeAssembler) {
//			this.dxqMfree = new IVector(numEq);
//			this.dxpMfree = new IVector(numEq);
//			this.dxMfree = new IVector(numEq);
//			this.xMfree = ((MfreeAssembler) this.assembler).getMfreeXu();
//			this.initialXMfree = this.xMfree;
			this.x = ((MfreeAssembler) this.assembler).getMfreeXu();
		} else {
			this.x = this.assembler.getXu();
		}
		this.initialX = this.x;

		this.r.scale(this.loadFactorTotal, this.getProportionalLoad());
		this.r.add(this.getConstantLoad());
		
		if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
			IVector v = null;
			if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
				v = ((MfreeAssembler) this.assembler).getQlm();
			} else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
				v = ((MfreeAssembler) this.assembler).getRpm();
			}

			this.r.add(v);
		}
		
		this.rPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(r);

		dxq.zero();
//		dxqMfree.zero();
		currentIteration = 1;
//		double start = 0;
//		double end = 0;
//		double t1 = 0;
		for (int j = 0; j < numMaxIterations; j++) {
			if (toleranceControl.isControled()) {
				tolerance = toleranceControl.getTolerance(tolerance, j);
			}
//			start = System.currentTimeMillis();
			if (equilibriumType == (byte) 1) {
				this.cuu = assembler.getIncrementalCuu();
			} else if (equilibriumType == (byte) 2) {
				this.cuu = assembler.getCuu();
			} else {
				this.cuu = assembler.getIncrementalCuu();
			}
//			end = System.currentTimeMillis();
//			t1 = end - start;
//			System.out.println("    Tempo cuu::assembler = " + (t1) + " ms.");
			
//			start = System.currentTimeMillis();
//			this.getXP();
//			this.getXQ();
			this.setXPXQ();
//			end = System.currentTimeMillis();
//			t1 = end - start;
//			System.out.println("    Tempo getXP e getXQ = " + (t1) + " ms.");
			double lf;
			
//			start = System.currentTimeMillis();
			if (currentIteration == 1) {
				lf = is.getPredictor();
			} else {
				lf = is.getCorrector();
			}
//			end = System.currentTimeMillis();
//			t1 = end - start;
//			System.out.println("    Tempo getPredictor/Corrector = " + (t1) + " ms.");
			
			this.assignStepState(lf);
			
//			start = System.currentTimeMillis();
			this.f = assembler.getFp();
			this.fPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(f);
			
			if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
				qPhysical.sub(rPhysical, this.fPhysical);
			}
			
//			end = System.currentTimeMillis();
//			t1 = end - start;
//			System.out.println("    Tempo getFp() = " + (t1) + " ms.");
			
			q.sub(r, this.f);
			
			setConvergence();
			this.hasChanged();
			this.setChanged();
			this.notifyObservers();
			if (!convResult) {
				currentIteration++;
			} else {
				this.initialLoadFactor = this.loadFactorTotal;
				this.initialX = this.x;
				if (assembler instanceof MfreeAssembler) {
//					this.initialXMfree = this.xMfree;
				}
				return;
			}
		}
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

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.solution.step.Step#getEquilibriumType()
	 * @return eq type.
	 */
	public byte getEquilibriumType() {
		return equilibriumType;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.solution.step.Step#setEquilibriumType(byte)
	 * @param eqlType eq type.
	 */
	public void setEquilibriumType(byte eqlType) {
		this.equilibriumType = eqlType;
	}

	/** {@inheritDoc} */
	public SolverAdapter getSolverAdapter() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setSolverAdapter(SolverAdapter sA) {
		// TODO Auto-generated method stub
	}

}
