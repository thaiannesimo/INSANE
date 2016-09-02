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

package br.ufmg.dees.insane.persistence.pdfreport.framed;

import br.ufmg.dees.insane.persistence.XMLTools;
import br.ufmg.dees.insane.persistence.pdfreport.PdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.PdfReportTools;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.itextpdf.text.Chunk;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;

import org.apache.axiom.om.OMElement;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

/**
 * A class to create a pdf report file from a INSANE xml file for a framed
 * model.
 * 
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public abstract class FramedModelPdfReport extends PdfReport {

  private ArrayList<OMElement> materials;
  private ArrayList<OMElement> sections;
  private ArrayList<OMElement> nodes;
  private ArrayList<OMElement> elements;

  /**
   * Constructs an instance of PDFReport for a framed model and initializes the
   * xml root and name space.
   * 
   * @param xmlFile The xml file name
   * @param pdfFile The report pdf file
   */
  public FramedModelPdfReport(String xmlFile, String pdfFile) {
    super(xmlFile, pdfFile);
    this.readMaterials();
    this.readSections();
    this.readNodes();
    this.readElements();
  }

  /**
   * Constructs an instance of PDFReport for framed model and initializes the
   * xml root and name space.
   * 
   * @param xmlFile The xml file name
   */
  public FramedModelPdfReport(String xmlFile) {
    super(xmlFile);
    this.readMaterials();
    this.readSections();
    this.readNodes();
    this.readElements();
  }

  /**
   * @return the displacementLabels
   */
  protected abstract String[] getDisplacementLabels();

  /**
   * @return the displacementLabels
   */
  protected abstract String[] getForceLabels();

  /**
   * @return the displacementLabels
   */
  protected abstract String[] getSectionLabels();

  /**
   * @return the materials
   */
  protected ArrayList<OMElement> getMaterials() {
    return materials;
  }

  /**
   * @param materials the materials to set
   */
  protected void setMaterials(ArrayList<OMElement> materials) {
    this.materials = materials;
  }

  /**
   * @return the sections
   */
  protected ArrayList<OMElement> getSections() {
    return sections;
  }

  /**
   * @param sections the sections to set
   */
  protected void setSections(ArrayList<OMElement> sections) {
    this.sections = sections;
  }

  /**
   * @return the nodes
   */
  protected ArrayList<OMElement> getNodes() {
    return nodes;
  }

  /**
   * @param nodes the nodes to set
   */
  protected void setNodes(ArrayList<OMElement> nodes) {
    this.nodes = nodes;
  }

  /**
   * @return the elements
   */
  protected ArrayList<OMElement> getElements() {
    return elements;
  }

  /**
   * @param elements the elements to set
   */
  protected void setElements(ArrayList<OMElement> elements) {
    this.elements = elements;
  }

  /**
   * Reads all materials from xml file.
   */
  protected void readMaterials() {
    OMElement modelElement = this.getRoot().getFirstChildWithName(new QName(this.getNs(), "Model"));
    OMElement materialsElement = modelElement
        .getFirstChildWithName(new QName(this.getNs(), "MaterialList"));
    ArrayList<OMElement> materials = XMLTools.getAllElasticMaterialFromXML(materialsElement);
    this.setMaterials(materials);
  }

  /**
   * Reads all prescribe cross sections from xml file.
   */
  protected void readSections() {
    OMElement modelElement = this.getRoot().getFirstChildWithName(new QName(this.getNs(), "Model"));
    OMElement sectionsElement = modelElement
        .getFirstChildWithName(new QName(this.getNs(), "DegenerationList"));
    ArrayList<OMElement> sections = XMLTools.getAllPrescribedSectionFromXML(sectionsElement);
    this.setSections(sections);
  }

  /**
   * Reads all nodes from xml file.
   */
  protected void readNodes() {
    OMElement modelElement = this.getRoot().getFirstChildWithName(new QName(this.getNs(), "Model"));
    OMElement nodesElement = modelElement
        .getFirstChildWithName(new QName(this.getNs(), "NodeList"));
    ArrayList<OMElement> nodes = XMLTools.getAllValidChild(nodesElement);
    this.setNodes(nodes);
  }

  /**
   * Reads all frame elements from xml file.
   */
  protected void readElements() {
    OMElement modelElement = this.getRoot().getFirstChildWithName(new QName(this.getNs(), "Model"));
    OMElement elementsElement = modelElement
        .getFirstChildWithName(new QName(this.getNs(), "ElementList"));
    ArrayList<OMElement> elements = XMLTools.getAllBarsFromXML(elementsElement);
    this.setElements(elements);
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printMaterials() {
    boolean exists = false;
    ArrayList<OMElement> materialList = this.getMaterials();
    PdfPTable tableMat = new PdfPTable(4);
    tableMat.addCell(PdfReportTools.getCell("Material", true));
    tableMat.addCell(PdfReportTools.getCell("E", true));
    tableMat.addCell(PdfReportTools.getCell("G", true));
    tableMat.addCell(PdfReportTools.getCell("Poisson", true));
    tableMat.setHorizontalAlignment(Element.ALIGN_LEFT);
    tableMat.setWidthPercentage(4 * 16);
    tableMat.setHeaderRows(1);

    // scientific notation
    NumberFormat nfS = new DecimalFormat("0.000E00");
    nfS.setMaximumFractionDigits(3);
    nfS.setMinimumFractionDigits(3);

    if (!(materialList == null)) {
      Iterator materialListIter = materialList.iterator();
      while (materialListIter.hasNext()) {
        exists = true;
        OMElement mat = (OMElement) materialListIter.next();
        tableMat.addCell(
            PdfReportTools.getCell(mat.getAttributeValue(new QName(null, "label")).trim()));
        String e = mat.getFirstChildWithName(new QName(this.getNs(), "Elasticity")).getText()
            .trim();
        tableMat.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(e)) + ""));
        String g = mat.getFirstChildWithName(new QName(this.getNs(), "ShearModulus")).getText()
            .trim();
        tableMat.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(g)) + ""));
        String p = mat.getFirstChildWithName(new QName(this.getNs(), "Poisson")).getText().trim();
        tableMat.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(p)) + ""));
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getMaterialsTitle());
      inputInfo.add(tableMat);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printSections() {
    boolean exists = false;
    ArrayList<OMElement> sectionsList = this.getSections();
    String[] properties = this.getSectionLabels();

    PdfPTable tableMat = new PdfPTable(properties.length + 2);
    tableMat.addCell(PdfReportTools.getCell("Section", true));
    for (int i = 0; i < properties.length; i++) {
      tableMat.addCell(PdfReportTools.getCell(properties[i], true));
    }
    tableMat.addCell(PdfReportTools.getCell("Material", true));
    tableMat.setHorizontalAlignment(Element.ALIGN_LEFT);
    tableMat.setWidthPercentage((properties.length + 2) * 16);
    tableMat.setHeaderRows(1);

    // scientific notation
    NumberFormat nfS = new DecimalFormat("0.000E00");
    nfS.setMaximumFractionDigits(3);
    nfS.setMinimumFractionDigits(3);

    if (!(sectionsList == null)) {
      exists = true;
      Iterator sectionListIter = sectionsList.iterator();
      while (sectionListIter.hasNext()) {
        OMElement sec = (OMElement) sectionListIter.next();
        tableMat.addCell(
            PdfReportTools.getCell(sec.getAttributeValue(new QName(null, "label")).trim()));
        for (int i = 0; i < properties.length; i++) {
          String a = sec.getFirstChildWithName(new QName(this.getNs(), properties[i])).getText()
              .trim();
          tableMat.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(a)) + ""));
        }
        String m = sec.getFirstChildWithName(new QName(this.getNs(), "CSMaterial")).getText()
            .trim();
        tableMat.addCell(PdfReportTools.getCell(m));
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getCrossSectionsTitle());
      inputInfo.add(tableMat);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printNodes() {
    boolean exists = false;
    ArrayList<OMElement> nodeList = this.getNodes();
    PdfPTable table = new PdfPTable(4);
    table.addCell(PdfReportTools.getCell("Node", true));
    table.addCell(PdfReportTools.getCell("X", true));
    table.addCell(PdfReportTools.getCell("Y", true));
    table.addCell(PdfReportTools.getCell("Z", true));
    table.setHorizontalAlignment(Element.ALIGN_LEFT);
    table.setWidthPercentage(4 * 16);
    table.setHeaderRows(1);

    // three fraction digits
    NumberFormat nf3 = NumberFormat.getInstance(Locale.FRANCE);
    nf3.setMinimumFractionDigits(3);
    nf3.setMaximumFractionDigits(3);

    if (!(nodeList == null)) {

      Iterator nodeListIter = nodeList.iterator();
      while (nodeListIter.hasNext()) {
        OMElement node = (OMElement) nodeListIter.next();
        if (!(node == null)) {
          exists = true;
          table.addCell(
              PdfReportTools.getCell(node.getAttributeValue(new QName(null, "label")).trim()));
          String coord = node.getFirstChildWithName(new QName(this.getNs(), "Coord")).getText()
              .trim();
          IPoint3d p = XMLTools.getNodeCoord(coord);
          table.addCell(PdfReportTools.getCell(nf3.format(p.getX()) + ""));
          table.addCell(PdfReportTools.getCell(nf3.format(p.getY()) + ""));
          table.addCell(PdfReportTools.getCell(nf3.format(p.getZ()) + ""));
        }
      }
    }

    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getNodesTitle());
      inputInfo.add(table);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printElements() {
    boolean exists = false;
    ArrayList<OMElement> elementList = this.getElements();
    PdfPTable table = new PdfPTable(4);
    table.addCell(PdfReportTools.getCell("Bar", true));
    table.addCell(PdfReportTools.getCell("Initial Node", true));
    table.addCell(PdfReportTools.getCell("Initial Node", true));
    table.addCell(PdfReportTools.getCell("Section", true));
    table.setHorizontalAlignment(Element.ALIGN_LEFT);
    table.setWidthPercentage(4 * 16);
    table.setHeaderRows(1);

    if (!(elementList == null)) {
      Iterator elmListIter = elementList.iterator();
      while (elmListIter.hasNext()) {
        OMElement elem = (OMElement) elmListIter.next();
        if (!(elem == null)) {
          exists = true;
          table.addCell(
              PdfReportTools.getCell(elem.getAttributeValue(new QName(null, "label")).trim()));
          String incid = elem.getFirstChildWithName(new QName(this.getNs(), "Incidence")).getText()
              .trim();
          StringTokenizer st = new StringTokenizer(incid, " ");
          String noI = st.nextToken();
          String noF = st.nextToken();
          table.addCell(PdfReportTools.getCell(noI));
          table.addCell(PdfReportTools.getCell(noF));
          String sec = elem.getFirstChildWithName(new QName(this.getNs(), "ElmDegenerations"))
              .getText().trim();
          table.addCell(PdfReportTools.getCell(sec));
        }
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getElementsTitle());
      inputInfo.add(table);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printRestraints() {
    boolean exists = false;
    ArrayList<OMElement> nodesList = this.getNodes();
    String[] dofLabes = this.getDisplacementLabels();
    int nDOF = dofLabes.length;
    PdfPTable table = new PdfPTable(nDOF + 1);
    table.addCell(PdfReportTools.getCell("Node", true));
    for (int i = 0; i < dofLabes.length; i++) {
      table.addCell(PdfReportTools.getCell(dofLabes[i], true));
    }
    table.setHorizontalAlignment(Element.ALIGN_LEFT);
    table.setWidthPercentage((nDOF + 1) * 16);
    table.setHeaderRows(1);

    if (!(nodesList == null)) {
      Iterator nodeListIter = nodesList.iterator();
      while (nodeListIter.hasNext()) {
        OMElement node = (OMElement) nodeListIter.next();
        OMElement nodesValue = node.getFirstChildWithName(new QName(this.getNs(), "NodeValues"));
        if (!(nodesValue == null)) {
          OMElement restricoes = nodesValue
              .getFirstChildWithName(new QName(this.getNs(), "Restraints"));
          if (!(restricoes == null)) {
            exists = true;
            String rest = restricoes.getText().trim();
            table.addCell(
                PdfReportTools.getCell(node.getAttributeValue(new QName(null, "label")).trim()));
            StringTokenizer st = new StringTokenizer(rest, " ");
            for (int i = 0; i < dofLabes.length; i++) {
              String r = st.nextToken();
              table.addCell(PdfReportTools.getCell(r));
            }
          }
        }
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getRestraintsTitle());
      inputInfo.add(table);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printDisplacements() {
    boolean exists = false;
    ArrayList<OMElement> nodeList = this.getNodes();
    String[] dofLabels = this.getDisplacementLabels();
    PdfPTable table = new PdfPTable(dofLabels.length + 1);
    table.addCell(PdfReportTools.getCell("Node", true));
    for (int i = 0; i < dofLabels.length; i++) {
      table.addCell(PdfReportTools.getCell(dofLabels[i], true));
    }
    table.setHorizontalAlignment(Element.ALIGN_LEFT);
    table.setWidthPercentage((dofLabels.length + 1) * 16);
    table.setHeaderRows(1);

    // scientific notation
    NumberFormat nfS = new DecimalFormat("0.000E00");
    nfS.setMaximumFractionDigits(3);
    nfS.setMinimumFractionDigits(3);

    if (!(nodeList == null)) {
      Iterator nodeListIter = nodeList.iterator();
      while (nodeListIter.hasNext()) {
        OMElement node = (OMElement) nodeListIter.next();
        OMElement nodesValue = node.getFirstChildWithName(new QName(this.getNs(), "NodeValues"));
        if (!(nodesValue == null)) {
          OMElement displacements = nodesValue
              .getFirstChildWithName(new QName(this.getNs(), "Displacements"));
          if (!(displacements == null)) {
            exists = true;
            table.addCell(
                PdfReportTools.getCell(node.getAttributeValue(new QName(null, "label")).trim()));
            String disp = displacements.getText().trim();
            StringTokenizer st = new StringTokenizer(disp, " ");
            for (int i = 0; i < dofLabels.length; i++) {
              String d = st.nextToken();
              table.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(d)) + ""));
            }
          }
        }
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getDisplacementsTitle());
      inputInfo.add(table);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printReactions() {
    boolean exists = false;
    ArrayList<OMElement> nodeList = this.getNodes();
    String[] forcesLabels = this.getForceLabels();
    PdfPTable table = new PdfPTable(forcesLabels.length + 1);
    table.addCell(PdfReportTools.getCell("Node", true));
    for (int i = 0; i < forcesLabels.length; i++) {
      table.addCell(PdfReportTools.getCell(forcesLabels[i], true));
    }
    table.setHorizontalAlignment(Element.ALIGN_LEFT);
    table.setWidthPercentage((forcesLabels.length + 1) * 16);
    table.setHeaderRows(1);

    // scientific notation
    NumberFormat nfS = new DecimalFormat("0.000E00");
    nfS.setMaximumFractionDigits(3);
    nfS.setMinimumFractionDigits(3);

    if (!(nodeList == null)) {
      Iterator nodeListIter = nodeList.iterator();
      while (nodeListIter.hasNext()) {
        OMElement node = (OMElement) nodeListIter.next();
        OMElement nodesValue = node.getFirstChildWithName(new QName(this.getNs(), "NodeValues"));
        if (!(nodesValue == null)) {
          OMElement restricoes = nodesValue
              .getFirstChildWithName(new QName(this.getNs(), "Restraints"));
          if (!(restricoes == null)) {
            OMElement reacoes = nodesValue
                .getFirstChildWithName(new QName(this.getNs(), "Reactions"));
            if (!(reacoes == null)) {
              exists = true;
              table.addCell(
                  PdfReportTools.getCell(node.getAttributeValue(new QName(null, "label")).trim()));
              String r = reacoes.getText().trim();
              StringTokenizer st = new StringTokenizer(r, " ");
              for (int i = 0; i < forcesLabels.length; i++) {
                String f = st.nextToken();
                table.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(f)) + ""));
              }
            }
          }
        }
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getReactionsTitle());
      inputInfo.add(table);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings("rawtypes")
  protected void printForces() {
    boolean exists = false;
    ArrayList<OMElement> elementList = this.getElements();
    String[] forcesLabels = this.getForceLabels();
    PdfPTable tableActionsElements = new PdfPTable(2 * forcesLabels.length + 1);
    tableActionsElements.addCell(PdfReportTools.getEmptyCell());
    tableActionsElements.addCell(PdfReportTools.getCell("Initial Node", true, forcesLabels.length));
    tableActionsElements.addCell(PdfReportTools.getCell("Final Node", true, forcesLabels.length));
    tableActionsElements.addCell(PdfReportTools.getCell("Bar", true));
    for (int i = 0; i < forcesLabels.length; i++) {
      tableActionsElements.addCell(PdfReportTools.getCell(forcesLabels[i], true));
    }
    for (int i = 0; i < forcesLabels.length; i++) {
      tableActionsElements.addCell(PdfReportTools.getCell(forcesLabels[i], true));
    }
    tableActionsElements.setHorizontalAlignment(Element.ALIGN_LEFT);
    tableActionsElements.setWidthPercentage((2 * forcesLabels.length + 1) * 14);
    tableActionsElements.setHeaderRows(2);

    // scientific notation
    NumberFormat nfS = new DecimalFormat("0.000E00");
    nfS.setMaximumFractionDigits(3);
    nfS.setMinimumFractionDigits(3);

    if (!(elementList == null)) {

      Iterator elemListIter = elementList.iterator();
      while (elemListIter.hasNext()) {
        OMElement elem = (OMElement) elemListIter.next();
        OMElement elemValue = elem
            .getFirstChildWithName(new QName(this.getNs(), "ElementNodeValues"));
        if (!(elemValue == null)) {
          tableActionsElements.addCell(
              PdfReportTools.getCell(elem.getAttributeValue(new QName(null, "label")).trim()));
          ArrayList<OMElement> nodes = XMLTools.getAllValidChild(elemValue);
          Iterator nodesIter = nodes.iterator();
          while (nodesIter.hasNext()) {
            OMElement ome = (OMElement) nodesIter.next();
            OMElement force = ome
                .getFirstChildWithName(new QName(this.getNs(), "NodalGeneralizedStresses"));
            if (!(force == null)) {
              exists = true;
              String forces = force.getText().trim();
              StringTokenizer st = new StringTokenizer(forces, " ");
              for (int i = 0; i < forcesLabels.length; i++) {
                String f = st.nextToken();
                tableActionsElements
                    .addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(f)) + ""));
              }
            }
          }
        }
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getForcesTitle());
      inputInfo.add(tableActionsElements);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

  /**
   * Create the bar forces title.
   * 
   * @return The bar forces title
   */
  protected Phrase getForcesTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Bar Forces");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

  /**
   * Create the cross sections title.
   * 
   * @return The cross sections title
   */
  protected Phrase getCrossSectionsTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Cross Sections");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

  /**
   * Create the materials title.
   * 
   * @return The materials title
   */
  protected Phrase getMaterialsTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Materials");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

  /**
   * Create the nodes title.
   * 
   * @return The nodes title
   */
  protected Phrase getNodesTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Nodes");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

  /**
   * Create the elements title.
   * 
   * @return The elements title
   */
  protected Phrase getElementsTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Elements");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

  /**
   * Create the restraints title.
   * 
   * @return The restraints title
   */
  protected Phrase getRestraintsTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Restraints");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

  /**
   * Create the reactions title.
   * 
   * @return The reactions title
   */
  protected Phrase getReactionsTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Reactions");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

  /**
   * Create the displacements title.
   * 
   * @return The displacements title
   */
  protected Phrase getDisplacementsTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk("Displacements");
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    return inputInfo;
  }

}
