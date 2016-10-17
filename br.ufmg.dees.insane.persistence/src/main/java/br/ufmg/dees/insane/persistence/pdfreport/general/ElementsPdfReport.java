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

package br.ufmg.dees.insane.persistence.pdfreport.general;

import br.ufmg.dees.insane.persistence.pdfreport.PdfReportTools;

import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;

import org.apache.axiom.om.OMElement;

import java.util.ArrayList;
import java.util.Iterator;

import javax.xml.namespace.QName;

/**
 * A class to create a pdf report file from a INSANE xml file for any type of
 * finite element.
 * 
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public class ElementsPdfReport {

  private Document doc;
  private String xmlFile;

  /**
   * Constructs an instance of ElementsPDFReport and initializes the fields.
   * 
   * @param xmlFile The xml file name
   * @param doc The document
   */
  public ElementsPdfReport(Document doc, String xmlFile) {
    super();
    this.doc = doc;
    this.xmlFile = xmlFile;
  }

  /**
   * Creates the document.
   * 
   * @return The document
   */
  @SuppressWarnings("rawtypes")
  public Document getDoc() {
    try {
      OMElement root = PdfReportTools.readXmlFile(this.xmlFile);
      String ns = root.getNamespace().getNamespaceURI();
      Phrase inputInfo = new Phrase();
      Chunk inputTitle = new Chunk("ELEMENT DATA"); // 0 spaces
      inputTitle.setFont(PdfReportTools.boldFont());
      inputInfo.add(inputTitle);
      inputInfo.add(Chunk.NEWLINE);
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      // Read "<ElementList ...>"
      OMElement elementListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
      if (!(elementListElement == null)) {
        Iterator elementListIter = elementListElement.getChildElements();
        while (elementListIter.hasNext()) {
          OMElement elementNode = (OMElement) elementListIter.next();
          // read each Element
          if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("Element"))) {
            // report title
            inputInfo.add(this.printTitle(elementNode));
            inputInfo.add(this.printIncidence(elementNode, ns));
            inputInfo.add(Chunk.NEWLINE);

            // report node values
            inputInfo.add(Chunk.NEWLINE);
            inputInfo.add(new Chunk("ELEMENT NODE DATA"));
            inputInfo.add(Chunk.NEWLINE);
            // report node internal variable
            inputInfo.add(new Chunk("Internal Variables"));
            inputInfo.add(this.printNodalInternalVariable(elementNode, ns));
            inputInfo.add(Chunk.NEWLINE);
            // report node dual internal variable
            inputInfo.add(new Chunk("Dual Internal Variables"));
            inputInfo.add(this.printNodalDualVariable(elementNode, ns));
            inputInfo.add(Chunk.NEWLINE);

            // report internal point values
            inputInfo.add(Chunk.NEWLINE);
            inputInfo.add(new Chunk("ELEMENT INTERNAL POINT DATA"));
            inputInfo.add(Chunk.NEWLINE);
            inputInfo.add(new Chunk("Coordinates"));
            inputInfo.add(this.printGaussCoordinates(elementNode, ns));
            inputInfo.add(Chunk.NEWLINE);
            // report internal point dual internal variable
            inputInfo.add(new Chunk("Internal Variables"));
            inputInfo.add(this.printGaussInternalVariable(elementNode, ns));
            inputInfo.add(Chunk.NEWLINE);
            // report internal point dual internal variable
            inputInfo.add(new Chunk("Dual Internal Variables"));
            inputInfo.add(this.printGaussDualInternalVariable(elementNode, ns));
            inputInfo.add(Chunk.NEWLINE);
          }
        }
      }
      inputInfo.add(Chunk.NEWLINE);
      doc.add(inputInfo);
    } catch (Exception e) {
      System.out.println("Error in ElementsPDFReport->getDoc(): " + e.getMessage());
    }
    return doc;
  }

  /**
   * @param doc The doc to set
   */
  public void setDoc(Document doc) {
    this.doc = doc;
  }

  /**
   * @return the xmlFile
   */
  public String getXmlFile() {
    return xmlFile;
  }

  /**
   * @param xmlFile The xmlFile to set.
   */
  public void setXmlFile(String xmlFile) {
    this.xmlFile = xmlFile;
  }

  /**
   * Creates a text with the element incidence.
   * 
   * @param node The axiom xml node
   * @param nameSpace The name space
   * @return A text with the element incidence.
   */
  private Chunk printIncidence(OMElement node, String nameSpace) {
    OMElement incidenceNode = node.getFirstChildWithName(new QName(nameSpace, "Incidence"));
    if (!(incidenceNode == null)) {
      String text = "\n" + incidenceNode.getLocalName() + ": " + incidenceNode.getText();
      return new Chunk(text);
    } else {
      return null;
    }
  }

  /**
   * Creates a text with the label and element type.
   * 
   * @param node The axiom xml node
   * @return A text with the the label and element type.
   */
  private Chunk printTitle(OMElement node) {
    String text = "\nElement Name = \t" + node.getAttributeValue(new QName(null, "label")).trim();
    text += "\nElement Type = \t" + node.getAttributeValue(new QName(null, "class")).trim();
    Chunk inputLabel = new Chunk(text);
    inputLabel.setFont(PdfReportTools.normalFont());
    return inputLabel;
  }

  /**
   * Creates a table with the dual variable (ex. stress) of the element nodes.
   * 
   * @param node The axiom xml node
   * @param ns The name space
   * @return A text with the dual variable (ex. stress) of the element nodes.the
   *         dual variable (ex. stress) of the element nodes.
   */
  @SuppressWarnings("rawtypes")
  private PdfPTable printNodalDualVariable(OMElement node, String ns) {
    ArrayList<String> titles = new ArrayList<String>();
    ArrayList<OMElement> contents = new ArrayList<OMElement>();
    OMElement internalDualVarNode = node.getFirstChildWithName(new QName(ns, "ElementInternalValues"));
    OMElement dualLabels = internalDualVarNode.getFirstChildWithName(new QName(ns, "DualIntVarLabels"));
    String text;
    PdfPTable tableElementvalues = null;
    if (!(dualLabels == null)) {
      titles.add("DUAL INTERNAL VARIABLE");
      contents.add(dualLabels);
      OMElement elementNodeValuesNode = node.getFirstChildWithName(new QName(ns, "ElementNodeValues"));
      if (!(elementNodeValuesNode == null)) {
        Iterator elementNodeValueIter = elementNodeValuesNode.getChildElements();
        while (elementNodeValueIter.hasNext()) {
          OMElement nodeNode = (OMElement) elementNodeValueIter.next();
          if (!(nodeNode == null)) {
            text = "Node " + nodeNode.getAttributeValue(new QName(null, "label")).trim();
            titles.add(text);
            contents.add(nodeNode.getFirstChildWithName(new QName(ns, "NodalGeneralizedStresses")));
          }
        }
      }
    }
    tableElementvalues = PdfReportTools.getTable(titles, contents);
    return tableElementvalues;
  }

  /**
   * Creates a table with the internal variable (ex. strain) of the element
   * nodes.
   * 
   * @param node The axiom xml node
   * @param ns The name space
   * @return A text with the internal variable (ex. strain) of the element
   *         nodes.the dual variable (ex. stress) of the element nodes.
   */
  @SuppressWarnings("rawtypes")
  private PdfPTable printNodalInternalVariable(OMElement node, String ns) {
    ArrayList<String> titles = new ArrayList<String>();
    ArrayList<OMElement> contents = new ArrayList<OMElement>();
    OMElement internalDualVarNode = node.getFirstChildWithName(new QName(ns, "ElementInternalValues"));
    OMElement dualLabels = internalDualVarNode.getFirstChildWithName(new QName(ns, "IntVarLabels"));
    String text;
    if (!(dualLabels == null)) {
      titles.add("INTERNAL VARIABLE");
      contents.add(dualLabels);
      OMElement elementNodeValuesNode = node.getFirstChildWithName(new QName(ns, "ElementNodeValues"));
      if (!(elementNodeValuesNode == null)) {
        Iterator elementNodeValueIter = elementNodeValuesNode.getChildElements();
        while (elementNodeValueIter.hasNext()) {
          OMElement nodeNode = (OMElement) elementNodeValueIter.next();
          if (!(nodeNode == null)) {
            text = "Node " + nodeNode.getAttributeValue(new QName(null, "label")).trim();
            titles.add(text);
            contents.add(nodeNode.getFirstChildWithName(new QName(ns, "NodalGeneralizedStrains")));
          }
        }
      }
    }
    PdfPTable tableElementvalues = PdfReportTools.getTable(titles, contents);
    return tableElementvalues;
  }

  /**
   * Creates a table with the dual variable (ex. stress) of the element internal
   * points.
   * 
   * @param node The axiom xml node
   * @param ns The name space
   * @return A text with the dual variable (ex. stress) of the element nodes.the
   *         dual variable (ex. stress) of the element internal points.
   */
  @SuppressWarnings("rawtypes")
  private PdfPTable printGaussDualInternalVariable(OMElement node, String ns) {
    ArrayList<String> titles = new ArrayList<String>();
    ArrayList<OMElement> contents = new ArrayList<OMElement>();
    OMElement internalDualVarNode = node.getFirstChildWithName(new QName(ns, "ElementInternalValues"));
    OMElement dualLabels = internalDualVarNode.getFirstChildWithName(new QName(ns, "DualIntVarLabels"));
    String text;
    if (!(dualLabels == null)) {
      titles.add("DUAL INTERNAL VARIABLE");
      contents.add(dualLabels);
      OMElement elementDegValuesNode = node.getFirstChildWithName(new QName(ns, "ElmDegenerationList"));
      if (!(elementDegValuesNode == null)) {
        Iterator elementDegValueIter = elementDegValuesNode.getChildElements();
        while (elementDegValueIter.hasNext()) {
          OMElement nodeNode = (OMElement) elementDegValueIter.next();
          if (!(nodeNode == null)) {
            text = nodeNode.getAttributeValue(new QName(null, "label")).trim();
            titles.add(text);
            contents.add(nodeNode.getFirstChildWithName(new QName(ns, "GeneralizedStresses")));
          }
        }
      }
    }
    PdfPTable tableElementvalues = PdfReportTools.getTable(titles, contents);
    return tableElementvalues;
  }

  /**
   * Creates a table with the internal variable (ex. strain) of the element
   * internal points.
   * 
   * @param node The axiom xml node
   * @param ns The name space
   * @return A text with the internal variable (ex. strain) of the element
   *         nodes.the dual variable (ex. stress) of the element internal
   *         points.
   */
  @SuppressWarnings("rawtypes")
  private PdfPTable printGaussInternalVariable(OMElement node, String ns) {
    ArrayList<String> titles = new ArrayList<String>();
    ArrayList<OMElement> contents = new ArrayList<OMElement>();
    OMElement internalVarNode = node.getFirstChildWithName(new QName(ns, "ElementInternalValues"));
    OMElement intVarLabels = internalVarNode.getFirstChildWithName(new QName(ns, "IntVarLabels"));
    String text;
    if (!(intVarLabels == null)) {
      titles.add("INTERNAL VARIABLE");
      contents.add(intVarLabels);
      OMElement elementGaussValuesNode = node.getFirstChildWithName(new QName(ns, "ElmDegenerationList"));
      if (!(elementGaussValuesNode == null)) {
        Iterator elementGaussValueIter = elementGaussValuesNode.getChildElements();
        while (elementGaussValueIter.hasNext()) {
          OMElement nodeNode = (OMElement) elementGaussValueIter.next();
          if (!(nodeNode == null)) {
            text = nodeNode.getAttributeValue(new QName(null, "label")).trim();
            titles.add(text);
            contents.add(nodeNode.getFirstChildWithName(new QName(ns, "GeneralizedStrains")));
          }
        }
      }
    }
    PdfPTable tableElementvalues = PdfReportTools.getTable(titles, contents);
    return tableElementvalues;
  }

  /**
   * Creates a table with the element internal point coordinates.
   * 
   * @param node The axiom xml node
   * @param ns The name space
   * @return A text with the element internal point coordinates.
   */
  @SuppressWarnings("rawtypes")
  private PdfPTable printGaussCoordinates(OMElement node, String ns) {
    ArrayList<String> titles = new ArrayList<String>();
    ArrayList<OMElement> contents = new ArrayList<OMElement>();
    OMElement internalVarNode = node.getFirstChildWithName(new QName(ns, "ElmDegenerationList"));
    String text;
    if (!(internalVarNode == null)) {
      Iterator elementGaussValueIter = internalVarNode.getChildElements();
      while (elementGaussValueIter.hasNext()) {
        OMElement nodeNode = (OMElement) elementGaussValueIter.next();
        if (!(nodeNode == null)) {
          text = nodeNode.getAttributeValue(new QName(null, "label")).trim();
          titles.add(text);
          contents.add(nodeNode.getFirstChildWithName(new QName(ns, "IPCoord")));
        }
      }
    }
    PdfPTable tableElementvalues = PdfReportTools.getTable(titles, contents);
    return tableElementvalues;
  }

}
