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
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.util.eigenvalueSolver.EigenvalueSolver;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This Solution solves the eigenvalue problem for a vibration modal problem.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007, last modified October 2007
 */
public class ModalVibration extends Observable implements Solution, ModalSolution, Observer, Serializable {

	private static final long serialVersionUID = 1L;

	private Assembler assembler;
	private String label;
	private EigenvalueSolver modalSolver;
	private LoadCombination loadCombination;

	/**The current mode.*/
	private int currentMode;

	/**The number of natural frequencies.*/
	private int numberOfModes;

	/**The precision of this solution.*/
	private double precision;

	/**The natural frequencies.*/
	private IVector naturalFrequencies;

	/**The natural vibration modes.*/
	private IMatrix naturalVibrationModes;

	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		currentMode = 0;
		IMatrix cuu = assembler.getCuu();
		IMatrix auu = assembler.getAuu();
		modalSolver.setModalProblem(cuu, auu);
		modalSolver.setNumOfModes(numberOfModes);
		modalSolver.setPrecision(precision);
		modalSolver.modalSolver();
		naturalFrequencies = new IVector(modalSolver.getEigenValues());
		for (int i = 0; i < numberOfModes; i++) {
			naturalFrequencies.setElement(i, Math.sqrt(naturalFrequencies.getElement(i)));
		}
		naturalVibrationModes = modalSolver.getEigenVectors();

		//Setting mode displacements to each degree of freedom
		//and persisting it in many files
		for (int i = 0; i < numberOfModes; i++) {
			currentMode++;
			assembler.setXu(naturalVibrationModes.getColumn(i));
			assembler.update();
			this.hasChanged();
			this.setChanged();
			this.notifyObservers(this);
		}
	}

	/** {@inheritDoc} */
	@Override
	public Assembler getAssembler() {
		return this.assembler;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setAssembler(Assembler asb) {
		this.assembler = asb;
		asb.init();
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String lbl) {
		this.label = lbl;
	}

	/** {@inheritDoc} */
	@Override
	public EigenvalueSolver getModalSolver() {
		return modalSolver;
	}

	/** {@inheritDoc} */
	@Override
	public void setModalSolver(EigenvalueSolver modSolver) {
		this.modalSolver = modSolver;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getNaturalFrequencies() {
		return naturalFrequencies;
	}

	/**
	 * Sets the natural frequencies.
	 * @param natFreq the naturalFrequencies to set
	 */
	public void setNaturalFrequencies(IVector natFreq) {
		this.naturalFrequencies = natFreq;
	}

	/**
	 * Returns the natural vibration modes.
	 * @return the naturalVibrationModes
	 */
	public IMatrix getNaturalVibrationModes() {
		return naturalVibrationModes;
	}

	/**
	 * Sets the natural vibration modes.
	 * @param natVibModes the naturalVibrationModes to set
	 */
	public void setNaturalVibrationModes(IMatrix natVibModes) {
		this.naturalVibrationModes = natVibModes;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfModes() {
		return numberOfModes;
	}

	/** {@inheritDoc} */
	@Override
	public void setNumberOfModes(int numModes) {
		this.numberOfModes = numModes;
	}

	/** {@inheritDoc} */
	@Override
	public void update(Observable o, Object arg) {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers(this);
	}

	/** {@inheritDoc} */
	@Override
	public double getPrecision() {
		return precision;
	}

	/** {@inheritDoc} */
	@Override
	public void setPrecision(double prec) {
		this.precision = prec;
	}

	/**
	 * Returns the current mode.
	 * @return the currentMode
	 */
	public int getCurrentMode() {
		return currentMode;
	}

	/**
	 * Sets the current mode.
	 * @param cm the currentMode to set
	 */
	public void setCurrentMode(int cm) {
		this.currentMode = cm;
	}
	
	/** {@inheritDoc} */
	@Override
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}

	/** {@inheritDoc} */
	@Override
	public void setLoadCombination(LoadCombination loadCombination) {
		this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
	}

}
