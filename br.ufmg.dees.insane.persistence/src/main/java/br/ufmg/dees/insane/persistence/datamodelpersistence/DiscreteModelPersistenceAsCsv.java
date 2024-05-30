package br.ufmg.dees.insane.persistence.datamodelpersistence;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CellBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Observable;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;
import org.apache.axiom.om.OMElement;

public class DiscreteModelPersistenceAsCsv extends DiscreteModelPersistenceAsXml {
  
  /**
   * The CSV file writer.
   */
  protected FileWriter csvFileWriter;

  /**
   * A csv file.
   */
  protected File csvFile;
  
  /**
   * The path pointing to the directory where the csv files will be saved to.
   */
  //private String csvPath;
  //private String csvBaseFileName;
  private ArrayList<String> nodalHead = new ArrayList<String>();
  private ArrayList<String> elementHead1 = new ArrayList<String>();
  private ArrayList<String> elementHead2 = new ArrayList<String>();
  private ArrayList<String> verticesHead = new ArrayList<String>();
  private ArrayList<String> vertexHead = new ArrayList<String>();
  private ArrayList<String> edgeHead = new ArrayList<String>();
  private ArrayList<String> faceHead = new ArrayList<String>();

  private File csvNodesOutputFile;
  private File csvIntPointsOutputFile;
  private File csvElementsOutputFile;
  final String NEW_LINE_SEPARATOR = "\n";
  final String COMMA_DELIMITER = ",";
  final String SPACE_DELIMITER = " ";
  
  private VtkWriter vtkWriter;
  
  @Override
  public void update(Observable o, Object arg) {
    
    super.update(o, arg);

    //Writing csv files
    //this.fillFileFromModelOutputData();
    
    //Writting vtk files
    //this.writeVtkFiles();
    
    this.setChanged();
    this.notifyObservers();
  }
  
  @Override
  public void fillInsaneFromFile (String fileName) {
    super.fillInsaneFromFile(fileName);
    this.createCsvDirectories();
    super.fillCsvFilesFromInputData();
    super.fillVtkFilesFromInputData();
  }
  
  /**
   * Creates the directories necessary to save the csv files.
   */
  private void createCsvDirectories() {
    File csvDirectory = new File(this.path + File.separator + "CSV_RESULTS");
    csvDirectory.mkdir();
    this.csvBaseFileName = this.fileName;
    this.csvPath = csvDirectory.getAbsolutePath() + File.separator + this.csvBaseFileName;
    File csvFilesDirectory = new File(this.csvPath);
    csvFilesDirectory.mkdir();
  }
  
  public void fillInsaneFromCsvFile(String fileName) throws Exception {
    
    System.out.println("----------------------------------------------------");
    System.out.println("Load the discrete model from the input file");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();
    
    OMElement root = readXmlFile(fileName);
    String ns = root.getNamespace().getNamespaceURI();
    
    //Fill the solution 
    System.out.println("Loading the solution");
    fillSolutionFromFile(root, ns);
    
    //Fill the geometric model. Later the geometric model must be associated to a discrete model
    System.out.println("Loading the geometric model");
    this.fillGeometricModelFromCsvFile(root, ns);  
    
    //Fill the discrete model
    System.out.println("Loading the discrete model");
    this.fillDiscreteModelFromCsvFile(root, ns);
    
    long endTimeTot = System.currentTimeMillis();
    System.out.println("----------------------------------------------------");
    System.out.println("Discrete model loaded");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");
    
    this.createCsvDirectories();
    super.fillCsvFilesFromInputData();
    super.fillVtkFilesFromInputData();
  }
  
  public void fillDiscreteModelFromCsvFile(OMElement omElement, String ns) throws Exception {
    
    //Read the element <DiscreteModel>
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      //Read the model type
      String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();

      //Model instance
      this.discreteModel = (MeshfreeModel) Model.createInstance(discreteModelType);

      //Setting the geometric model into the discrete model
      this.discreteModel.setDomainTopologies(this.getGeometricModels());

      //Fill the discrete model parameters
      this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillNodesListFromCsvFile(elmDiscreteModel, ns);

      //Fill the integration cells vertices list
      this.fillIntegrationCellsVerticesListFromCsvFile(elmDiscreteModel, ns);
      
      //Fill the integration domains list
      this.fillDomainsListFromCsvFile(elmDiscreteModel, ns);

      //Fill the restraints list 
      this.fillRestraintsListFromFile(elmDiscreteModel, ns);

      //Fill the loadings list
      this.fillLoadingsListFromFile(elmDiscreteModel, ns);

      //Fill the scalar functions
      this.fillScalarFunctionsFromFile(elmDiscreteModel, ns);
      this.discreteModel.addScalarFunctions(this.getScalarFunctionsList());

      //Fill the loading combinations
      this.fillLoadCombinationsFromFile(elmDiscreteModel, ns);
      this.discreteModel.addLoadCombinations(this.getLoadCombinationsList());
    
    }
    
  }
  
  
  public void fillNodesListFromCsvFile(OMElement elmDiscreteModel, String ns) throws Exception {
    
    OMElement nodeListElement = elmDiscreteModel.getFirstChildWithName(new QName(ns, "NodeList"));
    String nodesListFileName = nodeListElement.getAttributeValue(new QName(null, "filename")).trim();
    
    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + nodesListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.nodalHead.add(stkHead.nextToken());
    }
    
    MeshfreeNode node;
    String text;
    
    //Filling the map
    HashMap<String,String> map;
    while ((curLine = br.readLine()) != null) {
      map = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < nodalHead.size(); i++) {
        map.put(nodalHead.get(i), stkValues.nextToken());
      }

      node = new MeshfreeNode();
      //Set Label
      node.setLabel(map.get("Node"));
      
      //Set coords
      text = map.get("Coord");
      IPoint3d coord = new IPoint3d();
      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
      coord.setX(Double.parseDouble(stk.nextToken()));
      coord.setY(Double.parseDouble(stk.nextToken()));
      if (stk.hasMoreTokens()) {
        coord.setZ(Double.parseDouble(stk.nextToken()));
      }
      node.setPoint(coord);
      
      //Set vertex
      if (nodalHead.contains("Vertex")) {
        text = map.get("Vertex");
        Vertex vertex = this.discreteModel.getDomainTopologies().get("1").getVertex(text);
        //Set the vertex into the node
        ((MeshfreeNode) node).setVertex(vertex);
        //Set the node into the vertex
        vertex.setValue(MeshfreeModel.NODE, node);
      }
      
      //Set dof-labels
      if (nodalHead.contains("DOFLabels")) {
        text = map.get("DOFLabels");
        StringPointValues spv = new StringPointValues();
        stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          String s = stk.nextToken();
          spv.addPointValue(s);
        }
        node.setNodeValues(Node.DOF_LABELS, spv);
      }
      
      //Set restraints
      if (nodalHead.contains("Restraints")) {
        text = map.get("Restraints");
        BooleanPointValues bpv = new BooleanPointValues();
        stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          if (stk.nextToken().toLowerCase().equals("true")) {
            bpv.addPointValue(true);
          } else {
            bpv.addPointValue(false);
          }
        }
        node.setNodeValues(Node.RESTRAINTS, bpv);
      }
            
      this.discreteModel.add(node);
    }
  }
  
  public void fillDomainsListFromCsvFile(OMElement elmDiscreteModel, String ns) throws Exception {
    
    OMElement domainListElement = elmDiscreteModel.getFirstChildWithName(new QName(ns, "IntegrationDomainsList"));
    String domainsListFileName = domainListElement.getAttributeValue(new QName(null, "filename")).trim();
    
    //Auxiliary variables
    IntegrationDomain intDom;
    IntegrationCell intCell;
    String text;
    String label;
    double[] outwardNormal;
    ConstitutiveModel cm;
    String integrationDomainConstitutiveModel = "";
    
    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + domainsListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.elementHead1.add(stkHead.nextToken());
    }
    
    head = br.readLine();
    stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.elementHead2.add(stkHead.nextToken());
    }
    
    //Filling the map
    HashMap<String,String> map1;
    while ((curLine = br.readLine()) != null) {
      map1 = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < elementHead1.size(); i++) {
        map1.put(elementHead1.get(i), stkValues.nextToken());
      }
      
      //Initialization of the integration domain
      String type = map1.get("Type");
      //text = type.trim();
      intDom = IntegrationDomain.createInstance(type);
      //The label
      text = map1.get("Label");
      intDom.setLabel(text);
      
      if (intDom instanceof SmoothingDomain) {

        if (intDom instanceof NodeBasedSmoothingDomain) {
          //The <Node>
          String node = map1.get("Node");
          text = node.trim();
          ((NodeBasedSmoothingDomain) intDom).setNode((MeshfreeNode) this.discreteModel.getNode(text));
        } else if (intDom instanceof EdgeBasedSmoothingDomain) {
          //The <Edge>
          String edge = map1.get("Edge");
          text = edge.trim();
          ((EdgeBasedSmoothingDomain) intDom).setEdge(this.discreteModel.getDomainTopologies().get("1").getEdge(text));
        } else if (intDom instanceof CellBasedSmoothingDomain) {
          //The <Face>
          String face = map1.get("Face");
          text = face.trim();
          ((CellBasedSmoothingDomain) intDom).setFace(this.discreteModel.getDomainTopologies().get("1").getFace(text));
        }

        //The <Degeneration>
        if (elementHead1.contains("Degeneration")) {
          String degeneration = map1.get("Degeneration");
          text = degeneration.trim();
          ((SmoothingDomain) intDom).setDg(this.discreteModel.getDegeneration(text));
        }

        //The <AnalysisModel>
        if (elementHead1.contains("AnalysisModel")) {
          String analysisModel = map1.get("AnalysisModel");
          text = analysisModel.trim();
          if (this.discreteModel.getAnalysisModel(text) == null) {
            this.discreteModel.add(AnalysisModel.createInstance(text));
          }
          ((SmoothingDomain) intDom).setAnalysisModel(this.discreteModel.getAnalysisModel(text));
        }

        //The <ConstitutiveModel>
        if (elementHead1.contains("ConstitutiveModel")) {
          text = map1.get("ConstitutiveModel");
          integrationDomainConstitutiveModel = text.trim();
          cm = ConstitutiveModel.createInstance(integrationDomainConstitutiveModel, ((SmoothingDomain) intDom).getAnalysisModel().getClass().getSimpleName());
          ((SmoothingDomain) intDom).setConstitutiveModel(cm);
        }
        
      }
      
      //The <IntegrationOrder>
      if (elementHead1.contains("IntegrationOrder")) {
        String integrationOrder = map1.get("IntegrationOrder");
        text = integrationOrder.trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        int tokens = stk.countTokens();
        int[] intOrder = {0, 0, 0};
        for (int i = 0; i < tokens; i++) {
          intOrder[i] = Integer.parseInt(stk.nextToken());
        }
        intDom.setIntegrationOrder(intOrder);
      } //End of <IntegrationOrder>
           
      //The <ShapeFunction>
      if (elementHead1.contains("ShapeFunction")) {
        String shapeFunction = map1.get("ShapeFunction");
        text = shapeFunction.trim();
        intDom.setShapeFunction(this.discreteModel.getShapeFunction(text));
      }//End of <ShapeFunction>
      
      
      //The <SupportNodesStrategy>
      if (elementHead1.contains("SupportNodes")) {
        String supportNodes = map1.get("SupportNodes");
        text = supportNodes.trim();
        intDom.setSupportNodesStrategy(this.discreteModel.getSupportNodesStrategy(text));     
      }
      
      //The <SmoothingArea>
      if (elementHead1.contains("Area")) {
        String area = map1.get("Area");
        text = area.trim();
        intDom.setValue(SmoothingDomain.SMOOTHING_AREA, Double.parseDouble(text));
      }
           
      String numbercells = map1.get("NumberCells");
      int numCells = Integer.parseInt(numbercells);
      for (int i = 0; i < numCells; i++) {
        String curLine2 = br.readLine();
        HashMap<String,String> map2 = new HashMap<>();
        StringTokenizer stkValues2 = new StringTokenizer(curLine2, ",");
        for (int j = 0; j < elementHead2.size(); j++) {
          map2.put(elementHead2.get(j), stkValues2.nextToken());
        }
        
        label = map2.get("Label");
        String cell = map2.get("Cell");
        text = cell.trim();
        intCell = IntegrationCell.createInstance(text);
        intCell.setLabel(label);
        intCell.setIntegrationDomain(intDom);
        
        //The <AnalysisModel>
        intCell.setAnalysisModel(((SmoothingDomain) intDom).getAnalysisModel()); 
        
        //The <ConstitutiveModel>
        cm = ConstitutiveModel.createInstance(integrationDomainConstitutiveModel, intCell.getAnalysisModel().getClass().getSimpleName());
        intCell.setConstitutiveModel(cm);

        //The <Degeneration>
        intCell.addDegeneration(this.discreteModel.getDegeneration(((SmoothingDomain) intDom).getDg().getOriginalLabel()));
        
        //The <Face>
        if (elementHead2.contains("Face")) {
          text = map2.get("Face");
          text = text.trim();
          Face face = this.discreteModel.getDomainTopologies().get("1").getFace(text);
          intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.FACE, face);
        }
        
        //The <Incidence>
        if (elementHead2.contains("Incidence")) {
          String incidence = map2.get("Incidence");
          text = incidence.trim();
          StringTokenizer stk = new StringTokenizer(text, " ");
          while (stk.hasMoreTokens()) {
            IntegrationCellVertex vertex = this.discreteModel.getIntegrationCellsVertex(stk.nextToken());
            intCell.addVertex(vertex);
          }
        }
        
        //The <OutwardNormal>
        if (elementHead2.contains("OutwardNormal")) {
          String outwordNormal = map2.get("OutwardNormal");
          text = outwordNormal.trim();
          StringTokenizer stk2 = new StringTokenizer(text, " ");
          outwardNormal = new double[stk2.countTokens()];
          for (int j = 0; j < outwardNormal.length; j++) {
            outwardNormal[j] = Double.parseDouble(stk2.nextToken());
          }
          intCell.addValue(IntegrationCell.OUTWARD_NORMAL, outwardNormal);
        }
        
        //Intialization of the shape of this integration cell
        intCell.initShape();
        //Adding this integration cell to the integration domain
        intDom.addIntegrationCell(intCell);       
      }
      
      //Adding this integration domain to the model
      this.discreteModel.addIntegrationDomain(intDom);      
    }
  }
  
  public void fillIntegrationCellsVerticesListFromCsvFile(OMElement elmDiscreteModel, String ns) throws Exception {
    
    OMElement verticesListElement = elmDiscreteModel.getFirstChildWithName(new QName(ns, "IntegrationCellsVerticesList"));
    String verticesListFileName = verticesListElement.getAttributeValue(new QName(null, "filename")).trim();
      
    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + verticesListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.verticesHead.add(stkHead.nextToken());
    }
      
    IntegrationCellVertex vertex;
    String text;
      
    //Filling the map
    HashMap<String,String> map;
    while ((curLine = br.readLine()) != null) {
      map = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < verticesHead.size(); i++) {
        map.put(verticesHead.get(i), stkValues.nextToken());
      }

      //Label
      text = map.get("Vextex");
      String vertexLabel = text.trim();
        
      //Set coords
      text = map.get("Coord");
      IPoint3d coord = new IPoint3d();
      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
      coord.setX(Double.parseDouble(stk.nextToken()));
      coord.setY(Double.parseDouble(stk.nextToken()));
      if (stk.hasMoreTokens()) {
        coord.setZ(Double.parseDouble(stk.nextToken()));
      }
      vertex = new IntegrationCellVertex(vertexLabel, coord); 
        
      this.discreteModel.addIntegrationCellsVertex(vertex);        
    }
                   
  }
  
  public void fillGeometricModelFromCsvFile(OMElement omElement, String ns) throws Exception {

    
    //HashMap<String, Edge> edgesMap = new HashMap<String, Edge>();

    //Read the <GeometricModel>
    OMElement geomModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.GEOMETRIC_MODEL));
    if (geomModelElement != null) {

      //Initialization of the half-edge data structure
      this.geometricModels = new IHashMap<String, HalfEdgeDataStructure>();
      HalfEdgeDataStructure geometricModel = new HalfEdgeDataStructure();
      this.geometricModels.put("1", geometricModel);

      //Fill the vertex list
      this.fillGeoVertexListFromCsvFile(geomModelElement, ns);
      
      //Fill the edge list
      this.fillGeoEdgeListFromCsvFile(geomModelElement, ns);
      
      //Fill the edge list
      this.fillGeoFaceListFromCsvFile(geomModelElement, ns);
      
    }
  }
  
  public void fillGeoVertexListFromCsvFile(OMElement geomModelElement, String ns) throws Exception {
  
    HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
    
    OMElement vertexListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.VERTEX_LIST));
    String vertexListFileName = vertexListElement.getAttributeValue(new QName(null, "filename")).trim();
      
    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + vertexListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.vertexHead.add(stkHead.nextToken());
    }
      
    Vertex vertex = new Vertex();
    String text;
      
    //Filling the map
    HashMap<String,String> map;
    while ((curLine = br.readLine()) != null) {
      map = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < vertexHead.size(); i++) {
        map.put(vertexHead.get(i), stkValues.nextToken());
      }

      vertex = new Vertex();
      //Label
      text = map.get("Label");
      String vertexLabel = text.trim();
      vertex.setId(vertexLabel);
        
      //Set coords
      text = map.get("Coord");
      IPoint3d coord = new IPoint3d();
      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
      coord.setX(Double.parseDouble(stk.nextToken()));
      coord.setY(Double.parseDouble(stk.nextToken()));
      if (stk.hasMoreTokens()) {
        coord.setZ(Double.parseDouble(stk.nextToken()));
      }
      vertex.setCoords(coord);
      this.geometricModels.get("1").addVertex(vertex);
      verticesMap.put(vertex.getId(), vertex);      
    }
                   
  }
  
  public void fillGeoEdgeListFromCsvFile(OMElement geomModelElement, String ns) throws Exception {
    
    HashMap<String, Edge> edgesMap = new HashMap<String, Edge>();
    
    //Fills the edges list
    OMElement edgeListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.EDGE_LIST));
    String edgeListFileName = edgeListElement.getAttributeValue(new QName(null, "filename")).trim();
    
    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + edgeListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.edgeHead.add(stkHead.nextToken());
    }
      
    String text;
    ConstructEdge opMe = new ConstructEdge(this.geometricModels.get("1"));
    
    //Filling the map
    HashMap<String,String> map;
    while ((curLine = br.readLine()) != null) {
      map = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < edgeHead.size(); i++) {
        map.put(edgeHead.get(i), stkValues.nextToken());
      }
      
      Edge edge = new Edge();

      //Label
      text = map.get("Label");
      String edgeLabel = text.trim();
      
      //VertexIncidence
      text = map.get("VertexIncidence");
      String vertexIncidence = text.trim();
      
      //Shape
      text = map.get("Shape");
      String shape = text.trim();
      
      StringTokenizer stk = new StringTokenizer(vertexIncidence, " \t\n\r");
      
      if (shape.equals(Persistence.EDGE)) {

        //Vertex start = verticesMap.get(stk.nextToken());
        Vertex start = this.geometricModels.get("1").getVertex(stk.nextToken());
                        
        Vertex end = this.geometricModels.get("1").getVertex(stk.nextToken());

        LinearCurve linearCurve = new LinearCurve(start.getCoords(), end.getCoords());

        opMe.addEdge(start, end, linearCurve, edgeLabel);
        
        edge = opMe.getEdge();
        
        this.geometricModels.get("1").addEdge(edge);
        edgesMap.put(edgeLabel, opMe.getEdge());
      }    
    }                   
  }
  
  public void fillGeoFaceListFromCsvFile(OMElement geomModelElement, String ns) throws Exception {
    
    //Fills the edges list
    OMElement faceListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.FACE_LIST));
    String faceListFileName = faceListElement.getAttributeValue(new QName(null, "filename")).trim();
    
    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + faceListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.faceHead.add(stkHead.nextToken());
    }
      
    String text;
    
    //Filling the map
    HashMap<String,String> map;
    while ((curLine = br.readLine()) != null) {
      map = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < faceHead.size(); i++) {
        map.put(faceHead.get(i), stkValues.nextToken());
      }
      
      //Label
      text = map.get("Label");
      String faceLabel = text.trim();
      
      //EdgeIncidence
      text = map.get("EdgeIncidence");
      String edgeIncidence = text.trim();

      ConstructFace opMf = new ConstructFace(this.geometricModels.get("1"));

      if (!(edgeIncidence == null)) {
        
        StringTokenizer stk = new StringTokenizer(edgeIncidence, " \t\n\r");
        ArrayList<Edge> edgesList = new ArrayList<Edge>();
        
        // If it a circular face
        int i = stk.countTokens();
        if (i == 1) {
          String auxEdgeString = stk.nextToken();
          Edge edge = this.geometricModels.get("1").getEdge(auxEdgeString);
          edgesList.add(edge);
          // Adds the original face to the HEDS.
          opMf.addCircularFace(edge);

        } else {

          int j = 0;

          while (j < i) {
            String auxEdgeString = stk.nextToken();
            Edge edge = this.geometricModels.get("1").getEdge(auxEdgeString);
            edgesList.add(edge);
            j++;
          }

          // Adds the original face to the HEDS.
          LinkedList<HalfEdge> hEdgesOriginalFaceList = this.geometricModels.get("1").getHalfEdgesToFace(edgesList);
          opMf.addFace(hEdgesOriginalFaceList);
          //Adding this line to maintain the original labelling of the faces
          this.geometricModels.get("1").getFacesList().getLast().setId(faceLabel);

        }
        // end of Read "<Incidence>"

        // Read "<Hole>"
        // FAZER  
        
      }
    } // end read each face                   
  }

  
  
}
