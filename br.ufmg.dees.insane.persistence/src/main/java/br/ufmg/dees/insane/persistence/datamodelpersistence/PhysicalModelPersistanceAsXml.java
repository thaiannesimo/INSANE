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

import java.io.File;
import java.io.FileInputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ListIterator;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.io.IConsole;

/**
 * A class for the persistence of a physical model, composed by an half-edge data structure, 
 * defining its geometry, a set of attributes and a set of loadings and restraints defined on 
 * the geometry. 
 * <p>
 * Writing:
 * At the moment, in the writing phase, this class is limited to the persistence of the sole 
 * half-edge data structure, since attributes and loadings can't be defined on the geometry yet. 
 * <p>
 * Reading:
 * When reading the xml file, this class should fill both the PhysicalModel and the proper DataManager.
 * The DataManager will process the PhysicalModel in order to create a discrete model (Model).
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PhysicalModelPersistanceAsXml {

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
   * The half-edge data structure defining this physical model.
   */
  private HalfEdgeDataStructure heds;

  /**
   * The file path.
   */
  private String path;

  /**
   * The file name.
   */
  private String name;

  /**
   * The file extension.
   */
  private String extension = ".xml";

  /**
   * Default empty constructor.
   */
  public PhysicalModelPersistanceAsXml() {
  }

  /**
   * Construct this class and set the half-edge data structure and the 
   * file path.
   * @param heds the half-edge data structure
   * @param path the file path
   */
  public PhysicalModelPersistanceAsXml(HalfEdgeDataStructure heds, String path) {
    super();
    this.heds = heds;
    this.path = path;
  }

  /**
   * Initializes the physical model persistence.
   */
  public void init() {
    // creating the axiom factory
    fac = OMAbstractFactory.getOMFactory();
    // creating a name space
    omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");
    // omNs.
    // Creating root element "InsanePhysicalModel"
    root = fac.createOMElement("InsanePhysicalModel", "http://www.dees.ufmg.br", null);
    root.declareNamespace(omNs);
    root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    //    root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
    /* TODO See the proper validation scheme*/
  }

  /**
   * Reads the xml input file and fills the PhysicalModel and the DataManager.
   * @param file the input xml file
   */
  public void fillInsaneFromFile(String path) {

    try {
      OMElement root = readXmlFile(path);
      String ns = root.getNamespace().getNamespaceURI();

      //Read the <Solution>
      OMElement solutionElement = root.getFirstChildWithName(new QName(ns, "Solution"));
      this.fillSolutionFromFile(solutionElement, ns);

      //Read the <PhysicalModel>
      OMElement physicalModelElement = root.getFirstChildWithName(new QName(ns, "PhysicalModel"));
      this.fillPhysicalModelFromFile(solutionElement, ns);

    } catch (Exception e) {
      // TODO: handle exception
    }


  }

  /**
   * Fill an xml file from the physical model data.
   */
  public void fillFileFromPhysicalModel() {

    //Init the persistence
    init();
    //Set the new file to be filled
    File newPath = new File(path);

    //Fill the file from the half-edge data structure
    this.fillFileFromHeds();
  }

  /**
   * Fill the file from the half-edge data structure.
   */
  private void fillFileFromHeds() {

    // Creating format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    //    fmt.applyPattern("0.000E00");

    //The vertices list
    OMElement elmVerticesList = fac.createOMElement("VerticesList", "http://www.dees.ufmg.br", null);
    ListIterator<Vertex> vertices = this.heds.getVerticesList().listIterator();
    Vertex vertex;
    while (vertices.hasNext()) {

      //The vertex
      vertex = vertices.next();

      //Creating the element "Vertex"
      OMElement elmVertex = fac.createOMElement("Vertex", "http://www.dees.ufmg.br", null);
      //Label
      elmVertex.addAttribute("label", "" + vertex.getId(), null);
      //Coordinates
      OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
      elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(vertex.getCoords().getX()))));
      elmCoord.addChild(fac.createOMText(" "));
      elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(vertex.getCoords().getY()))));
      elmCoord.addChild(fac.createOMText(" "));
      elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(vertex.getCoords().getZ()))));
      elmVertex.addChild(elmCoord);

      elmVerticesList.addChild(elmVertex);
    }

  }

  /**
   * Return the half-edge data structure defining this physical model.
   * @return the half-edge data structure defining this physical model
   */
  public HalfEdgeDataStructure getHeds() {
    return heds;
  }

  /**
   * Set the half-edge data structure defining this physical model.
   * @param heds the half-edge data structure to set
   */
  public void setHeds(HalfEdgeDataStructure heds) {
    this.heds = heds;
  }

  /**
   * Returns the file path.
   * @return the file path
   */
  public String getPath() {
    return path;
  }

  /**
   * Set the file path.
   * @param path the file path to set
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * Returns the file name.
   * @return the file name
   */
  public String getName() {
    return name;
  }

  /**
   * Set the file name.
   * @param name the file name to set
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Returns the extension of the file.
   * @return the extension of the file
   */
  public String getExtension() {
    return extension;
  }

  /**
   * Set the extension of the file.
   * @param extension the extension to set
   */
  public void setExtension(String extension) {
    this.extension = extension;
  }

  private OMElement readXmlFile(String filename) throws Exception {
    // create the parser
    XMLStreamReader parser;
    try {
      // Validates The XML file
      //      String validationMsg = ValidateSaxStream.validateXml("file:///" + filename);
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

      OMElement elem = builder.getDocumentElement();

      return elem;
    } catch (Exception e) {
      //      IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
      //      IConsole.println("Exception:\n" + e.getLocalizedMessage());
      //      IConsole.setShow(true);
      //      IConsole.getConsole().setVisible(true);
      //      throw new Exception(e.getLocalizedMessage());
      throw new Exception();
    }
  }

  private void fillSolutionFromFile(OMElement omElement, String ns) {

  }

  private void fillPhysicalModelFromFile(OMElement omElement, String ns) {

    //Read the <HalfEdgeDataStructure>
    OMElement hedsElement = omElement.getFirstChildWithName(new QName(ns, "HalfEdgeDataStructure"));
    this.fillHedsFromFile(hedsElement, ns);

    //Read the <Attributes>
    OMElement attributesElement = omElement.getFirstChildWithName(new QName(ns, "Attributes"));
    this.fillAttributesFromFile(attributesElement, ns);

  }

  private void fillHedsFromFile(OMElement omElement, String ns) {


  }

  private void fillAttributesFromFile(OMElement omElement, String ns) {

  }

}
