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

import java.util.Iterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;

import br.ufmg.dees.insane.persistence.pdfreport.PdfReportTools;

/**
 * A class to create a pdf report file from a INSANE xml file for the model nodes.
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public class NodesPdfReport {

  private Document doc;
  private String xmlFile;

  /**
   * Constructs an instance of NodesPDFReport and initializes the fields.
   * @param xmlFile The xml file name
   * @param doc The document
   */
  public NodesPdfReport(Document doc, String xmlFile) {
    this.doc = doc;
    this.xmlFile = xmlFile;
  }

  /**
   * Creates the document.
   * @return The document
   */
  @SuppressWarnings("rawtypes")
  public Document getDoc() {
    try {
      Phrase inputInfo = new Phrase();
      Chunk inputTitle = new Chunk("NODE DATA"); // 0 spaces
      inputTitle.setFont(PdfReportTools.boldFont());
      inputInfo.add(inputTitle);
      inputInfo.add(Chunk.NEWLINE);
      OMElement root = PdfReportTools.readXmlFile(this.xmlFile);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      // Read "<NodeList ...>"
      OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
      if (!(nodeListElement == null)) {
        Iterator nodeListIter = nodeListElement.getChildElements();
        while (nodeListIter.hasNext()) {
          OMElement nodeNode = (OMElement) nodeListIter.next();
          // read each Node
          if (!(nodeNode == null) && (nodeNode.getLocalName().trim().equals("Node"))) {
            inputInfo.add(this.printTitle(nodeNode));
            PdfPTable tableNodevalues = null;
            OMElement coordNode = nodeNode.getFirstChildWithName(new QName(ns, "Coord"));
            if (!(coordNode == null)) {
              inputInfo.add(this.getNodeCoordinates(coordNode));
            }
            OMElement valuesNode = nodeNode.getFirstChildWithName(new QName(ns, "NodeValues"));
            if (!(valuesNode == null)) {
              tableNodevalues = PdfReportTools.getTable(valuesNode);
            }
            inputInfo.add(tableNodevalues);
            inputInfo.add(Chunk.NEWLINE);
          }
        }
      }
      inputInfo.add(Chunk.NEWLINE);
      doc.add(inputInfo);
    } catch (Exception e) {
      System.out.println("Error in NodesPDFReport->getDoc(): " + e.getMessage());
    }
    return doc;
  }

  /**
   * Sets the doc.
   * @param doc The doc to set
   */
  public void setDoc(Document doc) {
    this.doc = doc;
  }

  /**
   * Returns the xmlFile.
   * @return the xmlFile
   */
  public String getXmlFile() {
    return xmlFile;
  }

  /**
   * setXmlFile.
   * @param xmlFile The xmlFile to set.
   */
  public void setXmlFile(String xmlFile) {
    this.xmlFile = xmlFile;
  }

  /**
   * Creates a text with the coordinates of a node.
   * @param o The axiom xml node
   * @return A text with the coordinates of a node.
   */
  private Chunk getNodeCoordinates(OMElement o) {
    String text = o.getText();
    StringTokenizer stk = new StringTokenizer(text, " ");
    text = "\nNode Coordinates: \t";
    int cont = stk.countTokens();
    switch (cont) {
      case 1:
        text += "X = " + stk.nextToken().trim() + "; ";
        break;

      case 2:
        text += "X = " + stk.nextToken().trim() + "; ";
        text += "Y = " + stk.nextToken().trim() + "; ";
        break;

      case 3:
        text += "X = " + stk.nextToken().trim() + "; ";
        text += "Y = " + stk.nextToken().trim() + "; ";
        text += "Z = " + stk.nextToken().trim() + "; ";
        break;

      default:
        break;
    }
    Chunk coords = new Chunk(text);
    coords.setFont(PdfReportTools.normalFont());
    return coords;
  }

  /**
   * Creates a text with the label of a node.
   * @param node The axiom xml node
   * @return A text with the label of a node.
   */
  private Chunk printTitle(OMElement node) {
    String text = "\nNode Name = \t" + node.getAttributeValue(new QName(null, "label")).trim();
    Chunk inputLabel = new Chunk(text);
    inputLabel.setFont(PdfReportTools.normalFont());
    return inputLabel;
  }

}