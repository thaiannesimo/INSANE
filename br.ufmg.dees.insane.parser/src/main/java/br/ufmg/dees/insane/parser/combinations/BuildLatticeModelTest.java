package br.ufmg.dees.insane.parser.combinations;

//import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
//import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
//import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
//import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
//import br.ufmg.dees.insane.materialmedia.material.Material;
//import br.ufmg.dees.insane.model.Model;
//import br.ufmg.dees.insane.model.femmodel.element.Element;
//import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
//import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
//import br.ufmg.dees.insane.model.femmodel.node.Node;
//import br.ufmg.dees.insane.model.femmodel.shape.LinearCubic1DCart;
//import br.ufmg.dees.insane.model.mesostructuremodel.setuper.LatticeModelTreatTypeSetuperTest;
//import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
//import br.ufmg.dees.insane.persistence.PersistenceAsXml;
//import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
//import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
//
//import java.util.ArrayList;
//import java.util.HashMap;

public class BuildLatticeModelTest {

//  public static LatticeModelTreatTypeSetuperTest lmtt = new LatticeModelTreatTypeSetuperTest();
//
//  public static void fillModel(LatticeModelTreatTypeSetuperTest lmtt) {
//    // lmtt.testMesh();
//    lmtt.testHalfEdge();
//    FramedStaticLinearAnalysis fsla = new FramedStaticLinearAnalysis();
//    fsla.buildFemModel(lmtt.getHeds());
//    System.out.println(fsla.toString());
//
//  }
//
//  /**
//   * Main to call the Test.
//   * 
//   * @param args String
//   */
//  public static void main(String[] args) {
//
//    lmtt.testMesh();
//
//    // Global local data manager
//    Model model = lmtt.fillModel();
//    // Model model = lmtt.fillModelfromInput();
//    /*
//     * Creating a parser (Combinable) to translate the heds to model - and
//     * setting some of its attributes in order to be able to use the
//     * buildFemModel() method. "Probabily, this attributes won't be needed" - HM
//     */
//    // New Combinable
//    Combinable frameStatic = new FramedStaticLinearAnalysis(model.getGlobalAnalysisModel().getLabel());
//    frameStatic.setConstitutiveModelLabel(PlaneStaticAnalysis.LINEAR_ANALYSIS);
//    // Material
//    HashMap<String, Material> matMap = new HashMap<String, Material>();
//    matMap.put(model.getMaterialsList().get(0).getLabel(), model.getMaterialsList().get(0));
//    frameStatic.setMaterialsMap(matMap);
//    // Degeneration
//    HashMap<String, Degeneration> degMap = new HashMap<String, Degeneration>();
//    degMap.put(model.getDegenerationsList().get(0).getOriginalLabel(), model.getDegenerationsList().get(0));
//    frameStatic.setDegenerationsMap(degMap);
//
//    // Parsing the mesh to Insane Model object (attention: the output model is
//    // incomplete)
//    model = frameStatic.buildFemModel(lmtt.getHeds());
//    PersistenceAsXml persistence = new PersistenceAsXml();
//    persistence.fillFileFromModelInputData();
//    // persistence.update(o, arg);
//    // Printing the local problem mesh
//    for (Element element : model.getElementsList()) {
//      System.out.println(element.getLabel());
//      for (ElementNode node : element.getIncidence()) {
//        System.out.println("(" + node.getLabel() + "): " + node.getX() + "; " + node.getY() + "; " + node.getZ());
//      }
//    }
//  }
//  
//  public Model translateMeshToModel(HalfEdgeDataStructure mesh, Model numericalModel, ModelDataManager dataManager) {

//
//    }
//    System.out.println(" Modelo com " + numericalModel.getNumberOfElements() + " elementos");
//    System.out.println(" Lista de nos" + numericalModel.getNumberOfNodes() + " nós");
//    for (int j = 0; j < numericalModel.getNodesList().size(); j++) {
//      System.out.println(" " + numericalModel.getNodesList().get(j).getCoords()[0] + " , " + " "
//          + numericalModel.getNodesList().get(j).getCoords()[1] + " "
//          + numericalModel.getNodesList().get(j).getCoords()[2] + " ;");
//
//    }
//    System.out.println("elements=[ ");
//    for (int j = 0; j < numericalModel.getElementsList().size(); j++) {
//      System.out.println("" + numericalModel.getElementsList().get(j).getIncidence().get(0).getX() + " ,"
//          + numericalModel.getElementsList().get(j).getIncidence().get(0).getY() + ", "
//          + +numericalModel.getElementsList().get(j).getIncidence().get(0).getX() + " ,"
//          + numericalModel.getElementsList().get(j).getIncidence().get(0).getZ() + ", "
//          + +numericalModel.getElementsList().get(j).getIncidence().get(1).getX() + ",  "
//          + numericalModel.getElementsList().get(j).getIncidence().get(1).getY() + " , "
//          + +numericalModel.getElementsList().get(j).getIncidence().get(0).getX() + " ,"
//          + numericalModel.getElementsList().get(j).getIncidence().get(1).getZ() + " ;");
//
//    }
//    System.out.println("]; ");
//    return numericalModel;
//  }
}
