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
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;

import br.ufmg.dees.insane.persistence.documentation.MaterialDocumentation;
import br.ufmg.dees.insane.persistence.pdfreport.PdfReportTools;

/**
 * A class to create a pdf report file from a INSANE xml file for any type of material.
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public class MaterialsPdfReport {
  private Document doc;
  private String xmlFile;

  /**
   * Constructs an instance of MaterialsPDFReport and initializes the fields.
   * @param xmlFile The xml file name
   * @param doc The document
   */
  public MaterialsPdfReport(Document doc, String xmlFile) {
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
      Chunk inputTitle = new Chunk("MATERIAL DATA"); // 0 spaces
      inputTitle.setFont(PdfReportTools.boldFont());
      inputInfo.add(inputTitle);
      inputInfo.add(Chunk.NEWLINE);
      OMElement root = PdfReportTools.readXmlFile(this.xmlFile);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      // Read "<MaterialList ...>"
      OMElement materialListElement = modelElement.getFirstChildWithName(new QName(ns, "MaterialList"));
      if (!(materialListElement == null)) {
        Iterator materialListIter = materialListElement.getChildElements();
        while (materialListIter.hasNext()) {
          OMElement materialNode = (OMElement) materialListIter.next();
          // read each Material
          if (!(materialNode == null) && (materialNode.getLocalName().trim().equals("Material"))) {
            PdfPTable tableMat = new PdfPTable(2);
            String className = materialNode.getAttributeValue(new QName(null, "class")).trim();
            tableMat = PdfReportTools.getTable(materialNode);
            inputInfo.add(new Chunk(MaterialDocumentation.getMaterialDescriptionAsEnumeration(className)));
            inputInfo.add(tableMat);
            inputInfo.add(Chunk.NEWLINE);
          }
        }
      }
      inputInfo.add(Chunk.NEWLINE);
      doc.add(inputInfo);
    } catch (Exception e) {
      System.out.println("Error in MaterialsPDFReport->getDoc(): " + e.getMessage());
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
}
