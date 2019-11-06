package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Classe responsável pelo método que controla a média dos deslocamentos de um
 * grupo de nós da malha.
 * 
 * @author Alefe, Gabriel, Gabriela, Hugo, Pamela e Renata
 */
public class AverageDisplacementControlGroup2 extends IterativeStrategyAdapter implements IterativeStrategy, Serializable {

  private static final long serialVersionUID = 1L;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";

  private Step step;

  private double loadFactor;

  private double lambda;

  // Lista contendo os nós que serão usados para o cálculo da média
  /**
   * 
   */

  ArrayList<String> nodesControlList;

  /**
   * Constructor method.
   */
  public AverageDisplacementControlGroup2() {
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#setIterativeStrategy(java.util.HashMap)
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(DisplacementControl.LOAD_FACTOR);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[3];
    keys[0] = DisplacementControl.LOAD_FACTOR;

    return keys;
  }

  /**
   * Creates new Displacement Control with given attributes.
   * 
   * @param loadFactor the displacement adopted to the Displacement Control
   *          Strategy
   * @param nodeControl node label
   * @param directionControl direction
   */
  public AverageDisplacementControlGroup2(double loadFactor, String nodeControl, int directionControl) {
    this.loadFactor = loadFactor;

  }

  @Override

  public double getPredictor() {

 // Lista de nós que serão usados para o controle da média dos deslocamentos
    ArrayList<Node> controlNodes = this.getControlNodes();

    // Vetor uP
    IVector uP = this.step.getDxp();

    // Vetor que irá armazenar as componentes de Up dos nós desejados
    IVector selectedUp = new IVector(2 * controlNodes.size());

    // Buscar as compomentes dos nós desejados

    // 1) Encontrar as equações dos nós

    for (int i = 0; i < controlNodes.size(); i++) {

      Node auxNode = controlNodes.get(i);

      // Equações do nó corrente
      IntPointValues nodeEquations = (IntPointValues) auxNode.getNodeValues(Node.EQUATIONS);
      int equationX = nodeEquations.getIntPointValue(0);
      int equationY = nodeEquations.getIntPointValue(1);

      // Valores das componentes de Up, selecionadas pela equação do nó corrente
      double uPx = uP.getElement(equationX - 1);
      double uPy = uP.getElement(equationY - 1);

      // Armazena as componentes no vetor selectedUp
      selectedUp.setElement(2 * i, uPx);
      selectedUp.setElement(2 * i + 1, uPy);
    }

    // Média do vetor Up dos nós selecionados
    double averagefUp = selectedUp.getAverage();

    lambda = (loadFactor / averagefUp);

    return lambda;
  }

  /*
   * (non-Javadoc)
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#
   * getCorrector()
   */
  @Override

  public double getCorrector() throws Exception {
    
    // Lista de nós que serão usados para o controle da média dos deslocamentos
    ArrayList<Node> controlNodes = this.getControlNodes();
    
    // Vetores uP e uQ
    IVector uP = this.step.getDxp();
    IVector uQ = this.step.getDxq();

    // Vetores que irão armazenar as componentes de Up e Uq dos nós desejados
    IVector selectedUp = new IVector(2 * controlNodes.size());
    IVector selectedUq = new IVector(2 * controlNodes.size());

    // Buscar as compomentes dos nós desejados

    // 1) Encontrar as equações dos nós

    for (int i = 0; i < controlNodes.size(); i++) {
      Node auxNode = controlNodes.get(i);

      // Equações do nó corrente
      IntPointValues nodeEquations = (IntPointValues) auxNode.getNodeValues(Node.EQUATIONS);
      int equationX = nodeEquations.getIntPointValue(0);
      int equationY = nodeEquations.getIntPointValue(1);

      // Valores das componentes de Up, selecionadas pela equação do nó corrente
      double uPx = uP.getElement(equationX - 1);
      double uPy = uP.getElement(equationY - 1);

      // Armazena as componentes no vetor selectedUp
      selectedUp.setElement(2 * i, uPx);
      selectedUp.setElement(2 * i + 1, uPy);

      // Valores das componentes de Uq, selecionadas pela equação do nó corrente
      double uQx = uQ.getElement(equationX - 1);
      double uQy = uQ.getElement(equationY - 1);

      // Armazena as componentes no vetor selectedUq
      selectedUq.setElement(2 * i, uQx);
      selectedUq.setElement(2 * i + 1, uQy);
    }

    // Média do vetor Up dos nós selecionados
    double averageUp = selectedUp.norm();

    // Média do vetor Uq dos nós selecionados
    double averageUq = selectedUq.norm();

    // Mantido da classe Displacement Control
    double control = this.getLoadFactorControl();

    lambda = (-averageUq / averageUp);

    // Mantido da classe Displacement Control
    lambda = lambda * control;

    return lambda;
  }

  /**
   * Retorna a lista de nós que serão usados para o controle da média dos
   * deslocamentos, a partir da lista de labels lida no arquivo de entrada.
   * 
   * @return ArrayList<Node> 
   */
  public ArrayList<Node> getControlNodes() {

    ArrayList<Node> controlNodesList = new ArrayList<Node>();

    ArrayList<String> nodeLabels = this.getNodesControlList();
    for (int i = 0; i < nodeLabels.size(); i++) {
      String auxLabel = nodeLabels.get(i);

      controlNodesList.add(this.step.getAssembler().getModel().getNode(auxLabel));

    }

    return controlNodesList;
  }

  @Override

  public double getLoadFactor() {
    return loadFactor;
  }

  @Override

  public void setLoadFactor(double lf) {
    this.loadFactor = lf;
  }

  @Override

  public double getLambda() {
    return lambda;
  }

  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  @Override

  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override

  public Step getStep() {
    return step;
  }

  public ArrayList<String> getNodesControlList() {
    return nodesControlList;
  }

  public void setNodesControlList(ArrayList<String> nodesControlList) {
    this.nodesControlList = nodesControlList;
  }

}
