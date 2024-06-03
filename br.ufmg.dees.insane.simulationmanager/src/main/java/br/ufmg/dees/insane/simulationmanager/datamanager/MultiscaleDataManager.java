package br.ufmg.dees.insane.simulationmanager.datamanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.HashMap;

public class MultiscaleDataManager extends SinglePhysicsDataManager {
  
  public void setMicroscaleModel(String key, Model model) {
    this.models.put(key, model);
  }
  
  public Model getMicroscaleModel(String key) {
    return models.get(key);
  }
  
  public void setMicroscaleAssembler(String key, Assembler assembler) {
    this.assemblers.put(key, assembler);
  }
  
  public Assembler getMicroscaleAssembler(String key) {
    return assemblers.get(key);
  }
  
  public int getNumberOfMicroscaleModels() {
    return models.size()-1;
  }

}
