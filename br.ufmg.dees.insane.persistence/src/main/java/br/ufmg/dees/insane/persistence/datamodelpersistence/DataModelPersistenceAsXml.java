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

import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;

import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

import br.ufmg.dees.insane.persistence.ValidateSaxStream;
import br.ufmg.dees.insane.util.io.IConsole;

/**
 * A class for the persistence of a data model, composed by a physical model, 
 * a solution, and a set of parameters for the discretization procedure of 
 * the physical model.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class DataModelPersistenceAsXml {
  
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
  private String extension = ".dtm";
  
  /**
   * A data model.
   */
  private DataModel dataModel;

  /**
   * Default empty constructor.
   */
  public DataModelPersistenceAsXml() {
    // TODO Auto-generated constructor stub
  }
  
  /**
   * Fills the data model from an input file.
   * @param path the path of the input file
   */
  public void fillDataModelFromFile(String path) {
    
    try {
      
      OMElement root = readXmlFile(path);
      String ns = root.getNamespace().getNamespaceURI();

      //Read the <Solution>
      OMElement solutionElement = root.getFirstChildWithName(new QName(ns, "Solution"));
      this.dataModel.setSolution(Persistence.fillSolutionFromFile(solutionElement, ns));

      //Read the <PhysicalModel>
      OMElement physicalModelElement = root.getFirstChildWithName(new QName(ns, "PhysicalModel"));
      this.dataModel.setPhysicalModel(Persistence.fillPhysicalModelFromFile(solutionElement, ns));
      
    } catch (Exception e) {
      // TODO: handle exception
    }
    
  }

  /**
   * Returns the data model.
   * @return the data model
   */
  public DataModel getDataModel() {
    return dataModel;
  }

  /**
   * Set the data model.
   * @param dataModel the data model to set
   */
  public void setDataModel(DataModel dataModel) {
    this.dataModel = dataModel;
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
      // Validates The XML file
      String validationMsg = ValidateSaxStream.validateXmlDataModel("file:///" + filename);
      if (validationMsg.startsWith("Not validated!")) {
        Exception e = new Exception(validationMsg);
        IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
        IConsole.println("Exception:\n" + e.getMessage());
        IConsole.setShow(true);
        IConsole.getConsole().setVisible(true);
      }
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

}
