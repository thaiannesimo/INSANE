package br.ufmg.dees.insane.parser.combinations;

import java.util.HashMap;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.model.mesostructuremodel.LatticeModelTreatTypeSetuperTest;
import br.ufmg.dees.insane.model.mesostructuremodel.ParticleDataManagerTest;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManagerTest2;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
public class BuildLatticeModelTest {

  
  public static LatticeModelTreatTypeSetuperTest lmtt = new LatticeModelTreatTypeSetuperTest();

  public static void fillModel (LatticeModelTreatTypeSetuperTest lmtt) {
    //lmtt.testMesh();
    lmtt.testHalfEdge();
    FramedStaticLinearAnalysis fsla = new FramedStaticLinearAnalysis();
   fsla.buildFemModel(lmtt.getHeds());
   System.out.println( fsla.toString());
  
  }
  /**
   * Main to call the Test.
   * 
   * @param args String
   */
  public static void main(String[] args) {
    
    lmtt.testMesh();
    // Global local data manager
   // Model model = lmtt.fillModel();
   Model model = lmtt.fillModelfromInput();
    /*
     * Creating a parser (Combinable) to translate the heds to model - and setting
     * some of its attributes in order to be able to use the buildFemModel() method.
     * "Probabily, this attributes won't be needed" - HM
     */
    // New Combinable
    Combinable frameStatic = new FramedStaticLinearAnalysis(model.getGlobalAnalysisModel().getLabel());
    frameStatic.setConstitutiveModelLabel(PlaneStaticAnalysis.LINEAR_ANALYSIS);
    // Material
    HashMap<String, Material> matMap = new HashMap<String, Material>();
    matMap.put(model.getMaterialsList().get(0).getLabel(), model.getMaterialsList().get(0));
    frameStatic.setMaterialsMap(matMap);
    // Degeneration
    HashMap<String, Degeneration> degMap = new HashMap<String, Degeneration>();
    degMap.put(model.getDegenerationsList().get(0).getOriginalLabel(), model.getDegenerationsList().get(0));
    frameStatic.setDegenerationsMap(degMap);

 // Parsing the mesh to Insane Model object (attention: the output model is
    // incomplete)
    model = frameStatic.buildFemModel(lmtt.getHeds());
    PersistenceAsXml persistence = new PersistenceAsXml();
    persistence.fillFileFromModelInputData();
  //  persistence.update(o, arg);
    // Printing the local problem mesh
    for (Element element : model.getElementsList()) {
      System.out.println(element.getLabel());
      for (ElementNode node : element.getIncidence()) {
        System.out.println("(" + node.getLabel() + "): " + node.getX() + "; " + node.getY() + "; " + node.getZ());
      }
    }
  }
}
