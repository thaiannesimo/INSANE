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
 * A class defining a Central Difference Dynamic Solution.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since February 2008
 */
public class CentralDifference extends DynamicEquilibriumPath {

	private static final long serialVersionUID = 1L;
	
	/** An IVector which stores the state variables of step i-1 */
	private IVector previousX;
	
	/** An IVector which stores the state variables of step i */
	private IVector actualX;
	
	/** An IVector which stores the state variables of step i+1 */
	private IVector nextX;
	
	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		if (this.getAssembler().getSizeOfXu() != 0) {

			this.setCuu(this.getAssembler().getCuu());
			this.setAuu(this.getAssembler().getAuu());
			this.setCpu(this.getAssembler().getCpu());
			
			this.previousX = new IVector(this.getAssembler().getSizeOfXu());
			this.actualX = new IVector(this.getAssembler().getSizeOfXu());
			this.nextX = new IVector(this.getAssembler().getSizeOfXu());
			
			//Creating damping matrix accordingly to damping type 
			if (this.getDampingType().equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
				this.setBuu(this.getAssembler().getBuu());
			} else if (this.getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
				this.setBuu(this.getRayleighDampingMatrix());
			} else {
				this.setBuu(new IMatrix(this.getCuu().getNumRow(), this.getCuu().getNumCol()));
				this.getBuu().setZero();
			}

			System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());

			//Persisting initial conditions
			this.getAssembler().setXp();
			this.getAssembler().setDerivedXp();
			this.setCurrentStep(0);
			this.getTimeVector()[0] = 0.0;
			this.getTimeVector()[1] = 0.0;
			this.getAssembler().initLoading();
			this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
			this.getAssembler().update();
			this.hasChanged();
			this.setChanged();
			this.notifyObservers(this);
			
			IVector aux = new IVector(this.getAssembler().getSizeOfXu());
			this.setForces(new IMatrix(this.getAssembler().getSizeOfXu(), 2));
			this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));

			//The first step is performed out of the "for" loop in order to initialize the acceleration
			this.getTimeVector()[0] = 0.0;
			this.getTimeVector()[1] = this.getTimeStepLength();

			this.getAssembler().initLoading();
			this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
			aux = this.getAssembler().getNp();
			aux.add(this.getAssembler().getEp());
			aux.add(this.getPrescribedStateVarEqForces());
			this.getForces().setColumn(0, aux);
			this.getAssembler().initLoading();
			this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
			aux = this.getAssembler().getNp();
			aux.add(this.getAssembler().getEp());
			aux.add(this.getPrescribedStateVarEqForces());
			this.getForces().setColumn(1, aux);
			
			this.setX(this.getAssembler().getXu());
			this.setActualX(new IVector(this.getX()));
			this.setDerivedX(this.getAssembler().getDerivedXu());
			//initializes the acceleration and previous displacement in the first step only
			this.initialAcceleration();
			this.previousDisplacement(this.getTimeVector()[1] - this.getTimeVector()[0]);
			
			this.kinematicSolver();

			this.getAssembler().setXu(this.getX());
			this.getAssembler().setDerivedXu(this.getDerivedX());
			this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());
			
			this.staticSolver();

			this.setCurrentStep(1);
			this.getAssembler().update();
			this.hasChanged();
			this.setChanged();
			this.notifyObservers(this);
			//End of the first integration step

			for (this.setCurrentStep(2); this.getCurrentStep() <= this.getNumMaxSteps(); this.setCurrentStep(this.getCurrentStep() + 1))	{
				this.getTimeVector()[0] = this.getTimeVector()[1];
				this.getTimeVector()[1] = this.getCurrentStep() * this.getTimeStepLength();

				this.getAssembler().initLoading();
				this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
				aux = this.getAssembler().getNp();
				aux.add(this.getAssembler().getEp());
				aux.add(this.getPrescribedStateVarEqForces());
				this.getForces().setColumn(0, aux);
				this.getAssembler().initLoading();
				this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
				aux = this.getAssembler().getNp();
				aux.add(this.getAssembler().getEp());
				aux.add(this.getPrescribedStateVarEqForces());
				this.getForces().setColumn(1, aux);

				this.kinematicSolver();

				this.getAssembler().setXu(this.getX());
				this.getAssembler().setDerivedXu(this.getDerivedX());
				this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());

				this.staticSolver();

				this.getAssembler().update();
				this.hasChanged();
				this.setChanged();
				this.notifyObservers(this);
			}
		} else {
			Iterator<LoadCombination> it = this.getAssembler().getModel().getLoadCombinationsList().iterator();
			while (it.hasNext()) {
				//TODO
			}
		}
	}

	/** 
	 * Solves the kinematic problems of the driver.
	 */
	private void kinematicSolver() {
		IVector f = new IVector(getForces().getColumn(1));
		double deltaT = this.getTimeVector()[1] - this.getTimeVector()[0];

		IMatrix kTilde = new IMatrix(this.kTilde(deltaT));
		IVector fTilde = this.fTilde(f, deltaT);
		
		//Calculating displacements
		IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
		IVector p = new IVector(kTilde.getNumRow());
		kTilde.lud(lu, p);
		nextX.ludBackSolve(lu, fTilde, p);

		//Calculating velocities
		IVector velocities = new IVector(nextX);
		velocities.sub(actualX);
		velocities.scale(1 / (2 * deltaT));
		
		//Calculating accelerations
		IVector accelerations = new IVector(nextX);
		//Subtracting 2 * actualX
		accelerations.sub(actualX);
		accelerations.sub(actualX);
		accelerations.add(previousX);
		accelerations.scale(1 / (deltaT * deltaT));

		//this.setX(nextX);
		this.setX(new IVector(actualX));
		this.setDerivedX(velocities);
		this.setSecondDerivedX(accelerations);
		
		this.setPreviousX(new IVector(actualX));
		this.setActualX(new IVector(nextX));
	}

	/**
	 * Returns the K~ matrix of this solution.
	 * @param deltaT the time length of the current integration step.
	 * @return The kTilde vector
	 */
	private IMatrix kTilde(double deltaT) {
		IMatrix kTilde = new IMatrix(this.getAuu());
		kTilde.scale(1 / (deltaT * deltaT));
		IMatrix aux = new IMatrix(this.getBuu());
		aux.scale(1 / (2 * deltaT));
		kTilde.add(aux);
		return kTilde;
	}

	/**
	 * Returns the F~ vector of this solution.
	 * @param f the force in the current time step.
	 * @param deltaT the time length of the current integration step.
	 * @return The fTilde vector
	 */
	private IVector fTilde(IVector f, double deltaT) {
		
		//Creating matrix A
		IMatrix a = new IMatrix(this.getAuu());
		a.scale(1 / (deltaT * deltaT));
		IMatrix aux = new IMatrix(this.getBuu());
		aux.scale(1 / (2 * deltaT));
		a.sub(aux);
		
		//Creating matrix B
		IMatrix b = new IMatrix(this.getCuu());
		aux = new IMatrix(this.getAuu());
		aux.scale(2 / (deltaT * deltaT));
		b.sub(aux);
		
		//Calculating F~
		IVector fTilde = new IVector(f);
		IVector aux1 = new IVector(f.getSize());
		aux1.mul(a, this.getPreviousX());
		fTilde.sub(aux1);
		aux1.mul(b, this.getX());
		fTilde.sub(aux1);
		
		return fTilde;
	}
	
	/**
	 * Calculates the first acceleration of this solution.
	 */
	private void initialAcceleration() {
		IVector f = new IVector(getForces().getColumn(0));
		IVector aux = new IVector(f.getSize());
		aux.mul(this.getBuu(), this.getDerivedX());
		f.sub(aux);
		//aux.mul(this.getCuu(), this.getX());
		aux.mul(this.getCuu(), this.getActualX());
		f.sub(aux);

		IMatrix lu = new IMatrix(this.getAuu().getNumRow(), this.getAuu().getNumCol());
		IVector p = new IVector(this.getAuu().getNumRow());
		this.getAuu().lud(lu, p);
		aux.ludBackSolve(lu, f, p);
		this.setSecondDerivedX(new IVector(aux));
	}
	
	/**
	 * Calculates the displacement of the step i-1.
	 * @param deltaT the time length of the current integration step.
	 */
	private void previousDisplacement(double deltaT) {
		IVector disp = new IVector(this.getActualX());
		IVector aux = new IVector(this.getDerivedX());
		aux.scale(deltaT);
		disp.sub(aux);
		aux = new IVector(this.getSecondDerivedX());
		aux.scale(deltaT * deltaT / 2);
		disp.sub(aux);
		this.setPreviousX(new IVector(disp));
	}
	
	/** {@inheritDoc} */
	@Override
	protected IMatrix getRayleighDampingMatrix() {
		IMatrix aux = new IMatrix(this.getAuu());
		aux.scale(this.getRayleighCoefficientA());
		IMatrix aux1 = new IMatrix(this.getCuu());
		aux1.scale(this.getRayleighCoefficientB());
		aux.add(aux1);
		return aux;
	}

	/**
	 * @return the previousX
	 */
	public IVector getPreviousX() {
		return previousX;
	}

	/**
	 * @param previousX the previousX to set
	 */
	public void setPreviousX(IVector previousX) {
		this.previousX = previousX;
	}

	/**
	 * @return the actualX
	 */
	public IVector getActualX() {
		return actualX;
	}

	/**
	 * @param actualX the actualX to set
	 */
	public void setActualX(IVector actualX) {
		this.actualX = actualX;
	}

	/**
	 * @return the nextX
	 */
	public IVector getNextX() {
		return nextX;
	}

	/**
	 * @param nextX the nextX to set
	 */
	public void setNextX(IVector nextX) {
		this.nextX = nextX;
	}
		
}
