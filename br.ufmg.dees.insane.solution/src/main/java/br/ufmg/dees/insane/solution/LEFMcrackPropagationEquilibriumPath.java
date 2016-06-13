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

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.analysisModel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.solution.step.LEFMcrackPropagationStep;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.solution.J_integral.stressMethod;
import br.ufmg.dees.insane.solution.parser.femParser;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Linear Solver for LEFM crack propagation process.
 * It's based on StaticEquilibriumPath class.
 * @author Mohammad Malekan, Samuel Penna, Felicio Barros, Roque Pitangueira
 * @since June 2016
 */
public class LEFMcrackPropagationEquilibriumPath extends StaticEquilibriumPath {

	private static final long serialVersionUID = 1L;
	private Step step;
	private LoadCombination loadCombination;
	private femParser femParser;
	private stressMethod stressMethod;

	public static final String STEP = "STEP";
	public static final String NUM_MAX_STEPS = "NUM_MAX_STEPS";

	/**
	 * The constructor of this class.
	 */
	public LEFMcrackPropagationEquilibriumPath() {

	}

	/**
	 * Initializes the solution from a map.
	 * @param map map
	 */
	public void setStaticEquilibriumPath(HashMap<String, Object> map) {
		this.step = (Step) map.get(StaticEquilibriumPath.STEP);
		this.setNumMaxSteps((Integer) map.get(StaticEquilibriumPath.NUM_MAX_STEPS));
	}

	/**
	 * @return keys
	 */
	public String[] getKeys() {
		String[] keys = new String[1];
		keys[0] = StaticEquilibriumPath.NUM_MAX_STEPS;

		return keys;
	}

	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		step.addObserver(this);

		System.out.println("Solving for Load Combination " + loadCombination.getLabel());

		// Persisting initial conditions
		step.getAssembler().setXp();
		this.setCurrentStep(0);
		step.setLabel(this.getCurrentStep());
		step.update();
		step.getAssembler().update();
		this.setCurrentStep(1);

		step.getAssembler().addLoading(loadCombination);
		((LEFMcrackPropagationStep) step).setLoadCombination(loadCombination);
		femParser.setModel((FemModel) step.getAssembler().getModel());
		((LEFMcrackPropagationStep) step).setFemPars(femParser);
		stressMethod.setModel((FemModel) step.getAssembler().getModel());		
		((LEFMcrackPropagationStep) step).setStressMethod(stressMethod);
		
		
		this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
		this.step.setConstantLoad(this.getAssembler().setConstantLoad());

		do {
			if (step.getAssembler() instanceof XFemAssembler) {
				this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
				this.step.setConstantLoad(this.getAssembler().setConstantLoad());
			} else if (step.getAssembler() instanceof GFemAssembler) {
				if (((GFemModel) step.getAssembler().getModel()).isWithCrackPropagation()) {
					this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
					this.step.setConstantLoad(this.getAssembler().setConstantLoad());					
				}
			}
			
			System.out.println("\n Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());
			
			step.setLabel(this.getCurrentStep());
			step.execute();
			step.getAssembler().setIterationEnd();
			if (!(step.getConvergence())) {
				break;
			} else {
				LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
				step.getAssembler().addLoading(lcomb);
				step.getAssembler().update();
				this.setCurrentStep(this.getCurrentStep() + 1);
			}
		} while (this.getCurrentStep() <= this.getNumMaxSteps());
	}

	/**
	 * Sets the maximum number of iterations.
	 * @param nmi the maximum number of iterations
	 */
	public void setNumMaxIterations(int nmi) {
		this.step.setNumMaxIterations(nmi);
	}

	/**
	 * Sets tolerance.
	 * @param tol the tolerance to set
	 */
	public void setTolerance(double tol) {
		this.step.setTolerance(tol);
	}

	/**
	 * Returns the step.
	 * @return the step
	 */
	public Step getStep() {
		return step;
	}

	/**
	 * Sets the step.
	 * @param sp the step to set
	 */
	public void setStep(Step sp) {
		this.step = sp;
	}
	
	/**
	 * Returns the femParser.
	 * @return the femParser
	 */
	public femParser getFemParser() {
		return femParser;
	}

	/**
	 * Sets the femParser.
	 * @param femPars the femParser to set
	 */
	public void setFemParser(femParser femPars) {
		this.femParser = femPars;
	}

	/** {@inheritDoc} */
	@Override
	public Assembler getAssembler() {
		return this.step.getAssembler();
	}

	/** {@inheritDoc} */
	@Override
	public void setAssembler(Assembler assembler) {
		this.step.setAssembler(assembler);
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
		this.loadCombination = loadCombination;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof Axisymmetric || am instanceof Beam || am instanceof Grid || am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame) {
			return true;
		}
		return false;
	}

	@Override
	public ValueCombination getRestraintCombination() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setRestraintCombination(ValueCombination rc) {
		// TODO Auto-generated method stub
		
	}

}