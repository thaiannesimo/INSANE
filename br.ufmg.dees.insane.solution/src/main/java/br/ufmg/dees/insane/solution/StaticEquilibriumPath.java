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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;
import java.util.HashMap;

/**
 * A class defining a Static Equilibrium Path.
 * 
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca
 * @since March 2005, last modified October 2007
 */
public class StaticEquilibriumPath extends EquilibriumPath {

  private static final long serialVersionUID = 1L;
  protected Step step;
  protected IterativeStrategy[] iterativeStrategy;
  protected LoadCombination loadCombination;
  
  /** Temporary. For timing tests. */
  private boolean print = true;
  private long firstStartingTime;

  public static final String STEP = "STEP";
  public static final String NUM_MAX_STEPS = "NUM_MAX_STEPS";
  public static final String NUM_MAX_ITERATIONS = "NUM_MAX_ITERATIONS";
  public static final String TOLERANCE = "TOLERANCE";
  public static final String CONVERGENCE_TYPE = "CONVERGENCE_TYPE";
  public static final String ITERATIVE_STRATEGY = "ITERATIVE_STRATEGY";

  /**
   * The constructor of this class.
   */
  public StaticEquilibriumPath() {

  }

  /**
   * Initializes the solution from a map.
   * 
   * @param map map
   */
  public void setStaticEquilibriumPath(HashMap<String, Object> map) {
    this.step = (Step) map.get(StaticEquilibriumPath.STEP);
    this.setNumMaxSteps((Integer) map.get(StaticEquilibriumPath.NUM_MAX_STEPS));
    this.setNumMaxIterations((Integer) map.get(StaticEquilibriumPath.NUM_MAX_ITERATIONS));
    this.setTolerance((Double) map.get(StaticEquilibriumPath.TOLERANCE));
    this.step.setConvType((Byte) map.get(StaticEquilibriumPath.CONVERGENCE_TYPE));
    this.setIterativeStrategy((IterativeStrategy[]) map.get(StaticEquilibriumPath.ITERATIVE_STRATEGY));
  }

  /**
   * Returns keys.
   * 
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[4];
    keys[0] = StaticEquilibriumPath.NUM_MAX_STEPS;
    keys[1] = StaticEquilibriumPath.NUM_MAX_ITERATIONS;
    keys[2] = StaticEquilibriumPath.TOLERANCE;
    keys[3] = StaticEquilibriumPath.CONVERGENCE_TYPE;

    return keys;
  }

  @Override
  public void execute() throws Exception {
    int cont = 0;
    

    startFirstTimer();
    
    step.addObserver(this);
    step.setIterativeStrategy(iterativeStrategy[cont]);
    step.setSolverType(this.getSolverType());

    System.out.println("Solving for Load Combination " + loadCombination.getLabel());

    // Persisting initial conditions
    step.getAssembler().setXp();
    this.setCurrentStep(0);
    step.setLabel(this.getCurrentStep());
    step.update();
    step.getAssembler().update();
    this.setCurrentStep(1);

    step.getAssembler().addLoading(loadCombination);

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
      
      System.out.println("\n*** Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());

//      if (this.getCurrentStep() == 55 || this.getCurrentStep() == 56) {
//        System.in.read();
//      }
      
      iterativeStrategy[cont].setStep(step);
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
      endPartialTimer(" Cumul. solution time ");
    } while (this.getCurrentStep() <= this.getNumMaxSteps());
    
    endFirstTimer("\n Total solution time ");

  }

  /**
   * Returns iterative strategy array.
   * 
   * @return iterative strategy array
   */
  public IterativeStrategy[] getIterativeStrategy() {
    return iterativeStrategy;
  }

  /**
   * Sets iterative strategy array.
   * 
   * @param itestr the iterative strategy array.
   */
  public void setIterativeStrategy(IterativeStrategy[] itestr) {
    iterativeStrategy = itestr;
  }

  /**
   * Sets the maximum number of iterations.
   * 
   * @param nmi the maximum number of iterations
   */
  public void setNumMaxIterations(int nmi) {
    this.step.setNumMaxIterations(nmi);
  }

  /**
   * Sets tolerance.
   * 
   * @param tol the tolerance to set
   */
  public void setTolerance(double tol) {
    this.step.setTolerance(tol);
  }

  /**
   * Returns the step.
   * 
   * @return the step
   */
  public Step getStep() {
    return step;
  }

  /**
   * Sets the step.
   * 
   * @param sp the step to set
   */
  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override
  public Assembler getAssembler() {
    return this.step.getAssembler();
  }

  @Override
  public void setAssembler(Assembler assembler) {
    this.step.setAssembler(assembler);
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
    this.loadCombination = loadCombination;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof Axisymmetric || am instanceof Beam || am instanceof Grid || am instanceof Line1D || am instanceof Line2D
        || am instanceof Line3D || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof Solid || am instanceof SpaceFrame
        || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame) {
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
  
  public void startFirstTimer() {
    firstStartingTime = System.currentTimeMillis();
  }

  public void endFirstTimer(String s) {
    long end = System.currentTimeMillis();
    float seconds = (end - firstStartingTime) / 1000F;
    float minutes = (end - firstStartingTime) / 60000F;
    float hours = (end - firstStartingTime) / 3600000F;
    if (print) {
      //System.out.print(s + " [" + Float.toString(seconds) + " seconds]\n\n");
      //System.out.print(s + " [" + Float.toString(seconds) + " seconds = " + Float.toString(seconds / 60F) + " minutes]\n\n");
      //System.out.print(s + " [" + String.valueOf(seconds) + " seconds = " + String.valueOf(seconds / 60F) + " minutes]\n\n");
      System.out.print(s + " [" + String.valueOf(seconds) + " seconds = " + String.valueOf(minutes) + " min. = " + String.valueOf(hours) + " h]\n\n");
      System.out.flush();
    }
  }
  
  public void endPartialTimer(String s) {
    long end = System.currentTimeMillis();
//    float seconds = (end - firstStartingTime) / 1000F;
//    float minutes = (end - firstStartingTime) / 60000F;
//    float hours = (end - firstStartingTime) / 3600000F;
    String seconds = String.format("%.2f", (end - firstStartingTime) / 1000F);
    String minutes = String.format("%.2f", (end - firstStartingTime) / 60000F);
    String hours = String.format("%.2f", (end - firstStartingTime) / 3600000F);
    if (print) {
//      System.out.print(s + " [" + String.valueOf(seconds) + " seconds = " + String.valueOf(minutes) + " min. = " + String.valueOf(hours) + " h]\n\n");
      System.out.print(s + " [" + seconds + " seconds = " + minutes + " min. = " + hours + " h]\n");
      System.out.flush();
    }
  }
  
}