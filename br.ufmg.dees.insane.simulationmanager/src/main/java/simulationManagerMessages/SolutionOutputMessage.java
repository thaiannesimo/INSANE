package simulationManagerMessages;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public class SolutionOutputMessage {
    
  private Model model;
  private Solution solution;
  private LoadCombination loadCombination;
  private String outputFileIdentifier;
  private boolean isMicroscaleModel;
  
  /**
   * Default constructor. The file type is informed by the Solution class.
   * @param m The model the was solved
   * @param s The solution class employed
   * @param lc The corresponding Load Combination
   */
  public SolutionOutputMessage(Model m, Solution s, LoadCombination lc) {
    this.model = m;
    this.solution = s;
    this.loadCombination = lc;
    outputFileIdentifier = solution.getOutputFileIdentifier();    
  }
  
  /**
   * Custom constructor. The output file type is informed by the Simulation Manager
   * @param m The model the was solved
   * @param s The solution class employed
   * @param lc The corresponding Load Combination
   * @param outFileId A String to represent the file identifier
   */
  public SolutionOutputMessage(Model m, Solution s, LoadCombination lc, String outFileId) {
    this.model = m;
    this.solution = s;
    this.loadCombination = lc;
    this.outputFileIdentifier = outFileId;    
  }
  
  /**
   * Custom constructor. The output file type is informed by the Simulation Manager
   * @param m The model the was solved
   * @param isMicroscaleModel Identifies if is writing microscale results
   */
  public SolutionOutputMessage(Model m, boolean isMicroscaleModel) {
    this.model = m;
    this.isMicroscaleModel = isMicroscaleModel;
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
  
  public String getOutputFileTypeString() {
    return outputFileIdentifier;
  }
  
  public void setOutputFileTypeString(String customFileTypeIdentifier) {
    this.outputFileIdentifier = customFileTypeIdentifier;
  }

  public boolean isMicroscaleModel() {
    return isMicroscaleModel;
  }

  public void setMicroscaleModel(boolean isMicroscaleModel) {
    this.isMicroscaleModel = isMicroscaleModel;
  }

  //Can further include the label of the Combination and other important information.
  
  

}
