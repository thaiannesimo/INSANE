package simulationManagerMessages;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public class SolutionOutputMessage {
  
  private Model model;
  private Solution solution;
  private LoadCombination loadCombination;
  
  public SolutionOutputMessage(Model m, Solution s, LoadCombination lc) {
    this.model = m;
    this.solution = s;
    this.loadCombination = lc;
  }

  public Model getCurrentModel() {
    return model;
  }

  public Solution getCurrentSolution() {
    return solution;
  }

  public LoadCombination getCurrentLoadCombination() {
    return loadCombination;
  }
  
  //Can further include the label of the Combination and other important information.
  
  

}
