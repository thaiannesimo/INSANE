package br.ufmg.dees.insane.simulationmanager.datamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.HashMap;

public class MultiscaleDataManager extends SinglePhysicsDataManager {
  
  public void setMicroscaleModel(String key, Model model) {
    this.models.put(key, model);
  }
  
  public Model getMicroscaleModel(String key) {
    return models.get(key);
  }

}
