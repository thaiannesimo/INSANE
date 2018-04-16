package br.ufmg.dees.insane.parser;

import java.util.HashMap;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManagerTest2;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * Builds a local model from a global one.
 * 
 * @author Gabriela e Humberto
 *
 */
public class BuildFemModelTest {
  
  public static void main(String[] args) {
    // Global local data manager
    GlobalLocalDataManager gldm = new GlobalLocalDataManager();
    Model global = GlobalLocalDataManagerTest2.fillGlobalModel();

    // Setting global model and local attributes
    gldm.setGlobalModel(global);
    gldm.setLocalCenterPoint(new IPoint3d(-9, -9, 0));
    gldm.setHeigth(3.0);
    gldm.setWidth(3.0);
    gldm.setDivisions(2);
    
    // Building refined local mesh
    HalfEdgeDataStructure localTFMheds = gldm.getLocalModelTFMHeds();  
    
    /* Creating a parser (Combinable) to translate the heds to model - and setting some of its attributes
     * in order to be able to use the buildFemModel() method. "Probabily, this attributes won't be needed" - HM 
     */
    // New Combinable
    Combinable planeStatic = new PlaneStaticAnalysis(global.getGlobalAnalysisModel().getLabel());
    planeStatic.setConstitutiveModelLabel(PlaneStaticAnalysis.LINEAR_ANALYSIS);
    // Material
    HashMap<String, Material> matMap = new HashMap<String, Material>();
    matMap.put(global.getMaterialsList().get(0).getLabel(), global.getMaterialsList().get(0));
    planeStatic.setMaterialsMap(matMap);
    //Degeneration
    HashMap<String, Degeneration> degMap = new HashMap<String, Degeneration>();
    degMap.put(global.getDegenerationsList().get(0).getOriginalLabel(), global.getDegenerationsList().get(0));
    planeStatic.setDegenerationsMap(degMap);
  
    // Parsing the mesh to Insane Model object (attention: the output model is incomplete)
    Model local = planeStatic.buildFemModel(localTFMheds);
    
    // Printing the local problem mesh
    for(Element element : local.getElementsList()) {
      System.out.println(element.getLabel());
      for (ElementNode node : element.getIncidence()) {
        System.out.println("(" + node.getLabel() + "): " + node.getX() + "; " + node.getY() + "; " + node.getZ());
      }
    }
  }
  
} // end class
