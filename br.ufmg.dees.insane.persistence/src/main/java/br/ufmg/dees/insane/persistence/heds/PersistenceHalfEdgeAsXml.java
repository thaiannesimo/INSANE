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

package br.ufmg.dees.insane.persistence.heds;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.persistence.Persistence;
import br.ufmg.dees.insane.persistence.ValidateSaxStream;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.HashMap;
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
import org.apache.axiom.om.OMXMLBuilderFactory;
import org.apache.axiom.om.OMXMLParserWrapper;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

/**
 * PersistenceHalfEdgeAsXml class.
 * @author Samuel Silva Penna
 * @since 07/06/2010
 * @version 14/11/2012, last modified December 2012
 */
public class PersistenceHalfEdgeAsXml implements Persistence, Observer, Serializable {

  private static final long serialVersionUID = 1L;

  /** The Model of this persistence. */
  private HalfEdgeDataStructure heModel;

  private HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();

  private static int printSteps = 1;
  private static String path = "";
  private static String fileName = "model";

  // creating the axiom factory
  private static OMFactory fac;

  // creating a namespace
  private static OMNamespace omNs;

  // Creating root element "Insane"
  private static OMElement root;

  /** The OMElement (root xml element=insane) which will be serialized. */
  private static OMElement docOutput;

  /**
   * Initialize this persistence.
   */
  public void init() {
    // creating the axiom factory
    fac = OMAbstractFactory.getOMFactory();
    // creating a namespace
    omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");
    // omNs.
    // Creating root element "Insane"
    root = fac.createOMElement("Insane", "http://www.dees.ufmg.br", null);
    root.declareNamespace(omNs);
    root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
  }

  /**
   * Generates an Insane Model Object from a XML file. The AXIOM (Axis2 api) is used to handle the reading of the xml
   * @param fileName The output file name
   * @throws Exception An Exception can be thrown
   */
  public void fillInsaneFromFile(String fileName) throws Exception {
    // getting the root element: "Insane"
    OMElement root = readXmlFile(fileName);
    PersistenceHalfEdgeAsXml.fileName = fileName;

    // ns= main namespace: needed when finding getFirstChildWithName;
    String ns = root.getNamespace().getNamespaceURI();

    // Read "<Model ...>"
    this.heModel = new HalfEdgeDataStructure();
    FillHedsFromModelData.fillModelFromFile(this.heModel, root, ns);
    OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

    // Read "<Solution ...>"
    FillHedsFromSolutionData.fillSolutionFromFile(this.heModel, root, ns);

    // Read "<ProblemDriver ...>"
    OMElement problemDriverElement = modelElement.getFirstChildWithName(new QName(ns, "ProblemDriver"));
    FillHedsFromProblemDriverData.fillProblemDriverFromFile(this.heModel, problemDriverElement, ns);

    // Read "<GlobalAnalysisModel ...>"
    OMElement globalAnlModelElement = modelElement.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel"));
    FillHedsFromAnalysisModelData.fillGlobalAnalysisModelFromFile(this.heModel, globalAnlModelElement, ns);

    FillHedsFromNodesData.fillNodesListFromFile(heModel, this.verticesMap, modelElement, ns);

    // Read "<MaterialList ...>"
    OMElement matListElement = modelElement.getFirstChildWithName(new QName(ns, "MaterialList"));
    FillHedsFromMaterialsData.fillMaterialsListFromFile(heModel, matListElement, ns);

    // Read "<DegenerationList ...>"
    OMElement degenerationListElement = modelElement.getFirstChildWithName(new QName(ns, "DegenerationList"));
    FillHedsFromDegenerationsData.fillDegenerationsListFromFile(heModel, degenerationListElement, ns);

    // Read "<ElementList ...>"
    OMElement elementListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
    FillHedsFromElementsData.fillElementsListFromFile(heModel, verticesMap, elementListElement, ns);

    FillHedsFromElementLayersData.fillElementsLayersListFromFile(heModel, verticesMap, elementListElement, ns);

    // Read "<DiscontinuityList ...>"
    OMElement discontinuityListElement = modelElement.getFirstChildWithName(new QName(ns, "DiscontinuityList"));
    FillHedsFromDiscontinuitiesData.fillDiscontinuitiesListFromFile(heModel, discontinuityListElement, ns);

    OMElement crackNodesListElement = modelElement.getFirstChildWithName(new QName(ns, "CrackNodes"));
    FillHedsFromCrackNodesPathData.fillCrackNodesPathFromFile(heModel, crackNodesListElement, ns);
    
    FillHedsFromLoadingsData.fillLoadingsFromFile(heModel, root, ns);
  }

  // ***********************************************************************************************************

  // END OF
  // FILLMODELFROMFILE**********************************************************

  // ***********************************************************************************************************

  /**
   * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api) is used to handle the creation of the xml.
   */
  public void fillFileFromModelOutputData() {

  }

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
      doc.setCharsetEncoding("UTF-8");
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
   * This method is actioned by Observable class when any insane parameters changes. The "newdir" indicates the full
   * path to the result file.
   * @param o observable
   * @param arg object
   */
  public void update(Observable o, Object arg) {

  } // end of update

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
      // Validates The XML file
      String validationMsg = ValidateSaxStream.validateXml("file:///" + filename);
      if (validationMsg.startsWith("Not validated!")) {
        throw new Exception(validationMsg);
      }
      parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename));

      // create the builder
      OMXMLParserWrapper builder = OMXMLBuilderFactory.createStAXOMBuilder(parser);
      // todo: discover how to use schema with this parser
      // load a W3C XML Schema Schema schema = schemaFac.newSchema(new File("myschema.xsd"));

      // create the document element to send to the webservice (read from the file)!
      OMElement elem = builder.getDocumentElement();
      // docElement=builder.getDocument();
      return elem;
    } catch (Exception e) {
      throw new Exception(e.getLocalizedMessage());
    }
  } // end of readXmlFile

  /**
   * Returns the path.
   * @return the path
   */
  public static String getPath() {
    return path;
  }

  /**
   * Sets the path.
   * @param path the path to set
   */
  public static void setPath(String path) {
    PersistenceHalfEdgeAsXml.path = path;
  }

  /**
   * Returns the fileName.
   * @return the fileName
   */
  public static String getFileName() {
    return fileName;
  }

  /**
   * Sets the fileName.
   * @param fileName the fileName to set
   */
  public static void setFileName(String fileName) {
    PersistenceHalfEdgeAsXml.fileName = fileName;
  }

  /**
   * The method return the getPrintSteps.
   * @return the printSteps
   */
  public static int getPrintSteps() {
    return printSteps;
  }

  /**
   * The method sets the int.
   * @param printSteps the printSteps to set
   */
  public static void setPrintSteps(int printSteps) {
    PersistenceHalfEdgeAsXml.printSteps = printSteps;
  }

  /**
   * Return the HalfEdgeDataStructure.
   * @return the heModel the HalfEdgeDataStructure.
   */
  public HalfEdgeDataStructure getHeModel() {
    return heModel;
  }

  /**
   * Set the HalfEdgeDataStructure to heModel.
   * @param heModel the heModel to set
   */
  public void setHeModel(HalfEdgeDataStructure heModel) {
    this.heModel = heModel;
  }

}
