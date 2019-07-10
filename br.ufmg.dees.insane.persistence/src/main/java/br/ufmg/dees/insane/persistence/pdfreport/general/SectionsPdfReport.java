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

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;

import br.ufmg.dees.insane.persistence.pdfreport.PdfReportTools;

/**
 * A class to create a pdf report file from a INSANE xml file for any type of cross section.
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public class SectionsPdfReport {

  private Document doc;
  private String xmlFile;

  /**
   * Constructs an instance of SectionsPDFReport and initializes the fields.
   * @param xmlFile The xml file name
   * @param doc The document
   */
  public SectionsPdfReport(Document doc, String xmlFile) {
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
      Chunk inputTitle = new Chunk("CROSS SECTION DATA"); // 0 spaces
      inputTitle.setFont(PdfReportTools.boldFont());
      inputInfo.add(inputTitle);
      inputInfo.add(Chunk.NEWLINE);
      OMElement root = PdfReportTools.readXmlFile(this.xmlFile);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      // Read "<DegenerationList ...>"
      OMElement degenerationListElement = modelElement.getFirstChildWithName(new QName(ns, "DegenerationList"));
      if (!(degenerationListElement == null)) {
        Iterator degenerationListIter = degenerationListElement.getChildElements();
        while (degenerationListIter.hasNext()) {
          OMElement degenerationNode = (OMElement) degenerationListIter.next();
          // read each Degeneration
          if (!(degenerationNode == null) && (degenerationNode.getLocalName().trim().equals("Degeneration"))) {
            inputInfo.add(this.printTitle(degenerationNode));
            PdfPTable tableCSs = new PdfPTable(2);
            tableCSs.setHorizontalAlignment(Element.ALIGN_LEFT);
            tableCSs.setWidthPercentage(2 * 16);
            tableCSs = PdfReportTools.getTable(degenerationNode);
            inputInfo.add(tableCSs);
            inputInfo.add(Chunk.NEWLINE);
          }
        }
      }
      inputInfo.add(Chunk.NEWLINE);
      doc.add(inputInfo);
    } catch (Exception e) {
      System.out.println("Error in SectionsPDFReport->getDoc(): " + e.getMessage());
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
   * Creates a text with the label, section type and section properties.
   * @param node The axiom xml node
   * @return A text with the label, section type and section properties.
   */
  private Chunk printTitle(OMElement node) {
    String text = "\nSection Name = \t" + node.getAttributeValue(new QName(null, "label")).trim();
    text += "\nSection Type = \t" + node.getAttributeValue(new QName(null, "class")).trim();
    text += "\nSection Properties:";
    Chunk inputLabel = new Chunk(text);
    inputLabel.setFont(PdfReportTools.normalFont());
    return inputLabel;
  }

}
