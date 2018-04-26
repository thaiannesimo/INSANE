package br.ufmg.dees.insane.solution.globallocal;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManagerTest2;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalProblemSetuperGFem;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * This class test some methods of the GlobalLocalDataManager, LocalGfemSetuper e GlobalGfemSetuper.
 * 
 * <p>The two models used are filled in the class GlobalLocalDataManagerTest2. Each test method has
 * the same name of the original method, with the prefix test-. A main method is used to run the
 * test class as a java application.
 * 
 * 
 * @author Gabriela Fonseca
 *
 */
public class SetuperTest {

  // # TEST CLASS ATTRIBUTES #

  /** GlobalSetuperGfem. */
  GlobalProblemSetuperGFem globalSetuperGfem = new GlobalProblemSetuperGFem();

  /** LocalSetuperGfem. */
  LocalSetuperGfem localSetuperGfem = new LocalSetuperGfem();

  /** GlobalLocalDataManager. */
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();

  /** GlobalLocalDataManagerTest2 - classe com modelos preenchidos manualmente. */
  GlobalLocalDataManagerTest2 gldmTest2 = new GlobalLocalDataManagerTest2();

  /** Ponto que centraliza o modelo local. */
  IPoint3d localCenterPoint = new IPoint3d(0, 10, 0);

  /** Altura do polígono do modelo local. */
  double heigth = 5.0;

  /** Largura do polígono do modelo local. */
  double width = 5.0;

  /**
   * Número de divisões de cada aresta dos elementos globais que irão formar o modelo local.
   */
  int divisions = 2;

  /** BoundaryInformationNumber. */
  int boundaryInformationNumber = 5;

  // # END TEST CLASS ATTRIBUTES #

  // # MAIN TO CALL THE TESTS #
  /**
   * Main method to run the tests.
   * 
   * <p>ATTENTION! Take a look at each method to see what they're doing.
   * 
   * <p>*NOTE 1*: If you change the models, take a look at each test method and see if they are
   * checking what needs to be checked.
   * 
   * <p>etc.
   * 
   * @param args string
   */
  public static void main(String[] args) {
    SetuperTest setuperTest = new SetuperTest();

    setuperTest.setUp();

    setuperTest.testGetGlobalElementsForLocalModel();

    setuperTest.testGetGlobalEnrichedNodes();

    setuperTest.testSetBoundaryInformation();

    setuperTest.testGetLocalModelTfmHeds();

    setuperTest.testSetLocalElementsStage1();

    setuperTest.testSetLocalElementsStage2();

    setuperTest.testSetLocalElementsStage3();

    setuperTest.testCreateGlDofs();

    // setuperTest.testEraseGfemGlobalDofs();
    
    setuperTest.testLocalProblemParser();

  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void setUp() {

    localSetuperGfem.setLocalCenterPoint(this.localCenterPoint);
    localSetuperGfem.setHeight(this.heigth);
    localSetuperGfem.setWidth(this.width);
    localSetuperGfem.setDivisionsNumber(this.divisions);
    localSetuperGfem.setBoundaryInformationNumber(this.boundaryInformationNumber);

    gldm.setGlobalModel(gldmTest2.fillGlobalModel());

    ArrayList<Model> localModels = new ArrayList<Model>();
    Model local = gldmTest2.fillLocalModel();
    localModels.add(local);

    gldm.setLocalModelsList(localModels);

    localSetuperGfem.setGlobalLocalDataManager(gldm);
    globalSetuperGfem.setGlobalLocalDataManager(gldm);
    globalSetuperGfem.setLocalSetuperGfem(localSetuperGfem);

  }

  /**
   * testGetGlobalElementsForLocalModel.
   */
  public void testGetGlobalElementsForLocalModel() {
    System.out.println("\n### testGetGlobalElementsForLocalModel");
    ArrayList<Element> globalElements = this.localSetuperGfem.getGlobalElementsForLocalModel();
    for (Element element : globalElements) {
      System.out.println("Global Elements for Local Model: " + element.getLabel());
    }
  }

  /**
   * testGetGlobalEnrichedNodes.
   */
  public void testGetGlobalEnrichedNodes() {
    System.out.println("\n### testGetGlobalEnrichedNodes");
    ArrayList<Node> globalEnriched = this.globalSetuperGfem.getAllEnrichedGlobalNodes();

    for (Node node : globalEnriched) {
      System.out.println("Global Enriched Nodes: " + node.getLabel());
    }
  }

  /**
   * testSetBoundaryInformation.
   */
  public void testSetBoundaryInformation() {
    System.out.println("\n### testGetBoundaryInformation");

    this.localSetuperGfem.setBoundaryInformation();

    for (Model localModel : this.gldm.getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = (ArrayList<Integer>) localElement
            .getElementValues(GFemElement.BOUNDARY_INFORMATION);
        System.out.println("Elemento local " + localElement.getLabel() + " : " + boundaryInformation);

      }
    }

  }

  /**
   * testGetLocalModelTFMHeds.
   */
  public void testGetLocalModelTfmHeds() {
    System.out.println("\n### testGetLocalModelTFMHeds");
    System.out.println("Heds gerada a partir da divisão das arestas do modelo global preenchido nesta classe teste");

    HalfEdgeDataStructure localMesh = this.localSetuperGfem.getLocalModelTfmHeds();

  }

  /**
   * testSetLocalElementsStage1.
   */
  public void testSetLocalElementsStage1() {

    System.out.println("\n### testSetLocalElementsStage1");

    this.globalSetuperGfem.setLocalElementsStage1();

    Model global = this.gldm.getGlobalModel();

    for (Element globalElement : global.getElementsList()) {
      ArrayList<Element> localElements = (ArrayList<Element>) globalElement.getElementValues("LOCAL_ELEMENTS");
      for (int i = 0; i < localElements.size(); i++) {
        System.out.println(
            "LOCAL_ELEMENTS do elemento global " + globalElement.getLabel() + ":  " + localElements.get(i).getLabel());
      }
    }

  }

  /**
   * testSetLocalElementsStage2.
   */
  public void testSetLocalElementsStage2() {

    System.out.println("\n### testSetLocalElementsStage2");

    localSetuperGfem.setGlobalElement();

    localSetuperGfem.setLocalElementsStage2();

    Model local = this.gldm.getLocalModelsList().get(0);
    for (Element localElement : local.getElementsList()) {
      ArrayList<Element> localElements2 = (ArrayList<Element>) localElement.getElementValues("LOCAL_ELEMENTS");
      for (int i = 0; i < localElements2.size(); i++) {
        System.out.println(
            "LOCAL_ELEMENTS do elemento local " + localElement.getLabel() + ":  " + localElements2.get(i).getLabel());
      }
    }
  }

  /**
   * testSetLocalElementsStage3.
   */
  public void testSetLocalElementsStage3() {

    System.out.println("\n### testSet2LocalElementsStage3");

    globalSetuperGfem.setLocalElementsStage3();

    Model global = this.gldm.getGlobalModel();

    for (Element globalElement : global.getElementsList()) {
      ArrayList<Element> localElements = (ArrayList<Element>) globalElement.getElementValues("LOCAL_ELEMENTS");
      for (int i = 0; i < localElements.size(); i++) {
        System.out.println(
            "LOCAL_ELEMENTS do elemento global " + globalElement.getLabel() + ":  " + localElements.get(i).getLabel());
      }
    }

  }

  /**
   * testCreateGlDofs.
   */
  public void testCreateGlDofs() {
    System.out.println("\n### testCreateGlDofs");

    globalSetuperGfem.createGlDofs();

    Model global = this.gldm.getGlobalModel();

    for (Node node : global.getNodesList()) {
      for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
        System.out.println("Nó " + node.getLabel() + " " + node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i));
      }

      for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
        System.out.println("Nó " + node.getLabel() + " " + node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
      }

    }
  }

  /**
   * testEraseGfemGlobalDofs.
   */
  public void testEraseGfemGlobalDofs() { // Não funciona sem state variables nos nós!
    System.out.println("\n### testEraseGfemGlobalDofs");

    globalSetuperGfem.eraseGFemGlobalDofs();
  }

  /**
   * testLocalProblemParser.
   */
  public void testLocalProblemParser() { 
    System.out.println("\n### testLocalProblemParser");

    localSetuperGfem.buildLocalModel();
  }
} // end class