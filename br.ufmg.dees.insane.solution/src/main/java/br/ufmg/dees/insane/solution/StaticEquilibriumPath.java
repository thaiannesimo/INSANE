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
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.MaxDisplacementControl;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.ArrayList;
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

  public static final String STEP = "STEP";
  public static final String NUM_MAX_STEPS = "NUM_MAX_STEPS";
  public static final String NUM_MAX_ITERATIONS = "NUM_MAX_ITERATIONS";
  public static final String TOLERANCE = "TOLERANCE";
  public static final String CONVERGENCE_TYPE = "CONVERGENCE_TYPE";
  public static final String ITERATIVE_STRATEGY = "ITERATIVE_STRATEGY";

  private IVector lastXu;

  private boolean changeNodeControl = false;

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
    ArrayList<Double> lambda = new ArrayList<Double>();
    ArrayList<Double> dx = new ArrayList<Double>();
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

      double norm = step.getAssembler().getXu().getAverage();
      System.out.println("Step " + this.getCurrentStep() + " " + norm);

      // ---------------------- COMEÇO QUESTÃO 1 (GRUPO 1)
      // ------------------------------------

      // Chave que foi criada no arquivo de entrada para disparar a execução do
      // código:
      
      if (this.changeNodeControl == true) {

        // Variáveis (a serem determinadas) que armazenarão o nó e a direção de
        // controle para o passo seguinte
        Node nodeControl = null;
        int directionControl = 0;

        // Vetor de deslocamentos obtido ao final do passo corrente
        IVector currentXu = step.getAssembler().getXu();

        // DETERMINAÇÃO DO NOVO NÓ DE CONTROLE, A PARTIR DO SEGUNDO PASSO
        if (this.getCurrentStep() > 1) {

          // Para a determinação do passo 2, preciso criar o vetor lastXu (um
          // vetor de zeros, a ser usado para computar)
          // a diferença relativa
          if (this.getCurrentStep() == 2) {
            this.lastXu = new IVector(step.getAssembler().getSizeOfXu());
          }

          // Lista que armazenará as diferenças relativas entre as componentes
          // de
          // deslocamento
          ArrayList<Double> relativeDifferencesList = new ArrayList<Double>();

          double currentStepDisp = 0.0;
          double lastStepDisp = 0.0;

          // Percorre o vetor xU do passo corrente
          for (int i = 0; i < currentXu.getSize(); i++) {

            currentStepDisp = currentXu.getElement(i);
            lastStepDisp = this.lastXu.getElement(i);

            // Diferença absoluta entre componentes do vetor Xu do passo
            // corrente
            // e do passo anterior
            double difference = currentStepDisp - lastStepDisp;
            double relativeDifference = Math.abs(difference / lastStepDisp);
            relativeDifferencesList.add(relativeDifference);
          }

          // Encontra a maior diferença relativa, considerando uma tolerância
          // para não tomar um nó cujo deslocamento é próximo de zero

          int a = 0;
          for (int j = 0; j < relativeDifferencesList.size(); j++) {
            if (relativeDifferencesList.get(j) > relativeDifferencesList.get(a) && currentXu.getElement(j) > 1E-9) {

              a = j;

            }
          }

          // Corrige o sinal do load factor caso este seja incoerente com a
          // variação de deslocamento sofrida
          DisplacementControl dispControl = (DisplacementControl) step.getIterativeStrategy();
          double finalDifference = currentXu.getElement(a) - this.lastXu.getElement(a);
          if (finalDifference > 0) {
            if (dispControl.getLoadFactor() < 0) {
              dispControl.setLoadFactor(dispControl.getLoadFactor() * -1);

            }
          } else if (finalDifference < 0) {
            if (dispControl.getLoadFactor() > 0) {
              dispControl.setLoadFactor(dispControl.getLoadFactor() * -1);

            }
          }

          // Encontrar o nó correspondente ao maior deslocamento relativo
          // encontrado: Nó que possui uma das equações igual a (a+1)

          // Percorre a lista de nós do modelo
          ArrayList<Node> nodesList = step.getAssembler().getModel().getNodesList();
          for (int b = 0; b < nodesList.size(); b++) {

            Node auxNode = nodesList.get(b);
            // Equações do nó corrente
            IntPointValues nodeEquations = (IntPointValues) auxNode.getNodeValues(Node.EQUATIONS);
            int equationX = nodeEquations.getIntPointValue(0);
            int equationY = nodeEquations.getIntPointValue(1);

            // Encontra a equação e determina o nó de controle
            if (equationX == (a + 1)) {
              nodeControl = auxNode;
              directionControl = 1;
              break;
            } else if (equationY == (a + 1)) {
              nodeControl = auxNode;
              directionControl = 2;
              break;
            }

          }

          // Chama a classe Displacement control e altera os objetos relativos
          // ao
          // nó e à direção de controle
          DisplacementControl displacementControl = (DisplacementControl) step.getIterativeStrategy();
          displacementControl.setNodeControl(nodeControl.getLabel());
          displacementControl.setDirectionControl(directionControl);
        }

        // Atualiza a variável lastXu, para ser usada no próximo passo da
        // análise
        this.lastXu = step.getAssembler().getXu();

      }
      // ---------------------- FIM QUESTÃO 1 (GRUPO 1)
      // ------------------------------------
      
      // Questão 1 - Grupo 2 
      IVector xu = step.getAssembler().getXu();
      if (iterativeStrategy[cont] instanceof MaxDisplacementControl) {
        ((MaxDisplacementControl) iterativeStrategy[cont]).setLastDisp(xu);
        if ((this.getCurrentStep() - 1) == 1) {
          ((MaxDisplacementControl) iterativeStrategy[cont]).setPenDisp(new IVector(xu.getSize()));
        }
        
      }
      
      
    } while (this.getCurrentStep() <= this.getNumMaxSteps());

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

  public IVector getLastXu() {
    return lastXu;
  }

  public void setLastXu(IVector lastXu) {
    this.lastXu = lastXu;
  }

  public boolean isChangeNodeControl() {
    return changeNodeControl;
  }

  public void setChangeNodeControl(boolean changeNodeControl) {
    this.changeNodeControl = changeNodeControl;
  }

}