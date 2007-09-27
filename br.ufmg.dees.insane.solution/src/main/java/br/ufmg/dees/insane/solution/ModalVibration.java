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

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.imodal.IModal;

/**
 * This Solution solves the eigenvalue problem for a vibration modal problem.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007
 */
public class ModalVibration extends Observable implements Solution, Observer, Serializable{
	
	private static final long serialVersionUID = 1L;
	
	Assembler assembler;
	private String label;
	private IModal modalSolver;
	
	/**The number of natural frequencies.*/
	private int numberOfModes;
	
	/**The natural frequencies.*/
	private IVector naturalFrequencies;
	
	/**The natural vibration modes.*/
	private IMatrix naturalVibrationModes;
	
	@Override
	public void addObserver(Observer arg0) {
	}

	@Override
	public void execute() throws Exception {
		modalSolver.setModalProblem(assembler.getCuu(), assembler.getAuu());
		modalSolver.modalSolver();
		naturalFrequencies = new IVector(modalSolver.getEigenValues());
		naturalVibrationModes = modalSolver.getEigenVectors();
		numberOfModes = modalSolver.getNumOfModes();
	}

	@Override
	public Assembler getAssembler() {
		return this.assembler;
	}

	@Override
	public String getLabel() {
		return label;
	}

	@Override
	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
		assembler.init();
	}

	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * @return the modalSolver
	 */
	public IModal getModalSolver() {
		return modalSolver;
	}

	/**
	 * @param modalSolver the modalSolver to set
	 */
	public void setModalSolver(IModal modalSolver) {
		this.modalSolver = modalSolver;
	}

	/**
	 * @return the naturalFrequencies
	 */
	public IVector getNaturalFrequencies() {
		return naturalFrequencies;
	}

	/**
	 * @param naturalFrequencies the naturalFrequencies to set
	 */
	public void setNaturalFrequencies(IVector naturalFrequencies) {
		this.naturalFrequencies = naturalFrequencies;
	}

	/**
	 * @return the naturalVibrationModes
	 */
	public IMatrix getNaturalVibrationModes() {
		return naturalVibrationModes;
	}

	/**
	 * @param naturalVibrationModes the naturalVibrationModes to set
	 */
	public void setNaturalVibrationModes(IMatrix naturalVibrationModes) {
		this.naturalVibrationModes = naturalVibrationModes;
	}
	
	/**
	 * @return the numberOfModes
	 */
	public int getNumberOfModes() {
		return numberOfModes;
	}

	/**
	 * @param numberOfModes the numberOfModes to set
	 */
	public void setNumberOfModes(int numberOfModes) {
		this.numberOfModes = numberOfModes;
	}

	@Override
	public void update(Observable o, Object arg) {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers(this);
	}

}
