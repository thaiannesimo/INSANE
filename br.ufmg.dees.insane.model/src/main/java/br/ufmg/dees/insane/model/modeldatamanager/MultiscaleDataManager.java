package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;

import java.util.HashMap;

public class MultiscaleDataManager extends ModelDataManager {
  
  private HashMap<String,Model> microscaleModels;

  @Override
  public void init() {
    microscaleModels = new HashMap<String,Model>();
    
  }
  
  public void setMicroscaleModel(String key, Model model) {
    microscaleModels.put(key, model);
  }
  
  public Model getMicroscaleModel(String key) {
    return microscaleModels.get(key);
  }

}
