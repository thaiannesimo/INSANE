package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.solution.SteadyStateCouple;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This class runs a Linear Global-Local analysis, considering multiple
 * Global-Local cycles (Local Problem to Global Enriched Problem).
 * <p>
 * In this simulation, both global and local problems are ('physically') linear.
 * <p>
 * The local adaptive model is built on the scope of "solveGlobalLocalCycles()"
 * method.
 * <p>
 * *NOTE*: This simulation consider only one adaptive local problem.
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 */
//public class CoupleGlobalLocalSimulationManager extends GlobalLocalLinearWithCyclesSimulationManager {
public class CoupleGlobalLocalSimulationManager extends  GlobalLocalCrackPropagationSimulationManager {

  // # BEGIN METHODS #
  
  private SteadyStateCouple globalSolution;
  
  private Assembler nodalForceAssembler;

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");
    
    globalSolution = new SteadyStateCouple();
    this.setGlobalSolution(globalSolution);

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());
    
    //globalSolution.setIsGlobalAnalysis(true);
    
//    Model newMFN = this.buildMFN();
    
//    nodalForceAssembler = new FemAssembler();
    
//    nodalForceAssembler.setModel(newMFN);
  
    globalSolution.setNodalForceAssembler(nodalForceAssembler);

    try {

      globalSolution.execute();
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = globalAssembler.getXu();
      System.out.println("\nDisplacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

 
  /**
   * Runs the third stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\nSolving Enriched Global Problem");

    this.setUpEnrichedGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();
    
 //   globalSolution = new SteadyStateCouple();
 //   this.setGlobalSolution(globalSolution);

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());
    
    globalSolution.setIsEnrichedAnalysis(true);
    
 //   globalSolution.setNodalForceAssembler(nodalForceAssembler);

    try {
      globalSolution.execute();
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

    globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

    IVector displacements = globalAssembler.getXu();
    System.out.println("\nDisplacements: \n" + displacements);

  }
  
  
  public void readMFN() {
    
    String s = globalPath.replace(".xml", "");
    String currentLocalPath = s + "-1" + ".xml";
    
    File file = new File(currentLocalPath);
    
   // PersistenceAsXml pl = new PersistenceAsXml();
   // pl.setId("local");
   // pl.setPath(p.getPath());
   // pl.setSubPath(p.getSubPath());
   // String aux2 = file.getName().replace(".xml", "");
   // pl.setFileName(aux2);
   // pl.fillInsaneFromFile(currentLocalPath);
    
    
  }
  
  
  public FemModel buildMFN() {
    
    //identificar os elementos das interfaces (arestas verticais de contorno)
    Model globalModel = globalLocalDataManager.getGlobalModel();
    
    // Lista completa de elementos    
    ArrayList<Element> elementsList = globalModel.getElementsList();
    HalfEdgeDataStructure heds = globalLocalDataManager.getElementsListHalfEdgeDataStructure(elementsList);
    
    ArrayList<Edge> boundaryEdges = heds.getBoundaryEdges();
    
    //filtrar as verticais: checar se os vertices tem mesmo x e fazer outra lista
    LinkedList<Edge> verticalEdges = new LinkedList<Edge>();
    int numEdges = boundaryEdges.size();
    for (int i = 0; i < numEdges; i++) {
      Edge edgex = boundaryEdges.get(i);
      if (edgex.getVStart().getCoords().getX() == edgex.getVEnd().getCoords().getX()) {
        verticalEdges.add(edgex);
      }
    }
    //pensar em passar os elementos da interface e construir essa parte a partir desses elementos
    
    //percorre a lista edgesY: descobrir os vértices das quinas:
    
    Vertex smallVertex = verticalEdges.get(0).getVStart();
    Vertex bigVertex = verticalEdges.get(0).getVStart();
    
    for (int i = 0; i < verticalEdges.size(); i++) {
      Edge cornerEdge = verticalEdges.get(i);
      //Comparando o vertice inicial e final de cada edge, para descobrir o menor x e y
      if ((cornerEdge.getVStart().getCoords().getX() <= smallVertex.getCoords().getX()) && (cornerEdge.getVStart().getCoords().getY() <= smallVertex.getCoords().getY())) {
        smallVertex = cornerEdge.getVStart();
      }
      if ((cornerEdge.getVEnd().getCoords().getX() <= smallVertex.getCoords().getX()) && (cornerEdge.getVEnd().getCoords().getY() <= smallVertex.getCoords().getY())) {
        smallVertex = cornerEdge.getVEnd();
      }
      
      //Comparando o vertice inicial e final de cada edge, para descobrir o maior y e menor x
      if ((cornerEdge.getVStart().getCoords().getX() <= bigVertex.getCoords().getX()) && (cornerEdge.getVStart().getCoords().getY() >= bigVertex.getCoords().getY())) {
        bigVertex = cornerEdge.getVStart();
      }
      if ((cornerEdge.getVEnd().getCoords().getX() <= bigVertex.getCoords().getX()) && (cornerEdge.getVEnd().getCoords().getY() >= bigVertex.getCoords().getY())) {
        bigVertex = cornerEdge.getVEnd();
      }
      
    }
    
    double height =  Math.abs(bigVertex.getCoords().getY() - smallVertex.getCoords().getY());
    double width = 6.0;
    
    double edgeSize = Math.abs(verticalEdges.get(0).getVStart().getCoords().getY() - verticalEdges.get(0).getVEnd().getCoords().getY());
    
    //zerando verteces 1
    IPoint3d coords1 = smallVertex.getCoords();
    IPoint3d coords4 = bigVertex.getCoords();
    coords1.setX(coords1.getX() - coords1.getX());
    coords4.setX(coords4.getX() - coords4.getX());
    
    
    //tendo as quinas: criar um retangulo
    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    
    double parcial;
    
    Vertex vertex1 = new Vertex("1", coords1);
    
    //parcial = vertex1.getCoords().getX();
    //IPoint3d coords2 = smallVertex.getCoords();
    //coords2.setX(parcial + width*edgeSize);
    IPoint3d coords2 = new IPoint3d(width*edgeSize, 0, 0);
    
    Vertex vertex2 = new Vertex("2", coords2);
        
    IPoint3d coords3 = new IPoint3d(width*edgeSize, height, 0);
    Vertex vertex3 = new Vertex("3", coords3);
    //vertex3.getCoords().setX(parcial + width*edgeSize);
    
    Vertex vertex4 = new Vertex("4", coords4);
    
    vertices.add(vertex1);
        
    vertices.add(vertex2);

    vertices.add(vertex3);
    
    vertices.add(vertex4);
    
    //pego os vertices na ordem de uma incidencia e crio uma nova heds: qualquer label
    HalfEdgeDataStructure newheds = new HalfEdgeDataStructure();
    newheds.fillHalfEdgeDataStructureFromFace(vertices, Integer.toString(1));
    
    // Divide the edges
    //lembrar de separar entre as edges horizontal e vertical - comparar x e y
    for (int i = 0; i < newheds.getEdgesList().size(); i++) {
      Edge auxEdge = newheds.getEdgesList().get(i);
      if (auxEdge.getVStart().getCoords().getX() == auxEdge.getVEnd().getCoords().getX()) {
        int numberDivisions = (int)(height/edgeSize);
        Divisions.setNumberOfDivisions(auxEdge, numberDivisions);
      }
      if (auxEdge.getVStart().getCoords().getY() == auxEdge.getVEnd().getCoords().getY()) {
        Divisions.setNumberOfDivisions(auxEdge, (int)width);
      }
        
    }
    
    // Generates the mesh through TFM
    TransfiniteMapping tfm = new TransfiniteMapping(newheds);
    tfm.generateMesh();
    
    //agora temos uma nova heds! retangulo dividido em partes:
    
    HalfEdgeDataStructure mfnHeds = tfm.getNewDataStructure();
    
    AnalysisModel mfnAnalysisModel = new PlaneStress();
    ProblemDriver mfnProbDriver = new Parametric();
    
    
    // FemModel mfn = translateMeshToModel(mfnHeds, globalModel.getLabel() , globalModel.getGlobalAnalysisModel(), globalModel.getProblemDriver(),
     //   globalModel.getMaterialsList().get(0), globalModel.getDegenerationsList().get(0), globalModel.getConstitutiveModelsList().get(0),
     //   globalModel.getLoadCombinationsList().get(0));
    
    FemModel mfn = translateMeshToModel(mfnHeds, globalModel.getLabel() , mfnAnalysisModel, mfnProbDriver,
           globalModel.getMaterialsList().get(0), globalModel.getDegenerationsList().get(0), globalModel.getConstitutiveModelsList().get(0),
           globalModel.getLoadCombinationsList().get(0));
    
    return mfn;


  }
  
  
  
  
  /**
   * Builds a GFEM adaptive Local Model.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localHeds The HalfEdgeDataStructure of the adaptive local model.
   * @param localLabel The label of the adaptive local model.
   * @param localAnalysisModel The AnalysisModel of the adaptive local model.
   * @param localProblemDriver The ProblemDriver of the adaptive local model.
   * @param localMaterial The Material of the adaptive local model.
   * @param localDegeneration The Degeneration of the adaptive local model.
   * @param localConstitutiveModel The Constitutive Model of the adaptive local model.
   * @param localLoadCombination The LoadCombination of the adaptive local model.
   * @param localEnrichmentsList The enrichment list of the adaptive local model.
   * 
   * @return A local Model.
   */
  public static FemModel translateMeshToModel(HalfEdgeDataStructure mfnHeds, String mfnLabel,
      AnalysisModel globalAnalysisModel, ProblemDriver globalProblemDriver, Material globalMaterial,
      Degeneration globalDegeneration, ConstitutiveModel globalConstitutiveModel, LoadCombination localLoadCombination) {

    FemModel mfnModel = fillNodesAndElementsList(mfnHeds, globalAnalysisModel, globalProblemDriver,
        globalDegeneration, globalConstitutiveModel);

    mfnModel.setLabel(mfnLabel);

    mfnModel.setGlobalAnalysisModel(globalAnalysisModel);

    mfnModel.add(globalAnalysisModel);

    mfnModel.setProblemDriver(globalProblemDriver);

    mfnModel.add(globalMaterial);

    mfnModel.add(globalDegeneration);

    mfnModel.add(globalConstitutiveModel);



    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    mfnModel.add(load);
    mfnModel.add(lcomb);

    return mfnModel;
  }
  
  

  /**
   * Runs the second and third stages of Global-Local analysis, considering more
   * than one Global-Local cycle.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
//  public void solveGlobalLocalCycles() {
//
//    for (int i = 0; i < this.getGlobalLocalCycles(); i++) {
//
//      System.out.println("\n ----   Global-Local Cycle Number " + (i + 1) + "   ---- ");
//
//      if (i > 0) {
//
//        ((GlobalSetuperGfem) globalSetuper).setStep2();
//        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
//
//      }
//
//      this.solveLocalProblem();
//      sendMessage();
//
//      this.solveEnrichedGlobalProblem();
//      sendMessage();
//
//    }
//
//  }
  
  
  
  /**
   * Returns a local Model with its list of Nodes and Elements filled.
   * 
   * @author Gabriela Fonseca - based on PlaneStaticAnalysis class (Parser package).
   * 
   * @param localHeds The HalfEdgeDataStructure of the adaptive local model.
   * @param localAnalysisModel The AnalysisModel of the adaptive local model.
   * @param localEnrichmentsList The enrichment list of the adaptive local model.
   * 
   * @return A local Model.
   */
  public static FemModel fillNodesAndElementsList(HalfEdgeDataStructure mfnHeds, AnalysisModel globalAnalysisModel,
      ProblemDriver globalProblemDriver, Degeneration globalDegeneration, ConstitutiveModel globalConstitutiveModel) {

    FemModel mfnModel = new FemModel();

    // Fills the nodes list

    ArrayList<String> dofLabels = globalAnalysisModel.getDofLabels().getPointValue();

    for (int i = 0; i < mfnHeds.getVerticesList().size(); i++) {
      Vertex vertex = mfnHeds.getVerticesList().get(i);
      Node node = new Node();

      node.setLabel(vertex.getId());
      node.setPoint(vertex.getCoords());

      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(vertex.getCoords());

      DoublePointValues preDisplacements = new DoublePointValues();
      preDisplacements.setPoint(vertex.getCoords());

      for (int j = 0; j < dofLabels.size(); j++) {
        try {
          restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + dofLabels.get(j)));
        } catch (NullPointerException e) {
          restraints.addPointValue(false);
        }

        try {
          preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + dofLabels.get(j)));
        } catch (NullPointerException e) {
          preDisplacements.addPointValue(0.0);
        }

      }

 
      node.setNodeValues(Node.DOF_LABELS, dofLabels);

      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);

      node.setAngle(0.0);

      mfnModel.add(node);

    }
    
    Node node = new Node();

    // Fills the elements list

    Shape shape;

    ArrayList<Vertex> incidence = new ArrayList<Vertex>();

    for (int i = 0; i < mfnHeds.getFacesList().size(); i++) {
      Face face = mfnHeds.getFacesList().get(i);
      ParametricElement element = null;

      if (face.getLoopList().get(0).getHalfEdgeList().size() == 3) {
        element = new Triangular();
        shape = new T3();
        element.setShape(shape);

        int[] defaultIntegrationOrder = element.getShape().getDerivedIntegrationOrder();
        int[] integrationOrder = new int[3];

        
          integrationOrder[0] = defaultIntegrationOrder[0];
          integrationOrder[1] = 0;
          integrationOrder[2] = 0;

        element.setIntegrationOrder(integrationOrder);

      } else {
        element = new Quadrilateral();
        shape = new Q4();
        element.setShape(shape);
        int[] defaultIntegrationOrder = element.getShape().getDerivedIntegrationOrder();
        int[] integrationOrder = new int[3];

        
        integrationOrder[0] = defaultIntegrationOrder[0];
        integrationOrder[1] = defaultIntegrationOrder[0];
        integrationOrder[2] = 0; 

        element.setIntegrationOrder(integrationOrder);
      }

      element.setLabel(face.getId());
      element.setAnalysisModel(globalAnalysisModel);
      element.setMyProblemDriver(globalProblemDriver);
      element.setConstitutiveModel(globalConstitutiveModel);
      element.addDegeneration(globalDegeneration);

      incidence.clear();
      HalfEdge halfEdge;
      for (int j = 0; j < face.getLoopList().get(0).getHalfEdgeList().size(); j++) {
        halfEdge = face.getLoopList().get(0).getHalfEdgeList().get(j);
        incidence.add(halfEdge.getVertex());
        incidence.addAll(halfEdge.getInternalVertices());
      }
      incidence.addAll(face.getInternalVertices());

      ArrayList<ElementNode> elementNodesList = new ArrayList<ElementNode>();
      for (int j = 0; j < incidence.size(); j++) {

        ElementNode elementNode = new ElementNode();
        elementNode.setNode(mfnModel.getNode(incidence.get(j).getId()));
        elementNode.setAngle(0.0);
        elementNodesList.add(elementNode);
      }

      element.setIncidence(elementNodesList);

      // Parametric Element inside GFemElement
//      ParametricElement elm = new Quadrilateral();
//      elm.setParametricElm(element);
      mfnModel.add(element);
    }

    return mfnModel;
  }

//  @Override
//  public void setUpGlobalProblem() {
//    globalSetuper.setUpGlobalProblem();
//    manageGlobalListening();
//  }

//  @Override
//  public void setUpLocalProblem() {
//    localSetuper.buildLocalProblem();
//    localSetuper.setUpLocalProblem();
//    manageLocalListening();
//  }
//
//  @Override
//  public void setUpEnrichedGlobalProblem() {
//    globalSetuper.setUpEnrichedGlobalProblem();
//  }


  public Assembler getNodalForceAssembler() {
    return nodalForceAssembler;
  }


  public void setNodalForceAssembler(Assembler nodalForceAssembler) {
    this.nodalForceAssembler = nodalForceAssembler;
  }

  // # END METHODS #

}
