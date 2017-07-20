/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarfunction.RampFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import javanet.staxutils.StaxUtilsXMLOutputFactory;

/**
 * A class for the persistence to or from XML files.
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class Persistence extends Observable implements Observer {

  /**
   * The label of this persistence.
   */
  private String id;
  
  /** 
   * Creating the axiom factory. 
   */
  private static OMFactory fac;

  /**
   * Creating a name space.
   */
  private static OMNamespace omNs;

  /**
   * Creating the root element "InsanePhysicalModel".
   */
  private static OMElement root;
  
  /** 
   * The OMElement (root xml element=insane) which will be serialized. 
   */
  private static OMElement docOutput;

  /**
   * The file path.
   */
  private String path = "";

  /**
   * The file name.
   */
  private String fileName = "model";
  
  /**
   * The sub-path.
   */
  private String subPath = null;

  /**
   * The file extension.
   */
  private String extension = ".dtm";

  /**
   * A solution.
   */
  private Solution solution;

  /**
   * A list of scalar functions.
   */
  private ArrayList<ScalarFunction> scalarFunctionsList = new ArrayList<>();

  /**
   * A list of load combinations.
   */
  private ArrayList<LoadCombination> loadCombinationsList = new ArrayList<>();

  public static final String SOLUTION = "Solution";
  public static final String STEADY_STATE = "SteadyState";

  public static final String PHYSICAL_MODEL = "PhysicalModel";
  public static final String ATTRIBUTES = "Attributes";

  public static final String GEOMETRIC_MODEL = "GeometricModel";
  public static final String VERTEX_LIST = "VertexList";
  public static final String VERTEX = "Vertex";
  public static final String COORDINATES = "Coord";

  public static final String EDGE_LIST = "EdgeList";
  public static final String EDGE = "Edge";
  public static final String VERTEX_INCIDENCE = "VertexIncidence";
  public static final String SHAPE = "Shape";
  public static final String CIRCLE = "Circle";
  public static final String ARC = "Arc";
  public static final String L3_CURVE = "L3Curve";
  public static final String QUADRATIC_CURVE = "QuadraticCurve";
  public static final String L4_CURVE = "L4Curve";
  public static final String CUBIC_CURVE = "CubicCurve";
  public static final String FACE_LIST = "FaceList";
  public static final String FACE = "Face";
  public static final String EDGE_INCIDENCE = "EdgeIncidence";
  public static final String HOLE = "Hole";

  public static final String LOADING_LIST = "LoadingList";
  public static final String LOADING = "Loading";
  public static final String NODE_LOAD = "NodeLoad";
  public static final String POINT_LOAD = "PointLoad";
  public static final String LINE_LOAD = "LineLoad";
  public static final String AREA_LOAD = "AreaLoad";
  public static final String VOLUME_LOAD = "VolumeLoad";
  public static final String POINT = "Point";
  public static final String VALUE = "Value";

  public static final String RESTRAINT_LIST = "RestraintList";
  public static final String RESTRAINT = "Restraint";
  public static final String POINT_RESTRAINT = "PointRestraint";
  public static final String LINE_RESTRAINT = "LineRestraint";
  public static final String AREA_RESTRAINT = "AreaRestraint";
  public static final String VOLUME_RESTRAINT = "VolumeRestraint";
  public static final String NATURE = "Nature";

  public static final String SCALAR_FUNCTIONS = "ScalarFunctions";
  public static final String SCALAR_FUNCTION = "ScalarFunction";

  public static final String LOAD_COMBINATIONS = "LoadCombinations";
  public static final String LOAD_COMBINATION = "LoadCombination";
  public static final String LOAD_CASE = "LoadCase";
  
  public static final String DISCRETE_MODEL_PARAMETERS = "DiscreteModelParameters";
  public static final String DISCRETIZATION_STRATEGY = "DiscretizationStrategy";
  public static final String NODAL_DISTRIBUTION_STRATEGY = "NodalDistributionStrategy";
  public static final String INTEGRATION_DOMAINS_STRATEGY = "IntegrationDomainsStrategy";

  /**
   * Default empty constructor.
   */
  public Persistence() {
  }

  /**
   * Return the id.
   * @return the id
   */
  public String getId() {
    return id;
  }

  /**
   * Set the id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }
  
  /**
   * @return the fac
   */
  public static OMFactory getFac() {
    return fac;
  }

  /**
   * @param fac the fac to set
   */
  public static void setFac(OMFactory fac) {
    Persistence.fac = fac;
  }

  /**
   * @return the omNs
   */
  public static OMNamespace getOmNs() {
    return omNs;
  }

  /**
   * @param omNs the omNs to set
   */
  public static void setOmNs(OMNamespace omNs) {
    Persistence.omNs = omNs;
  }

  /**
   * @return the root
   */
  public static OMElement getRoot() {
    return root;
  }

  /**
   * @param root the root to set
   */
  public static void setRoot(OMElement root) {
    Persistence.root = root;
  }

  /**
   * Fill a solution from the input file.
   * @param omElement the xml child representing the solution
   * @param ns the namespace
   * @throws Exception exception
   */
  public void fillSolutionFromFile(OMElement omElement, String ns) throws Exception {

    //Read the <Solution>
    OMElement solutionElement = omElement.getFirstChildWithName(new QName(ns, Persistence.SOLUTION));

    //The solution
    Solution solution;

    //Initialize the solution
    if ((solutionElement.getAttributeValue(new QName(null, "class"))).trim().equals(Persistence.STEADY_STATE)) {
      solution = new SteadyState();
    } else {
      throw new Exception("Invalid Solution Class");
    }
    this.solution = solution;
  }

  /**
   * Fill the XML discrete model file from the solution data.
   */
  public void fillFileFromSolution() {
    
    try {
      
      // Setting the data format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      //Creating the element <Solution>
      OMElement elmSolution = fac.createOMElement("Solution", "http://www.dees.ufmg.br", null);
      elmSolution.addAttribute("class", this.solution.getClass().getSimpleName(), null);
      root.addChild(elmSolution);
      
      //Creating the solver type TODO
      
      //Setting the different solutions classes TODO
      
      //Setting the output
      docOutput = root;
      
    } catch (Exception e) {
      System.out.println("Error fill file from solution!");
    }
    
  }
  
  /**
   * Return an ArrayList of ScalarFunction objects.
   * @param omElement the child of the XML input file containing the scalar functions
   * @param ns the namespace
   * @return an ArrayList containing the ScalarFunction objects
   * @throws Exception exception
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ScalarFunction> fillScalarFunctionsFromFile(OMElement omElement, String ns) throws Exception {

  //Initialization of the scalar functions list
    ArrayList<ScalarFunction> scalarFunctionsList;

    //Set an auxiliary ScalarFunction attribute for the identification of a scalar function
    ScalarFunction scalarFunction;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Read the <ScalarFunctions>
    OMElement scalarFunctionsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.SCALAR_FUNCTIONS));
    if (!(scalarFunctionsListElement == null)) {

      //Initilization of the scalar functions list
      scalarFunctionsList = new ArrayList<>();

      //Iteration over the scalar functions
      Iterator<OMElement> scalarFunctionsIterator = scalarFunctionsListElement.getChildElements();
      while (scalarFunctionsIterator.hasNext()) {

        //Read each scalar function
        OMElement scalarFunctionElement = scalarFunctionsIterator.next();
        if (!(scalarFunctionElement == null) && (scalarFunctionElement.getLocalName().trim().equals(Persistence.SCALAR_FUNCTION))) {
          text = scalarFunctionElement.getAttributeValue(new QName(null, "type")).trim();
          String label = scalarFunctionElement.getAttributeValue(new QName(null, "label")).trim();
          if (text.equals("ConstantFunction")) {
            scalarFunction = new ConstantFunction();
          } else if (text.equals("RampFunction")) {
            scalarFunction = new RampFunction();
          } else if (text.equals("HarmonicFunction")) {
            scalarFunction = new HarmonicFunction();
          } else {
            scalarFunction = null;
            throw new Exception("Invalid ScalarFunction Element");
          }
          scalarFunction.setLabel(label);

          // Read "<Amplitude>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Amplitude"));
          if (!(aux == null)) {
            scalarFunction.setAmplitude(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Amplitude>"

          // Read "<PhaseAngle>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "PhaseAngle"));
          if (!(aux == null)) {
            scalarFunction.setPhaseAngle(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<PhaseAngle>"

          // Read "<Period>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Period"));
          if (!(aux == null)) {
            scalarFunction.setPeriod(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Period>"

          // Read "<Frequency>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Frequency"));
          if (!(aux == null)) {
            ((HarmonicFunction) scalarFunction).setFrequency(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Frequency>"

          // Read "<EndAmplitude>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "EndAmplitude"));
          if (!(aux == null)) {
            ((RampFunction) scalarFunction).setEndAmplitude(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<EndAmplitude>"

          // Read "<Duration>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Duration"));
          if (!(aux == null)) {
            ((RampFunction) scalarFunction).setDuration(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Duration>"

          // Read "<FunctionStart>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "FunctionStart"));
          if (!(aux == null)) {
            scalarFunction.setStart(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<FunctionStart>"

          // Read "<FunctionEnd>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "FunctionEnd"));
          if (!(aux == null)) {
            scalarFunction.setEnd(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<FunctionEnd>"
          //Adding this scalar function to the list
          scalarFunctionsList.add(scalarFunction);
        } // end of read each ScalarFunction
      } // end of while (scalarFunctionsIterator.hasNext())
    } else {
      scalarFunctionsList = null;
    } // end of scalarFunctionsElement
    this.scalarFunctionsList = scalarFunctionsList;
    return scalarFunctionsList;
  }

  /**
   * Returns an ArrayList containing the load combinations.
   * @param omElement a child of the XML input file defining the load combinations
   * @param ns the namespace
   * @return the ArrayList containing the load combinations
   */
  public ArrayList<LoadCombination> fillLoadCombinationsFromFile(OMElement omElement, String ns) {

    //Initialization of the load combinations list
    ArrayList<LoadCombination> loadCombinationsList;

    //Set an auxiliary LoadCombination attribute for the identification of a load combination
    LoadCombination loadCombination;
    
    //Set an auxiliary LoadCase attribute
    LoadCase loadCase;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Reading the <LoadCombination>
    OMElement loadCombinationsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.LOAD_COMBINATIONS));
    if (!(loadCombinationsListElement == null)) {
      //Initialization of the LoadCombination list
      loadCombinationsList = new ArrayList<>();
      
      //Reading each child of the load combinations list
      Iterator<OMElement> loadCombinationIterator = loadCombinationsListElement.getChildElements();
      while (loadCombinationIterator.hasNext()) {
        
        OMElement loadCombinationElement = loadCombinationIterator.next();
        // read each LoadCombination
        if (!(loadCombinationElement == null) && (loadCombinationElement.getLocalName().trim().equals(Persistence.LOAD_COMBINATION))) {
          loadCase = null;
          loadCombination = new LoadCombination();
          loadCombination.setLabel(loadCombinationElement.getAttributeValue(new QName(null, "label")).trim());
          // read all LoadCases
          Iterator<OMElement> loadCaseIter = loadCombinationElement.getChildElements();
          while (loadCaseIter.hasNext()) {
            // Read each "<LoadCase ...>"
            aux = loadCaseIter.next();
            if (!(aux == null) && (aux.getLocalName().trim().equals(Persistence.LOAD_CASE))) {
              text = aux.getText().trim();
              loadCase = new LoadCase();
              loadCase.setLabel(aux.getAttributeValue(new QName(null, "loading")).trim());
              loadCase.setIsIncremental(Boolean.parseBoolean(aux.getAttributeValue(new QName(null, "inc")).trim()));
              ListIterator<ScalarFunction> scalarFunctionsList = this.scalarFunctionsList.listIterator();
              while (scalarFunctionsList.hasNext()) {
                ScalarFunction sf = scalarFunctionsList.next();
                if (sf.getLabel().equals(aux.getAttributeValue(new QName(null, Persistence.SCALAR_FUNCTION)))) {
                  loadCase.setScalarFunction(sf);
                }
              }
              loadCombination.add(loadCase);
            } // end of Read each "<LoadCase ...>"
          } // end of while (LoadCaseIter.hasNext()) {
          loadCombinationsList.add(loadCombination);
        } // end of each LoadCombination
      } // end of while (LoadCombinationIter.hasNext()) {
    } else {
      loadCombinationsList = null;
    } // end of LoadCombinationsElement
    this.loadCombinationsList = loadCombinationsList;
    return loadCombinationsList;
  }

  /**
   * Returns the solution.
   * @return the solution
   */
  public Solution getSolution() {
    return solution;
  }

  /**
   * Set the solution.
   * @param solution the solution to set
   */
  public void setSolution(Solution solution) {
    this.solution = solution;
  }

  /**
   * Returns the list of scalar functions.
   * @return the list of scalar functions
   */
  public ArrayList<ScalarFunction> getScalarFunctionsList() {
    return scalarFunctionsList;
  }

  /**
   * Set the list of scalar functions
   * @param scalarFunctions the scalar functions to set
   */
  public void setScalarFunctionsList(ArrayList<ScalarFunction> scalarFunctions) {
    this.scalarFunctionsList = scalarFunctions;
  }

  /**
   * Returns the list of load combinations.
   * @return the list of load combinations
   */
  public ArrayList<LoadCombination> getLoadCombinationsList() {
    return loadCombinationsList;
  }

  /**
   * Set the list of load combinations.
   * @param loadCombinations the load combinations to set
   */
  public void setLoadCombinationsList(ArrayList<LoadCombination> loadCombinations) {
    this.loadCombinationsList = loadCombinations;
  }

  /**
   * Reads the root element from a xml file.
   * @param filename The File Name that will be read
   * @return The xml file root element - an Axiom OMElement object
   * @throws Exception An Exception can be thrown
   */
  public OMElement readXmlFile(String filename) throws Exception {
    // create the parser
    XMLStreamReader parser;
    try {
      // TODO validation
      // Validates The XML file
//      String validationMsg = ValidateSaxStream.validateXmlDataModel("file:///" + filename);
//      if (validationMsg.startsWith("Not validated!")) {
//        Exception e = new Exception(validationMsg);
//        IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
//        IConsole.println("Exception:\n" + e.getMessage());
//        IConsole.setShow(true);
//        IConsole.getConsole().setVisible(true);
//      }
      parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename));

      // create the builder
      StAXOMBuilder builder = new StAXOMBuilder(parser);

      // create the document element to send to the webservice (read from
      // the file)!
      OMElement elem = builder.getDocumentElement();
      return elem;
    } catch (Exception e) {
      IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
      IConsole.println("Exception:\n" + e.getLocalizedMessage());
      IConsole.setShow(true);
      IConsole.getConsole().setVisible(true);
      throw new Exception(e.getLocalizedMessage());
    }
  } // end of readXmlFile
  
  /**
   * Serializes the root OMElement into a XML file.
   * @param resultFile The name of the output file.
   */
  public void serializeTreeIntoXmlDocument(String resultFile) {
    try {
      // setting output properties (indentation and so on...)
      XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
      factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);

      // creating a factory
      OMFactory fac = OMAbstractFactory.getOMFactory();

      // creating a new documentelement
      OMDocument doc = fac.createOMDocument();

      // filling the document (xml header)
      doc.setXMLVersion("1.0");
      // doc.setCharsetEncoding("UTF-8");
      doc.setOMDocumentElement(docOutput);

      // preparing to write the file
      OutputStream os = new FileOutputStream(resultFile);
      XMLStreamWriter writer = factory.createXMLStreamWriter(os);

      // write the xml headers
      doc.serialize(os);
      os.write("\n".getBytes());

      // write the root element
      doc.getOMDocumentElement().serializeAndConsume(writer);

      // close the file
      os.flush();
      os.close();
    } catch (Exception e) {
      System.out.println("Problem serializing The Insane OMElement ");
      System.out.println(e.getLocalizedMessage());
      System.exit(1);
    }
  } // end of serializeTreeIntoXMLDocument

  /**
   * Return the path.
   * @return the path
   */
  public String getPath() {
    return path;
  }

  /**
   * Set the path.
   * @param path the path to set
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * Return the file name.
   * @return the fileName
   */
  public String getFileName() {
    return fileName;
  }

  /**
   * Set the file name.
   * @param fileName the fileName to set
   */
  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  /**
   * Return the sub-path.
   * @return the subPath
   */
  public String getSubPath() {
    return subPath;
  }

  /**
   * Set the sub-path.
   * @param subPath the subPath to set
   */
  public void setSubPath(String subPath) {
    this.subPath = subPath;
  }

  /**
   * Return the extension.
   * @return the extension
   */
  public String getExtension() {
    return extension;
  }

  /**
   * Set the extension.
   * @param extension the extension to set
   */
  public void setExtension(String extension) {
    this.extension = extension;
  }

  @Override
  public void update(Observable o, Object arg) {
    // TODO Auto-generated method stub
    
  }

}
