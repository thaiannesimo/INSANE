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
	private byte convType;
	private boolean convergence = false;
	private double error = 0.0;
	private IMatrix cuut;

	private IVector fi0;
	private IVector fi;
	
	private IVector displacements;
	private IVector velocities;
	private IVector accelerations;
	
	private double a0 = 0;
	private double a1 = 0;
	private double a2 = 0;
	private double a3 = 0;
	private double a4 = 0;
	private double a5 = 0;
	/*
	private double a6 = 0;
	private double a7 = 0;
	private double a8 = 0;
	private double a9 = 0;
	private double a10 = 0;
	*/
	
	/** {@inheritDoc} */
	@Override
	protected void kinematicSolver() throws Exception {
		
		double deltaT = this.getTimeVector()[1] - this.getTimeVector()[0];
		a0 = 1.0 / this.getNewmarkFactor() / deltaT / deltaT;
		a1 = this.getNumericalDampingFactor() / this.getNewmarkFactor() / deltaT;
		a2 = 1.0 / this.getNewmarkFactor() / deltaT;
		a3 = 0.5 / this.getNewmarkFactor() / deltaT - 1;
		a4 = this.getNumericalDampingFactor() / this.getNewmarkFactor() - 1;
		a5 = 0.5 * deltaT * (this.getNumericalDampingFactor() / this.getNewmarkFactor() - 2);
		/*
		a6 = a0;
		a7 = -a2;
		a8 = -a3;
		a9 = deltaT * (1 - this.getNumericalDampingFactor());
		a10 = deltaT * this.getNumericalDampingFactor();
		*/
		
		if (iterationMethod.equals(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON)) {
			this.standardNewtonRaphsonSolver(deltaT);
		} else if (iterationMethod.equals(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON)) {
			this.modifiedNewtonRaphsonSolver(deltaT);
		}
		
	}

	/**
	 * Solves the problem for displacements, using the standard Newton-Raphson scheme.
	 * @param deltaT the time interval of each time step
	 * @throws Exception An Exception can be thrown
	 */
	private void standardNewtonRaphsonSolver(double deltaT) throws Exception {
	}

	/**
	 * Solves the problem for displacements, using the modified Newton-Raphson scheme.
	 * @param deltaT the time interval of each time step
	 * @throws Exception An Exception can be thrown
	 */
	private void modifiedNewtonRaphsonSolver(double deltaT) throws Exception {

		this.setCuut(this.getAssembler().getIncrementalCuu());
		IMatrix kTilde;
		this.getDeltaX().zero();
		this.fi0 = this.getAssembler().getFp();
		this.setCurrentIteration(1);

		kTilde = this.kTilde(deltaT);
		IVector fTilde = this.fTilde(deltaT);
		
		IVector dx = new IVector(this.getDeltaX().getSize());
		fi = new IVector(this.getDeltaX().getSize());
		
		IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
		IVector p = new IVector(kTilde.getNumRow());
		kTilde.lud(lu, p);
		this.getDeltaX().ludBackSolve(lu, fTilde, p);
		
		//perfoming iterations
		while (this.getCurrentIteration() <= this.getNumMaxIterations()) {
			
			this.updateStateVariables(deltaT);
			
			IVector dfi = new IVector(fi0.getSize());
			dfi.mul(cuut, this.getDeltaX());
			fi.add(fi0, dfi);
			
			fTilde = new IVector(this.getForces().getColumn(1));
			IVector auxVec = new IVector(fTilde.getSize());
			auxVec.mul(this.getAuu(), this.getSecondDerivedX());
			fTilde.sub(auxVec);
			auxVec.mul(this.getBuu(), this.getDerivedX());
			fTilde.sub(auxVec);
			fTilde.sub(fi);
			
			lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
			p = new IVector(kTilde.getNumRow());
			kTilde.lud(lu, p);
			dx.ludBackSolve(lu, fTilde, p);
			
			this.getDeltaX().add(dx);
			
			if (convType == DynamicNonLinearSolution.FORCE) {
				//convergence = this.checkConvergence(dR2, dF);
			} else if (convType == DynamicNonLinearSolution.DISPLACEMENT) {
				IVector xTotal = new IVector(this.getDeltaX());
				xTotal.add(this.getX());
				convergence = this.checkConvergence(this.getDeltaX(), xTotal);
			} else if (convType == DynamicNonLinearSolution.BOTH) {
				//convergence = this.checkConvergence(dR2, dR1) && this.checkConvergence(dx, this.getDeltaX());
			}

			this.hasChanged();
			this.setChanged();
			this.notifyObservers(this);

			if (convergence) {
				//System.out.println("Iteracoes: " + this.getCurrentIteration());
				fi0.add(fi);
				this.setX(displacements);
				this.setDerivedX(velocities);
				this.setSecondDerivedX(accelerations);
				this.setCurrentIteration(0);
				return;
			} else {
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

		return (error < this.getTolerance());
	}

	/** {@inheritDoc} */
	@Override
	protected IMatrix kTilde(double deltaT) {
		IMatrix kTilde = new IMatrix(this.getCuut());
		kTilde.scale(1 + this.getHilberFactor());
		IMatrix aux = new IMatrix(this.getAuu());
		aux.scale(a0);
		kTilde.add(aux);
		aux = new IMatrix(this.getBuu());
		aux.scale(a1);
		kTilde.add(aux);
		return kTilde;
	}

	/** {@inheritDoc} */
	protected IVector fTilde(double deltaT) {
		IVector fTilde = new IVector(this.getForces().getColumn(1));
		
		IVector auxVec1 = new IVector(this.getDerivedX());
		auxVec1.scale(a2);
		IVector auxVec2 = new IVector(this.getSecondDerivedX());
		auxVec2.scale(a3);
		IVector auxVec3 = new IVector(fTilde.getSize());
		auxVec3.add(auxVec1, auxVec2);
		auxVec3.mul(this.getAuu(), auxVec3);
		fTilde.add(auxVec3);
		
		auxVec1 = new IVector(this.getDerivedX());
		auxVec1.scale(a4);
		auxVec2 = new IVector(this.getSecondDerivedX());
		auxVec2.scale(a5);
		auxVec3.add(auxVec1, auxVec2);
		auxVec3.mul(this.getBuu(), auxVec3);
		fTilde.add(auxVec3);
		
		fTilde.sub(fi0);
		
		return fTilde;
	}

	/**
	 * Updates the state variables.
	 * @param deltaT The time interval of this time step
	 */
	private void updateStateVariables(double deltaT) {
		IVector auxVec1;
		
		velocities = new IVector(this.getDeltaX());
		velocities.scale(a0);
		auxVec1 = new IVector(this.getDerivedX());
		auxVec1.scale(a2);
		velocities.sub(auxVec1);
		auxVec1 = new IVector(this.getSecondDerivedX());
		auxVec1.scale(a3);
		velocities.sub(auxVec1);
		
		accelerations = new IVector(this.getDeltaX());
		accelerations.scale(a1);
		auxVec1 = new IVector(this.getDerivedX());
		auxVec1.scale(a4);
		accelerations.sub(auxVec1);
		auxVec1 = new IVector(this.getSecondDerivedX());
		auxVec1.scale(a5);
		accelerations.sub(auxVec1);
		
		displacements = new IVector(this.getDeltaX());
		displacements.add(this.getX()); 
	}
	
	/**
	 * Updates damping matrix.
	 */
	/*
	private void updateDampingMatrix() {
		if (this.getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
			IMatrix aux = new IMatrix(this.getAuu());
			aux.scale(this.getRayleighCoefficientA());
			IMatrix aux1 = new IMatrix(this.getCuut());
			aux1.scale(this.getRayleighCoefficientB());
			aux.add(aux1);
			this.setBuu(aux);
		}
	}
	*/
	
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
	@Override
	public double getError() {
		return this.error;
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

	/**
	 * @return the cuut
	 */
	public IMatrix getCuut() {
		return cuut;
	}

	/**
	 * @param cuut the cuut to set
	 */
	public void setCuut(IMatrix cuut) {
		this.cuut = cuut;
	}

}
