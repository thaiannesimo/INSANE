package br.ufmg.dees.insane.simulationmanager.datamanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.HashMap;

public class MultiscaleDataManager extends SinglePhysicsDataManager {
  
  private HashMap<String, ArrayList<Node>> boundaryNodes;
  private HashMap<String, IPoint3d> modelCenter;
  
  public MultiscaleDataManager() {
    boundaryNodes = new HashMap<String, ArrayList<Node>>();
    modelCenter = new HashMap<String, IPoint3d>();
  }
  
  public void setModelCenter(String key, IPoint3d center) {
    this.modelCenter.put(key, center);
  }
  
  public IPoint3d getModelCenter(String key){
    return this.modelCenter.get(key);
  }
  
  public void setBoundaryNodes(String key, ArrayList<Node> boundaryNodes) {
    this.boundaryNodes.put(key, boundaryNodes);
  }
  
  public ArrayList<Node> getBoundaryNodes(String key){
    return this.boundaryNodes.get(key);
  }
  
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
