package br.ufmg.dees.insane.persistence.datamodelpersistence;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Observable;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;

import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMXMLBuilderFactory;
import org.apache.axiom.om.OMXMLParserWrapper;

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
    
    OMElement root = readXmlFile(fileName);
    String ns = root.getNamespace().getNamespaceURI();
    
    //Fill the solution 
    System.out.println("Loading the solution");
    fillSolutionFromFile(root, ns);
    
    //Fill the geometric model. Later the geometric model must be associated to a discrete model
    System.out.println("Loading the geometric model");
    fillGeometricModelFromFile(root, ns);  
    
    //Fill the discrete model
    System.out.println("Loading the discrete model");
    this.fillDiscreteModelFromCsvFile(root, ns);
    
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
      this.discreteModel.setDomainTopology(this.getGeometricModel());

      //Fill the discrete model parameters
      this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillNodesListFromCsvFile(elmDiscreteModel, ns);

      this.fillIntegrationCellsVerticesListFromFile(elmDiscreteModel, ns);
      
      //Fill the integration domains list
      this.fillIntegrationDomainsListFromFile(elmDiscreteModel, ns);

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
        Vertex vertex = this.discreteModel.getDomainTopology().getVertex(text);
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
  
  

}
