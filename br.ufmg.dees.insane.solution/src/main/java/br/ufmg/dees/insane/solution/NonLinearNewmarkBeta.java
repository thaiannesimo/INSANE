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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class defining a Newmark-Beta Dynamic Solution.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since January 2005, last modified February 2008
 */
public class NonLinearNewmarkBeta extends NewmarkBeta implements DynamicNonLinearSolution {

	private static final long serialVersionUID = 1L;
	
	private String iterationMethod;
	private double tolerance;
	private int currentIteration = 0;
	private int numMaxIterations = 0;
	private boolean convergence = false;
	private double error = 0.0;
	
	/** {@inheritDoc} */
	@Override
	protected void setCuu() throws Exception {
		this.setCuu(this.getAssembler().getIncrementalCuu());
	}
	
	/** {@inheritDoc} */
	@Override
	protected void kinematicSolver() throws Exception {
		double deltaT = this.getTimeVector()[1] - this.getTimeVector()[0];
		this.qVector(deltaT);		//initializes the Q vector
		this.rVector(deltaT);		//initializes the R vector

		if (iterationMethod.equals(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON)) {
			this.standardNewtonRaphsonSolver(deltaT);
		} else if (iterationMethod.equals(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON)) {
			this.modifiedNewtonRaphsonSolver(deltaT);
		}
		
		IVector deltaVelocities = new IVector(this.getDeltaX());
		deltaVelocities.scale(this.getNumericalDampingFactor() / this.getNewmarkFactor() / deltaT);
		deltaVelocities.sub(this.getRVector());

		IVector deltaAccelerations = new IVector(this.getDeltaX());
		deltaAccelerations.scale(1 / this.getNewmarkFactor() / deltaT / deltaT);
		deltaAccelerations.sub(this.getQVector());

		this.getX().add(this.getDeltaX());
		this.getDerivedX().add(deltaVelocities);
		this.getSecondDerivedX().add(deltaAccelerations);
	}

	/**
	 * Solves the problem for displacements, using the modified Newton-Raphson scheme.
	 * @param deltaT the time interval of each time step
	 * @throws Exception An Exception can be thrown
	 */
	private void modifiedNewtonRaphsonSolver(double deltaT) throws Exception {
		
		this.setCuu();
		IMatrix kTilde = new IMatrix(this.kTilde(deltaT));
		IVector deltaF = new IVector(getForces().getColumn(1));
		deltaF.sub(getForces().getColumn(0));
		IVector dR0 = this.deltaFTilde(deltaF, deltaT);
		IVector dx = new IVector(dR0.getSize());
		
		IVector dF = new IVector(dR0.getSize());
		IVector fs0 = new IVector(dR0.getSize());
		IVector fs1 = new IVector(dR0.getSize());
		
		IVector dR1 = new IVector(dR0.getSize());
		
		IVector x = this.getAssembler().getXu();
		IMatrix k = this.getAssembler().getCuu();
		this.setCurrentIteration(1);
		
		//perfoming iterations
		while (this.getCurrentIteration() <= this.getNumMaxIterations()) {
			
			//calculating dx
			IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
			IVector p = new IVector(kTilde.getNumRow());
			kTilde.lud(lu, p);
			dx.ludBackSolve(lu, dR0, p);
			this.getDeltaX().add(dx);
			
			//testing convergence
			fs1 = this.getAssembler().getFp();
			dF.add(fs0);
			dF.sub(fs1);
			IMatrix kaux = new IMatrix(kTilde);
			kaux.sub(k);
			dF.add(kaux.mul(dx));
			dR1.sub(dR0, dF);
			convergence = this.checkConvergence(dR1, dR0);
			
			System.out.println("Iteracao " + this.getCurrentIteration() + "\t ERRO: " + this.getError());
			
			dR0 = new IVector(dR1);
			fs0 = new IVector(fs1);
			
			if (!convergence) {
				this.setCurrentIteration(this.getCurrentIteration() + 1);
			} else {
				x.add(x, this.getDeltaX());
				this.getAssembler().setXu(x);
				this.setCurrentIteration(0);
				break;
			}
		}
	}
	
	/**
	 * Solves the problem for displacements, using the standard Newton-Raphson scheme.
	 * @param deltaT the time interval of each time step
	 * @throws Exception An Exception can be thrown
	 */
	private void standardNewtonRaphsonSolver(double deltaT) throws Exception {
		
		this.setCuu();
		IMatrix kTilde = new IMatrix(this.kTilde(deltaT));
		IVector deltaF = new IVector(getForces().getColumn(1));
		deltaF.sub(getForces().getColumn(0));
		IVector dR1 = this.deltaFTilde(deltaF, deltaT);
		IVector dx = new IVector(dR1.getSize());
		
		IVector dF = new IVector(dR1.getSize());
		IVector fs0 = this.getAssembler().getFp();
		IVector fs1 = new IVector(dR1.getSize());
		
		IVector dR2 = new IVector(dR1.getSize());
		
		IVector x = this.getAssembler().getXu();
		IMatrix k = this.getAssembler().getCuu();
		this.setCurrentIteration(1);
		
		//perfoming iterations
		while (this.getCurrentIteration() <= this.getNumMaxIterations()) {
			
			this.setCuu();
			kTilde = new IMatrix(this.kTilde(deltaT));
			
			//calculating dx
			IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
			IVector p = new IVector(kTilde.getNumRow());
			kTilde.lud(lu, p);
			dx.ludBackSolve(lu, dR1, p);
			this.getDeltaX().add(dx);
			
			//testing convergence
			fs1 = this.getAssembler().getFp();
			dF.set(fs1);
			dF.sub(fs0);
			IMatrix kaux = new IMatrix(kTilde);
			kaux.sub(k);
			dF.add(kaux.mul(dx));
			dR2.sub(dR1, dF);
			convergence = this.checkConvergence(dR2, dR1);
			
			System.out.println("Iteracao " + this.getCurrentIteration() + "\t ERRO: " + this.getError());
			
			//this.hasChanged();
			//this.setChanged();
			//this.notifyObservers(this);
			
			dR1 = new IVector(dR2);
			fs0 = new IVector(fs1);
			
			if (convergence) {
				x.add(x, this.getDeltaX());
				this.getAssembler().setXu(x);
				this.setCurrentIteration(0);
				return;
			} else {
				//x.add(x, this.getDeltaX());
				//dR0 = new IVector(dR1);
				//fs0 = new IVector(fs1);
				//this.getAssembler().setXu(x);
				this.setCurrentIteration(this.getCurrentIteration() + 1);
			}
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public String getIterationMethod() {
		return iterationMethod;
	}

	/** {@inheritDoc} */
	@Override
	public void setIterationMethod(String iterationMethod) {
		this.iterationMethod = iterationMethod;
	}
	
	/**
	 * Checks if the convergence occurs.
	 * @param v1 first vector
	 * @param v2 second vector
	 * @return if the convergence occurs
	 */
	private boolean checkConvergence(IVector v1, IVector v2) {
		double aux1 = v1.dot(v1);		
		double aux2 = v2.dot(v2);

		aux1 = Math.sqrt(aux1);
		aux2 = Math.sqrt(aux2);
		
		this.error = aux1 / aux2;

		return (aux1 < (aux2 * this.getTolerance()));
	}

	/** {@inheritDoc} */
	@Override
	public double getTolerance() {
		return tolerance;
	}

	/** {@inheritDoc} */
	@Override
	public void setTolerance(double tolerance) {
		this.tolerance = tolerance;
	}

	/** {@inheritDoc} */
	@Override
	public int getCurrentIteration() {
		return currentIteration;
	}

	/** {@inheritDoc} */
	@Override
	public void setCurrentIteration(int currentIteration) {
		this.currentIteration = currentIteration;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumMaxIterations() {
		return numMaxIterations;
	}

	/** {@inheritDoc} */
	@Override
	public void setNumMaxIterations(int numMaxIterations) {
		this.numMaxIterations = numMaxIterations;
	}

	/** {@inheritDoc} */
	@Override
	public boolean getConvergence() {
		return convergence;		
	}

	/** {@inheritDoc} */
	public double getError() {
		return this.error;
	}
	
}
