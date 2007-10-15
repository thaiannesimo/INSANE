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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class defining a Dynamic Equilibrium Path
 * @author Flavio Fonseca, Roque Pitangueira
 * @since October 2007
 */
public abstract class DynamicEquilibriumPath extends EquilibriumPath {
	
	protected static final long serialVersionUID = 1L;
	
	/** The assembler for this solution.*/
	protected Assembler assembler;
	
	/** The time step lenght of this solution.*/
	protected double timeStepLength;
	
	/** The current time step lenght of this solution.*/
	protected double actualDeltaTime;
	
	/** The time vector of this solution.*/
	protected IVector timeVector = new IVector(2);
	
	/** The end time of this solution.*/
	protected double endTime;
	
	/**The first Rayleigh Coefficient.*/
	protected double rayleighCoefficientA;
	
	/**The second Rayleigh Coefficient.*/
	protected double rayleighCoefficientB;
	
	/**The damping type.*/
	protected String dampingType;
	
	/**The current load combination.*/
	protected LoadCombination loadCombination;
	
	/*The damping keys */
	public static final String PRESCRIBED_DAMPING = "prescribed";
	public static final String MATERIAL_DAMPING = "material";
	public static final String RAYLEIGH_DAMPING = "rayleigh";
	
	/* The matrices and vectors used */
	protected IMatrix auu;
	protected IMatrix buu;
	protected IMatrix cuu;
	protected IVector x;
	protected IVector derivedX;
	protected IVector secondDerivedX;
	protected IMatrix forces;
	protected IVector f;
	
	/**
	 * @return the actualDeltaTime
	 */
	public double getActualDeltaTime() {
		return actualDeltaTime;
	}

	/**
	 * @param actualDeltaTime the actualDeltaTime to set
	 */
	public void setActualDeltaTime(double actualDeltaTime) {
		this.actualDeltaTime = actualDeltaTime;
	}

	/**
	 * @return the timeVector
	 */
	public IVector getTimeVector() {
		return timeVector;
	}

	/**
	 * @param timeVector the timeVector to set
	 */
	public void setTimeVector(IVector timeVector) {
		this.timeVector = timeVector;
	}

	@Override
	public Assembler getAssembler() {
		return assembler;
	}

	@Override
	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
		assembler.init();
	}

	/**
	 * @return the timeStepLength
	 */
	public double getTimeStepLength() {
		return timeStepLength;
	}

	/**
	 * @param timeStepLength the timeStepLength to set
	 */
	public void setTimeStepLength(double timeStepLength) {
		this.timeStepLength = timeStepLength;
	}

	/**
	 * @return the endTime
	 */
	public double getEndTime() {
		return endTime;
	}

	/**
	 * @param endTime the endTime to set
	 */
	public void setEndTime(double endTime) {
		this.endTime = endTime;
	}
	
	/**
	 * @return the rayleighCoefficientA
	 */
	public double getRayleighCoefficientA() {
		return rayleighCoefficientA;
	}

	/**
	 * @param rayleighCoefficientA the rayleighCoefficientA to set
	 */
	public void setRayleighCoefficientA(double rayleighCoefficientA) {
		this.rayleighCoefficientA = rayleighCoefficientA;
	}

	/**
	 * @return the rayleighCoefficientB
	 */
	public double getRayleighCoefficientB() {
		return rayleighCoefficientB;
	}

	/**
	 * @param rayleighCoefficientB the rayleighCoefficientB to set
	 */
	public void setRayleighCoefficientB(double rayleighCoefficientB) {
		this.rayleighCoefficientB = rayleighCoefficientB;
	}

	/**
	 * @return the dampingType
	 */
	public String getDampingType() {
		return dampingType;
	}

	/**
	 * @param dampingType the dampingType to set
	 */
	public void setDampingType(String dampingType) {
		this.dampingType = dampingType;
	}
	
	/**
	 * Calculates the Rayleigh damping matrix.<br>
	 * C = ar1*M + ar2*K
	 * @return The Rayleigh damping matrix
	 */
	protected IMatrix getRayleighDampingMatrix() {
		IMatrix aux = new IMatrix(auu);
		aux.scale(this.rayleighCoefficientA);
		IMatrix aux1 = new IMatrix(cuu);
		aux1.scale(this.rayleighCoefficientB);
		aux.add(aux1);
		return aux;
	}
	

	/** 
	 * Returns the Equivalent Nodal Force caused by prescribed displacements, velocities and accelerations.
	 * @return the Equivalent Nodal Force caused by prescribed displacements, velocities and accelerations
	 * @throws Exception
	 */
	protected IVector getPrescribedStateVarEqForces() throws Exception {
		//Prescribed displacements
		IMatrix mup = assembler.getCup();
		IVector fed = new IVector(mup.getNumRow());
		fed.mul(mup, assembler.getXp());
		fed.negate();
		
		//Prescribed accelerations
		mup = assembler.getAup();
		IVector aux = new IVector(mup.getNumRow());
		aux.mul(mup, assembler.getSecondDerivedXp());
		fed.sub(aux);
		
		//Prescribed velocities
		mup = assembler.getBup();
		aux = new IVector(mup.getNumRow());
		aux.mul(mup, assembler.getDerivedXp());
		fed.sub(aux);
		
		return (fed);
	}
	
	/** 
	 * Returns the Equivalent Nodal Force caused by prescribed displacements,
	 * velocities and accelerations needed for cumputing nodal reactions.
	 * @return the Equivalent Nodal Force caused by prescribed displacements, velocities and accelerations needed for cumputing nodal reactions.
	 * @throws Exception
	 */
	protected IVector getReactionsPrescribedStateVarEqForces() throws Exception	{
		//Prescribed displacements
		IMatrix mpp = assembler.getCpp();
		IVector fed = new IVector (mpp.getNumRow());
		fed.mul(mpp, assembler.getXp());
		fed.negate();
		
		//Prescribed accelerations
		mpp = assembler.getApp();
		IVector aux = new IVector(mpp.getNumRow());
		aux.mul(mpp, assembler.getSecondDerivedXp());
		fed.sub(aux);
		
		//Prescribed velocities
		mpp = assembler.getBpp();
		aux = new IVector(mpp.getNumRow());
		aux.mul(mpp, assembler.getDerivedXp());
		fed.sub(aux);
		
		return (fed);
	}
	
	protected void staticSolver() throws Exception {
		IMatrix a = assembler.getAup();
		IMatrix b = assembler.getBup();
		IMatrix c = assembler.getCup();
		IVector x = assembler.getXu();
		IVector x1 = assembler.getDerivedXu();
		IVector x2 = assembler.getSecondDerivedXu();
		
		IVector f = new IVector(assembler.getSizeOfXp());
		
		f.mul(a, x2);
		f.add(b.mul(x1));
		f.add(c.mul(x));
		
		f.sub(assembler.getNu());
		f.sub(assembler.getEu());
		f.sub(this.getReactionsPrescribedStateVarEqForces());
		
		assembler.setNu(f);
		assembler.setXp();
	}

	@Override
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}

	@Override
	public void setLoadCombination(LoadCombination loadCombination) {
		this.loadCombination = loadCombination;
	}
}