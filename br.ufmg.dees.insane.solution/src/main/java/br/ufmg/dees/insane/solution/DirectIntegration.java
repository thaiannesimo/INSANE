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
import br.ufmg.dees.insane.util.SingularMatrixException;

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
	
	@Override
	public void execute() throws Exception {
		
		try	{
			if (assembler.getSizeOfXu()!=0)	{
				
				cuu = assembler.getCuu();
				auu = assembler.getAuu();
				
				//Creating damping matrix accordingly to damping type 
				if (this.dampingType.equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
					buu = assembler.getBuu();
				} 
				else if (this.dampingType.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
					buu = new IMatrix(auu);
					buu.scale(this.rayleighCoefficientA);
					IMatrix aux = cuu;
					aux.scale(this.rayleighCoefficientB);
					buu.add(aux);
				}
				else {
					buu = new IMatrix(cuu.getNumRow(), cuu.getNumCol());
				}
				
				Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
				while (it.hasNext()){
					LoadCombination lcomb = it.next();
					System.out.println("Solving for Load Combination "+lcomb.getLabel());
					
					IVector aux = new IVector(assembler.getSizeOfXu());
					forces = new IMatrix(assembler.getSizeOfXu(),2);
					deltaX = new IVector(assembler.getSizeOfXu());
					numMaxSteps=(int)(this.getEndTime()/this.getTimeStepLength());
					
					//The first step is performed out of the "for" loop in order to initialize the acceleration
					timeVector.setElement(0, 0.0);
					timeVector.setElement(1, this.getTimeStepLength());
					
					assembler.initLoading();
					assembler.addLoading(lcomb, timeVector.getElement(0));
					aux = assembler.getNp();
					aux.add(assembler.getEp());
					//TODO adicionar forcas nodais equivalente a
					//aceleracoes, velocidades e deslocamentos iniciais 
					this.forces.setColumn(0, aux);
					assembler.initLoading();
					assembler.addLoading(lcomb, timeVector.getElement(1));
					aux = assembler.getNp();
					aux.add(assembler.getEp());
					//TODO adicionar forcas nodais equivalente a
					//aceleracoes, velocidades e deslocamentos iniciais
					this.forces.setColumn(1, aux);
					
					//this.x = assembler.getXp();
					//this.derivedX = assembler.getDerivedXp();
					this.x = assembler.getXu();
					this.derivedX = assembler.getDerivedXu();
					//initializes the acceleration in the first step only
					this.initialAcceleration();	
					
					//assembler.setXu(x);
					//assembler.setDerivedXu(derivedX);
					//assembler.setSecondDerivedXu(secondDerivedX);
					
					this.kinematicSolver();
					
					assembler.setXu(x);
					assembler.setDerivedXu(derivedX);
					assembler.setSecondDerivedXu(secondDerivedX);
					
					currentStep++;
					assembler.update();
					this.hasChanged();
					this.setChanged();
					this.notifyObservers(this);
					//End of the first integration step

					for(currentStep=2; currentStep<=numMaxSteps; currentStep++)	{
						timeVector.setElement(0,timeVector.getElement(1));
						timeVector.setElement(1,currentStep*this.getTimeStepLength());
						
						assembler.initLoading();
						assembler.addLoading(lcomb, timeVector.getElement(0));
						aux = assembler.getNp();
						aux.add(assembler.getEp());
						//TODO adicionar forcas nodais equivalente a
						//aceleracoes, velocidades e deslocamentos iniciais 
						this.forces.setColumn(0, aux);
						assembler.initLoading();
						assembler.addLoading(lcomb, timeVector.getElement(1));
						aux = assembler.getNp();
						aux.add(assembler.getEp());
						//TODO adicionar forcas nodais equivalente a
						//aceleracoes, velocidades e deslocamentos iniciais
						this.forces.setColumn(1, aux);
						
						this.kinematicSolver();
						
						assembler.setXu(x);
						assembler.setDerivedXu(derivedX);
						assembler.setSecondDerivedXu(secondDerivedX);

						assembler.update();
						this.hasChanged();
						this.setChanged();
						this.notifyObservers(this);
					}
				}
			}
			else {
				Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
				while (it.hasNext()){
					//TODO
				}
			}

		} 
		catch (SingularMatrixException e) {
			throw (e);
		} 
		catch (Exception e1) {
			System.out.println("An exception occured during model analysis.");
			System.out.println(e1.getClass());
		}
	}

	/** 
	 * Solves the kinematic problems of the driver.
	 */
	private void kinematicSolver() {
		IVector deltaF = new IVector(forces.getColumn(1));
		deltaF.sub(forces.getColumn(0));
		double deltaT = timeVector.getElement(1) - timeVector.getElement(0);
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
		f = new IVector(forces.getColumn(0));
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
	
}