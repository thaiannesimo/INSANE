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
package br.ufmg.dees.insane.parser;

import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.ModeSuperposition;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;

/**
 * This class fill a PostpModel from a FemModel.
 * @author Samuel Silva Penna
 * @since 16/06/2006
 */
public class FemModelToPostpModel extends Observable implements Observer {

	private FemModel fem;
	private Solution solution;
	private OldStepPostp step;
	private int stepLabel;
	private ParserState parserState;
	private Combinable combinable;
	/**
	 * The Constructor method for this class.
	 * @param fem The fem model.
	 */
	public FemModelToPostpModel(FemModel fem) {
		this.fem = fem;
		this.step = new OldStepPostp();
	}

	/**
	 * The Constructor method for this class.
	 * @param fem The fem model.
	 * @param solution The solution.
	 */
	public FemModelToPostpModel(FemModel fem, Solution solution) {
		this.fem = fem;
		this.solution = solution;
		this.step = new OldStepPostp();
	}

	/**
	 * The method return a step of the postp model.
	 * @return The step.
	 * @throws Exception The exception
	 */
	public OldStepPostp getStepPostp() throws Exception {
		NodalFemToGeoPostpModel parserN = new NodalFemToGeoPostpModel(fem, this.solution, parserState);
		step.addGeoPostpModel(parserN.getGeoPostpModel());
		GaussFemlToGeoPostpModel parserG = new GaussFemlToGeoPostpModel(fem, parserState, combinable);
		step.addGeoPostpModel(parserG.getGeoPostpModel());
		setStepValues();
		return step;
	}

	/**
	 * The method set up the step values.
	 */
	public void setStepValues() {
		if (this.solution instanceof StaticEquilibriumPath) {
			StaticEquilibriumPath s = (StaticEquilibriumPath) this.solution;
			this.step.setLabel("" + stepLabel);
			this.step.putStepValue(OldStepPostp.getSolutionType(), s.getClass().getSimpleName());
			this.step.putStepValue("NumMaxSteps", new Double(s.getNumMaxSteps()));
			this.step.putStepValue("FinalLoadFactor", new Double(s.getStep().getLoadFactorTotal()));
			this.step.putStepValue("FinalLoadFactor", new Double(s.getStep().getLoadFactorTotal()));
		} else if (this.solution instanceof DynamicEquilibriumPath) {
			DynamicEquilibriumPath s = (DynamicEquilibriumPath) this.solution;
			this.step.setLabel("" + stepLabel);
			this.step.putStepValue(OldStepPostp.getSolutionType(), s.getClass().getSimpleName());
			this.step.putStepValue("Time", new Double(s.getCurrentStep() * s.getTimeStepLength()));
		} else if (this.solution instanceof SteadyState) {
			SteadyState s = (SteadyState) this.solution;
			this.step.putStepValue("SolutionType", s.getClass().getSimpleName());
			this.step.setLabel("" + stepLabel);
		} else if (this.solution instanceof ModalVibration) {
			ModalVibration s = (ModalVibration) this.solution;
			this.step.setLabel("" + stepLabel);
			this.step.putStepValue(OldStepPostp.getSolutionType(), s.getClass().getSimpleName());
			for (int i = 0; i < s.getNaturalFrequencies().getSize(); i++) {
				this.step.putStepValue("NaturalFrequency-" + (i + 1), s.getNaturalFrequencies().getElement(i));
			}
			this.step.putStepValue("NumModes", new Double(s.getNumberOfModes()));
		} else if (this.solution instanceof DynamicEquilibriumPath) {
			DynamicEquilibriumPath s = (DynamicEquilibriumPath) this.solution;
			this.step.setLabel("" + stepLabel);
			this.step.putStepValue(OldStepPostp.getSolutionType(), s.getClass().getSimpleName());
			this.step.putStepValue("Time", new Double(s.getCurrentStep() * s.getTimeStepLength()));
		}
		if (this.solution instanceof ModeSuperposition) {
			ModeSuperposition s = (ModeSuperposition) this.solution;
			this.step.putStepValue(OldStepPostp.getSolutionType(), s.getClass().getSimpleName());
			this.step.putStepValue("Normalized Time", new Double(s.getNaturalFrequencies().getElement(0) * s.getCurrentStep() * s.getTimeStepLength() / (2 * Math.PI)));
		}

	}

	// This class observe the femModel and is Observerd by parserHalfEdge
	/** {@inheritDoc} */
	
	public void update(Observable o, Object arg) {
		fem = (FemModel) o;
		step = new OldStepPostp();
		try {
			getStepPostp();
		} catch (Exception e) {
			// can't add throws exception at the update, because of
			// java.util.oObservable
			e.printStackTrace();
		}
		setChanged();
		hasChanged();
		notifyObservers();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void addObserver(Observer arg0) {
		super.addObserver(arg0);
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void deleteObserver(Observer arg0) {
		super.deleteObserver(arg0);
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void deleteObservers() {
		super.deleteObservers();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized boolean hasChanged() {
		return super.hasChanged();
	}

	/** {@inheritDoc} */
	@Override
	public void notifyObservers() {
		super.notifyObservers();
	}

	/**
	 * The method return the getFem.
	 * @return the fem
	 */
	public FemModel getFem() {
		return fem;
	}

	/**
	 * The method sets the FemModel.
	 * @param fem the fem to set
	 */
	public void setFem(FemModel fem) {
		this.fem = fem;
	}

	/**
	 * The method return the getSolution.
	 * @return the solution
	 */
	public Solution getSolution() {
		return solution;
	}

	/**
	 * The method sets the Solution.
	 * @param solution the solution to set
	 */
	public void setSolution(Solution solution) {
		this.solution = solution;
	}

	/**
	 * The method return the getStep.
	 * @return the step
	 */
	public OldStepPostp getStep() {
		return step;
	}

	/**
	 * The method sets the StepPostp.
	 * @param step the step to set
	 */
	public void setStep(OldStepPostp step) {
		this.step = step;
	}

	/**
	 * The method return the getStepLabel.
	 * @return the stepLabel
	 */
	public int getStepLabel() {
		return stepLabel;
	}

	/**
	 * The method sets the int.
	 * @param stepLabel the stepLabel to set
	 */
	public void setStepLabel(int stepLabel) {
		this.stepLabel = stepLabel;
	}

	/**
	 * The method return the parserState.
	 * @return the parserState.
	 */
	public ParserState getParserState() {
		return parserState;
	}

	/**
	 * Set the parserState to parserState.
	 * @param parserState the parserState to set
	 */
	public void setParserState(ParserState parserState) {
		this.parserState = parserState;
	}

	/**
	 * @return the combinable
	 */
	public Combinable getCombinable() {
		return combinable;
	}

	/**
	 * @param combinable the combinable to set
	 */
	public void setCombinable(Combinable combinable) {
		this.combinable = combinable;
	}

} // end of this class
