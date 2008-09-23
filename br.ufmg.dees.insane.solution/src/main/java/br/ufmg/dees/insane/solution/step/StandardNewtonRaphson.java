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
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;

/** 
 * A class defining a Standard Newton-Rapson.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified November 2007
 */
public class StandardNewtonRaphson extends Observable implements Step, Cloneable, Serializable {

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
	private int label;
	public static final byte FORCE = 1;
	public static final byte DISPLACEMENT = 2;
	public static final byte BOTH = 3;

	/**
	 * Constructor method.
	 */
	public StandardNewtonRaphson() {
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
	public StandardNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
		this.numMaxIterations = numMaxIterations;
		this.tolerance = tolerance;
		this.convType = convType;
		this.loadFactorTotal = 0.0;
		this.sel = new LinearEquationSystems();				
		this.convResult = false;
	}    

	/** {@inheritDoc} */
	@Override
	public IVector getXP() {
		dxp = sel.solverX(this.cuu, p);
		return dxp;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getXQ() throws Exception {
		dxq = sel.solverX(this.cuu, q);
		return dxq;
	}

	/** {@inheritDoc} */
	@Override
	public void assignStepState(double lambda) {
		loadFactorTotal += lambda;
		IVector aux1 = new IVector(this.numEq);
		aux1.scale(lambda, p);
		r.add(r, aux1);
		IVector aux2 = new IVector(numEq);
		aux2.scale(lambda, dxp);
		dx.add(aux2, dxq);
		x.add(x, dx);
		
		/*
		NumberFormat format;
		format = NumberFormat.getNumberInstance(Locale.UK);
		format.setMaximumFractionDigits(14);
		format.setMinimumFractionDigits(14);
		IVector temp = new IVector(x.getSize());
		for (int i = 0; i < x.getSize(); i++) {
			temp.setElement(i, Double.parseDouble(format.format(x.getElement(i))));
		}
		x = temp;
		*/
		assembler.setXu(x);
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

		this.currentError = conv.getError();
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
	@Override
	public void setAssembler(Assembler ass) {
		ass.init();
		this.assembler = ass;
	}

	/** {@inheritDoc} */
	@Override
	public Assembler getAssembler() {
		return this.assembler;
	}

	/** {@inheritDoc} */
	@Override
	public LinearEquationSystems getLES() {
		return this.sel;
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
		return this.is;
	}

//	/** {@inheritDoc} */
//	@Override
//	public void execute() throws Exception {
//		this.numEq = assembler.getSizeOfXu();
//		this.dxq = new IVector(numEq);
//		this.dxp = new IVector(numEq);
//		this.dx = new IVector(numEq);
//		this.r = new IVector(numEq);
//		this.p = new IVector(numEq);
//		this.f = new IVector(numEq);
//		this.unbalancedForce = new IVector(numEq);
//		this.x = this.assembler.getXu();
//		this.initialX = this.x;
//
//		this.p = this.getProportionalLoad();
//		this.r.scale(this.loadFactorTotal, p);
//		this.r.add(this.getConstantLoad());
//
//		dxq.zero();
//		currentIteration = 1;
//		for (int j = 0; j < numMaxIterations; j++) {
//
//			this.cuu = assembler.getIncrementalCuu();
//			this.getXP();
//			if (currentIteration == 1) {
//				this.assignStepState(is.getPredictor());
//				this.f = assembler.getFp(); 
//				this.cuu = assembler.getIncrementalCuu();
//				this.getUnbalancedX(); 
//			} else {
//				this.getUnbalancedX(); 
//			}
//			this.assignStepState(is.getCorrector());
//			this.f = assembler.getFp();
//			setConvergence();
//			this.hasChanged();
//			this.setChanged();
//			this.notifyObservers();
//			if (!convResult) {
//				currentIteration++;
//			} else {
//				this.initialLoadFactor = this.loadFactorTotal;
//				this.initialX = this.x;
//				return;
//			}
//		}
//		this.loadFactorTotal = this.initialLoadFactor;
//		this.assembler.setXu(this.initialX);
//		this.f = assembler.getFp();
//	}
	
	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		this.numEq = assembler.getSizeOfXu();
		this.dxq = new IVector(numEq);
		this.dxp = new IVector(numEq);
		this.dx = new IVector(numEq);
		this.r = new IVector(numEq);
		this.f = new IVector(numEq);
		this.q = new IVector(numEq);
		this.x = this.assembler.getXu();
		this.initialX = this.x;

		this.r.scale(this.loadFactorTotal, this.getProportionalLoad());
		this.r.add(this.getConstantLoad());

		dxq.zero();
		currentIteration = 1;
		for (int j = 0; j < numMaxIterations; j++) {
			this.cuu = assembler.getIncrementalCuu();
			this.getXP();
			this.getXQ();
			double lf;
			if (currentIteration == 1) {
				lf = is.getPredictor();
			} else {
				lf = is.getCorrector();
			}
			this.assignStepState(lf);
			this.f = assembler.getFp();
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
				return;
			}
		}
	}
	
	
//	/** {@inheritDoc} */
//	@Override
//	public void execute() throws Exception {
//		this.numEq = assembler.getSizeOfXu();
//		this.dxq = new IVector(numEq);
//		this.dxp = new IVector(numEq);
//		this.dx = new IVector(numEq);
//		this.r = new IVector(numEq);
//		this.p = new IVector(numEq);
//		this.f = new IVector(numEq);
//		this.unbalancedForce = new IVector(numEq);
//		this.x = this.assembler.getXu();
//		this.initialX = this.x;
//
//		this.p = this.getProportionalLoad();
//		this.r.scale(this.loadFactorTotal, p);
//		this.r.add(this.getConstantLoad());
//
//		dxq.zero();
//		currentIteration = 1;
//		for (int j = 0; j < numMaxIterations; j++) {
//			
//			if (currentIteration == 1) {
//				this.cuu = assembler.getIncrementalCuu();
//				this.getXP();
//				this.assignStepState(is.getPredictor());
//				this.f = assembler.getFp(); 
//				this.cuu = assembler.getIncrementalCuu();
//				this.getXQ(); 
//			} else {
//				this.getXP();
//				this.f = assembler.getFp(); 
//				this.getXQ(); 
//			}
//			this.assignStepState(is.getCorrector());
//			setConvergence();
//			this.hasChanged();
//			this.setChanged();
//			this.notifyObservers();
//			if (!convResult) {
//				currentIteration++;
//			} else {
//				this.initialLoadFactor = this.loadFactorTotal;
//				this.initialX = this.x;
//				return;
//			}
//		}
//		this.loadFactorTotal = this.initialLoadFactor;
//		this.assembler.setXu(this.initialX);
//		this.f = assembler.getFp();
//	}

	/** {@inheritDoc} */
	@Override
	public int getLabel() {
		return this.label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(int lb) {
		this.label = lb;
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
		this.p = proportionalLoad;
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
		this.hasChanged();
		this.setChanged();
		this.notifyObservers();
	}

}
