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

import java.util.Iterator;

import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class defining a Direct Integration Dynamic Solution
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */
public class DirectIntegration extends DynamicEquilibriumPath {

	private static final long serialVersionUID = 1L;

	/**The Newmark integration order of this solution.*/
	private double newmarkFactor;

	/**The Numerical damping of this solution.*/
	private double numericalDampingFactor;

	/**The Hilber correction factor of this solution.*/
	private double hilberFactor;

	/**The displacement variation of previous integration step of this solution.*/
	private IVector deltaX;

	/**The Q vector of the direct integration solution.*/
	private IVector qVector;

	/**The R vector of the direct integration solution.*/
	private IVector rVector;
	
	//Matrices used
	private IMatrix apu;
	private IMatrix bpu;
	private IMatrix cpu;
	
	@Override
	public void execute() throws Exception {
		if (assembler.getSizeOfXu()!=0)	{

			cuu = assembler.getCuu();
			auu = assembler.getAuu();

			//Creating damping matrix accordingly to damping type 
			if (this.dampingType.equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
				buu = assembler.getBuu();
			} 
			else if (this.dampingType.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
				buu = this.getRayleighDampingMatrix();
			}
			else {
				buu = new IMatrix(cuu.getNumRow(), cuu.getNumCol());
				buu.setZero();
			}

			System.out.println("Solving for Load Combination "+ loadCombination.getLabel());

			//Persisting initial conditions
			assembler.setXp();
			assembler.setDerivedXp();
			this.currentStep = 0;
			timeVector[0] = 0.0;
			timeVector[1] = 0.0;
			assembler.update();
			this.hasChanged();
			this.setChanged();
			this.notifyObservers(this);

			IVector aux = new IVector(assembler.getSizeOfXu());
			forces = new IMatrix(assembler.getSizeOfXu(),2);
			deltaX = new IVector(assembler.getSizeOfXu());
			numMaxSteps=(int)(this.getEndTime()/this.getTimeStepLength());

			//The first step is performed out of the "for" loop in order to initialize the acceleration
			timeVector[0] = 0.0;
			timeVector[1] = this.getTimeStepLength();

			assembler.initLoading();
			assembler.addLoading(loadCombination, timeVector[0]);
			aux = assembler.getNp();
			aux.add(assembler.getEp());
			aux.add(this.getPrescribedStateVarEqForces());
			this.forces.setColumn(0, aux);
			assembler.initLoading();
			assembler.addLoading(loadCombination, timeVector[1]);
			aux = assembler.getNp();
			aux.add(assembler.getEp());
			aux.add(this.getPrescribedStateVarEqForces());
			this.forces.setColumn(1, aux);
			
			this.x = assembler.getXu();
			this.derivedX = assembler.getDerivedXu();
			//initializes the acceleration in the first step only
			this.initialAcceleration();	

			this.kinematicSolver();

			assembler.setXu(x);
			assembler.setDerivedXu(derivedX);
			assembler.setSecondDerivedXu(secondDerivedX);
			
			apu = assembler.getApu();
			cpu = assembler.getCpu();
			bpu = this.getBpu();
			
			this.staticSolver();

			this.currentStep = 1;
			assembler.update();
			this.hasChanged();
			this.setChanged();
			this.notifyObservers(this);
			//End of the first integration step

			for(currentStep=2; currentStep<=numMaxSteps; currentStep++)	{
				timeVector[0] = timeVector[1];
				timeVector[1] = currentStep*this.getTimeStepLength();

				assembler.initLoading();
				assembler.addLoading(loadCombination, timeVector[0]);
				aux = assembler.getNp();
				aux.add(assembler.getEp());
				aux.add(this.getPrescribedStateVarEqForces());
				this.forces.setColumn(0, aux);
				assembler.initLoading();
				assembler.addLoading(loadCombination, timeVector[1]);
				aux = assembler.getNp();
				aux.add(assembler.getEp());
				aux.add(this.getPrescribedStateVarEqForces());
				this.forces.setColumn(1, aux);

				this.kinematicSolver();

				assembler.setXu(x);
				assembler.setDerivedXu(derivedX);
				assembler.setSecondDerivedXu(secondDerivedX);

				this.staticSolver();

				assembler.update();
				this.hasChanged();
				this.setChanged();
				this.notifyObservers(this);
			}
		}
		else {
			Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
			while (it.hasNext()){
				//TODO
			}
		}
	}

	/** 
	 * Solves the kinematic problems of the driver.
	 */
	private void kinematicSolver() {
		IVector deltaF = new IVector(forces.getColumn(1));
		deltaF.sub(forces.getColumn(0));
		double deltaT = timeVector[1] - timeVector[0];
		this.qVector(deltaT);		//initializes the Q vector
		this.rVector(deltaT);		//initializes the R vector

		IMatrix kTilde = new IMatrix(this.kTilde(deltaT));
		IVector deltaFTilde = this.deltaFTilde(deltaF, deltaT);
		IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
		IVector p = new IVector(kTilde.getNumRow());
		kTilde.LUD(lu, p);
		deltaX.LUDBackSolve(lu, deltaFTilde, p);

		IVector deltaVelocities = new IVector(deltaX);
		deltaVelocities.scale(numericalDampingFactor/newmarkFactor/deltaT);
		deltaVelocities.sub(rVector);

		IVector deltaAccelerations = new IVector(deltaX);
		deltaAccelerations.scale(1/newmarkFactor/deltaT/deltaT);
		deltaAccelerations.sub(qVector);

		x.add(deltaX);
		derivedX.add(deltaVelocities);
		secondDerivedX.add(deltaAccelerations);
	}

	/**
	 * Returns the Q vector of this solution.
	 * @param deltaT the time length of the current integration step.
	 */
	private void qVector(double deltaT) {
		qVector = new IVector(derivedX);
		qVector.scale(1/newmarkFactor/deltaT);
		IVector aux = new IVector(secondDerivedX);
		aux.scale(0.5/newmarkFactor);
		qVector.add(aux);		
	}

	/**
	 * Returns the R vector of this solution.
	 * @param deltaT the time length of the current integration step.
	 */
	private void rVector(double deltaT) {
		rVector = new IVector(derivedX);
		rVector.scale(numericalDampingFactor/newmarkFactor);
		IVector aux = new IVector(secondDerivedX);
		aux.scale((0.5*numericalDampingFactor/newmarkFactor-1)*deltaT);
		rVector.add(aux);		
	}

	/**
	 * Returns the deltaF~ vector of this solution.
	 * @param deltaF the force variation within the current time step.
	 * @param deltaT the time length of the current integration step.
	 */
	private IVector deltaFTilde(IVector deltaF, double deltaT) {
		IVector aux = new IVector(deltaF.getSize()); 
		IVector deltaFTilde = new IVector(deltaF);
		aux.mul(auu, qVector);
		deltaFTilde.add(aux);
		aux.mul(buu, rVector);
		deltaFTilde.add(aux);
		deltaX.scale(hilberFactor);
		aux.mul(cuu, deltaX);
		deltaFTilde.add(aux);
		return deltaFTilde;
	}

	/**
	 * Returns the K~ matrix of this solution.
	 * @param deltaT the time length of the current integration step.
	 */
	private IMatrix kTilde(double deltaT) {
		IMatrix kTilde = new IMatrix(cuu);
		kTilde.scale(1+hilberFactor);
		IMatrix aux = new IMatrix(auu);
		aux.scale(1/newmarkFactor/deltaT/deltaT);
		kTilde.add(aux);
		aux =new IMatrix(buu);
		aux.scale(numericalDampingFactor/newmarkFactor/deltaT);
		kTilde.add(aux);
		return kTilde;
	}

	/**
	 * Calculates the first acceleration of this solution.
	 */
	private void initialAcceleration() {
		IVector f = new IVector(forces.getColumn(0));
		IVector aux = new IVector(f.getSize());
		aux.mul(buu, derivedX);
		f.sub(aux);
		aux.mul(cuu, x);
		f.sub(aux);

		IMatrix lu = new IMatrix(auu.getNumRow(), auu.getNumCol());
		IVector p = new IVector(auu.getNumRow());
		auu.LUD(lu, p);
		aux.LUDBackSolve(lu, f, p);
		secondDerivedX = new IVector(aux);
	}
	
	@Override
	protected IMatrix getRayleighDampingMatrix() {
		IMatrix aux = new IMatrix(auu);
		aux.scale(this.rayleighCoefficientA);
		IMatrix aux1 = new IMatrix(cuu);
		aux1.scale(this.rayleighCoefficientB);
		aux.add(aux1);
		return aux;
	}
	
	/**
	 * @return the newmarkFactor
	 */
	public double getNewmarkFactor() {
		return newmarkFactor;
	}

	/**
	 * @param newmarkFactor the newmarkFactor to set
	 */
	public void setNewmarkFactor(double newmarkFactor) {
		this.newmarkFactor = newmarkFactor;
	}

	/**
	 * @return the numericalDampingFactor
	 */
	public double getNumericalDampingFactor() {
		return numericalDampingFactor;
	}

	/**
	 * @param numericalDampingFactor the numericalDampingFactor to set
	 */
	public void setNumericalDampingFactor(double numericalDampingFactor) {
		this.numericalDampingFactor = numericalDampingFactor;
	}

	/**
	 * @return the hilberFactor
	 */
	public double getHilberFactor() {
		return hilberFactor;
	}

	/**
	 * @param hilberFactor the hilberFactor to set
	 */
	public void setHilberFactor(double hilberFactor) {
		this.hilberFactor = hilberFactor;
	}
	
	/**
	 * Calculates the solution of the static problem of this fem model.
	 */
	private void staticSolver() throws Exception {
		IVector x = assembler.getXu();
		IVector x1 = assembler.getDerivedXu();
		IVector x2 = assembler.getSecondDerivedXu();
		
		IVector f = new IVector(assembler.getSizeOfXp());
		
		f.mul(apu, x2);
		f.add(bpu.mul(x1));
		f.add(cpu.mul(x));
		
		f.sub(assembler.getNu());
		f.sub(assembler.getEu());
		f.sub(this.getReactionsPrescribedStateVarEqForces());
		
		assembler.setNu(f);
		assembler.setXp();
	}
	
	/**
	 * Returns the correct bup matrix for this solution.
	 * @return The correct bup matrix for this solution.
	 * @throws Exception
	 */
	private IMatrix getBpu() throws Exception {
		IMatrix bpu = new IMatrix (assembler.getSizeOfXp(), assembler.getSizeOfXu());
		//Creating damping matrix accordingly to damping type 
		if (this.dampingType.equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
			bpu = assembler.getBpu();
		} 
		else if (this.dampingType.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
			bpu = this.getReactionsRayleighDampingMatrix();
		}
		return bpu;
	}

}
