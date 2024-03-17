package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.HashMap;
import java.util.stream.Collectors;

public class MultiscaleDataManager extends ModelDataManager {
  
  private HashMap<String,Model> microscaleModels;

  public MultiscaleDataManager () {
    microscaleModels = new HashMap<String,Model>();
  }
  
  @Override
  public void init() {
    for(String key : microscaleModels.keySet()) {
      Model model = getMicroscaleModel(key);
      for(Node node : model.getNodesList()) {
        DoublePointValues dpv = new DoublePointValues();
        dpv.addPointValue(0.0);
        dpv.addPointValue(0.0);
        node.setNodeValues(Node.DUAL_VARIABLE, dpv);
      }
    }
    
  }
  
  public void setMicroscaleModel(String key, Model model) {
    microscaleModels.put(key, model);
  }
  
  public Model getMicroscaleModel(String key) {
    return microscaleModels.get(key);
  }

}
