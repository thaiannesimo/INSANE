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
 * @author Flavio Fonseca, Jamile Fuina, Roque Pitangueira
 * @since November 2007
 */
public class ModifiedNewtonRaphson extends Observable implements Step, Cloneable, Serializable {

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
	private IVector proportionalLoad;
	private IVector constantLoad;
	private IMatrix cuu;
	private IVector f;
	private IVector unbalancedForce;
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
	 * Constructor.
	 */
	public ModifiedNewtonRaphson() {
		this.loadFactorTotal = 0.0;
		this.sel = new LinearEquationSystems();             
		this.convResult = false;
	}    

	/**
	 * Constructor.
	 * @param numMaxIterations numMaxIterations
	 * @param tolerance tolerance
	 * @param convType convType
	 */
	public ModifiedNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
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

	/** {@inheritDoc} */
	@Override
	public IVector getUnbalancedX() throws Exception {
		unbalancedForce.sub(r, this.f);	
		dxq = sel.solverX(this.cuu, unbalancedForce);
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
			convResult = conv.checkConvergence(unbalancedForce, r);
		} else if (convType == DISPLACEMENT) {
			convResult = conv.checkConvergence(dx, x);
		} else if (convType == BOTH) {
			convResult = conv.checkConvergence(unbalancedForce, r) && conv.checkConvergence(dx, x);
		}
		
		this.currentError = conv.getError();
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

	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		this.numEq = assembler.getSizeOfXu();
		this.dxq = new IVector(numEq);
		this.dxp = new IVector(numEq);
		this.dx = new IVector(numEq);
		this.r = new IVector(numEq);
		this.p = new IVector(numEq);
		this.f = new IVector(numEq);
		this.unbalancedForce = new IVector(numEq);
		this.x = this.assembler.getXu();
		this.initialX = this.x;

		this.p = this.getProportionalLoad();
		this.r.scale(this.loadFactorTotal, p);
		this.r.add(this.getConstantLoad());

		dxq.zero();
		currentIteration = 1;
		for (int j = 0; j < numMaxIterations; j++) {
			
			if (currentIteration == 1) {
				this.cuu = assembler.getIncrementalCuu();
				this.getXP();
				this.assignStepState(is.getPredictor());
				this.f = assembler.getFp(); 
				this.cuu = assembler.getIncrementalCuu();
				this.getUnbalancedX(); 
			} else {
				this.getXP();
				this.f = assembler.getFp(); 
				this.getUnbalancedX(); 
			}
			this.assignStepState(is.getCorrector());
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
		this.loadFactorTotal = this.initialLoadFactor;
		this.assembler.setXu(this.initialX);
		this.f = assembler.getFp();
	}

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
		return proportionalLoad;
	}

	/** {@inheritDoc} */
	@Override
	public void setProportionalLoad(IVector proportionalLoad) {
		this.proportionalLoad = proportionalLoad;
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

	/**The method return the getX.
	 * @return the x
	 */
	public IVector getX() {
		return x;
	}

	/**The method sets the IVector.
	 * @param x the x to set
	 */
	public void setX(IVector x) {
		this.x = x;
	}
	
}
