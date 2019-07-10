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

package br.ufmg.dees.insane.persistence.pdfreport;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.GregorianCalendar;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import com.itextpdf.text.pdf.PdfWriter;

import br.ufmg.dees.insane.persistence.pdfreport.framed.BeamPdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.framed.GridPdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.framed.PlaneFramePdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.framed.PlaneTrussPdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.framed.SpaceFramePdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.framed.SpaceTrussPdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.general.ElementsPdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.general.MaterialsPdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.general.NodesPdfReport;
import br.ufmg.dees.insane.persistence.pdfreport.general.SectionsPdfReport;

/**
 * A class to create a pdf report file from a INSANE xml file.
 * 
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public class PdfReport {
  private boolean printAll = true;
  private boolean printMaterials = true;
  private boolean printSections = true;
  private boolean printNodes = true;
  private boolean printElements = true;
  private boolean printRestraints = true;
  private boolean printDisplacements = true;
  private boolean printReactions = true;
  private boolean printForces = true;

  private Document document;
  private String xmlFile;
  private String pdfFile;
  private OMElement root;
  private String ns;
  private String title;

  /**
   * Constructs an instance of PDFReport and initializes the xml root and name
   * space.
   * 
   * @param xmlFile The xml file name
   */
  public PdfReport(String xmlFile) {
    super();
    this.xmlFile = xmlFile;
    try {
      this.root = PdfReportTools.readXmlFile(this.getXmlFile());
      this.ns = root.getNamespace().getNamespaceURI();
    } catch (Exception e) {
      e.printStackTrace();
    }
    this.document = new Document();
  }

  /**
   * Constructs an instance of PDFReport and initializes the xml root and name
   * space.
   * 
   * @param xmlFile The xml file name
   * @param pdfFile The report pdf file
   */
  public PdfReport(String xmlFile, String pdfFile) {
    super();
    this.xmlFile = xmlFile;
    try {
      this.root = PdfReportTools.readXmlFile(this.getXmlFile());
      this.ns = root.getNamespace().getNamespaceURI();
    } catch (Exception e) {
      e.printStackTrace();
    }
    this.pdfFile = pdfFile;
    this.document = new Document();
  }

  /**
   * Sets PrintAll.
   * @param printAll the printAll to set
   */
  public void setPrintAll(boolean printAll) {
    this.printAll = printAll;
  }

  /**
   * Sets PrintMaterials.
   * @param printMaterials the printMaterials to set
   */
  public void setPrintMaterials(boolean printMaterials) {
    this.printMaterials = printMaterials;
  }

  /**
   * Sets PrintSections.
   * @param printSections the printSections to set
   */
  public void setPrintSections(boolean printSections) {
    this.printSections = printSections;
  }

  /**
   * Sets PrintNodes.
   * @param printNodes the printNodes to set
   */
  public void setPrintNodes(boolean printNodes) {
    this.printNodes = printNodes;
  }

  /**
   * Sets PrintElements.
   * @param printElements the printElements to set
   */
  public void setPrintElements(boolean printElements) {
    this.printElements = printElements;
  }

  /**
   * Sets PrintRestraints.
   * @param printRestraints the printRestraints to set
   */
  public void setPrintRestraints(boolean printRestraints) {
    this.printRestraints = printRestraints;
  }

  /**
   * Sets PrintDisplacements.
   * @param printDisplacements the printDisplacements to set
   */
  public void setPrintDisplacements(boolean printDisplacements) {
    this.printDisplacements = printDisplacements;
  }

  /**
   * Sets PrintReactions.
   * @param printReactions the printReactions to set
   */
  public void setPrintReactions(boolean printReactions) {
    this.printReactions = printReactions;
  }

  /**
   * Sets PrintForces.
   * @param printForces the printForces to set
   */
  public void setPrintForces(boolean printForces) {
    this.printForces = printForces;
  }

  /**
   * Returns the title.
   * @return the title
   */
  private String getTitle() {
    return title;
  }

  /**
   * Sets the title.
   * @param title the title to set
   */
  private void setTitle(String title) {
    this.title = title;
  }

  /**
   * Returns the root element.
   * @return the root
   */
  protected OMElement getRoot() {
    return root;
  }

  /**
   * Returns the ns.
   * @return the ns
   */
  protected String getNs() {
    return ns;
  }

  /**
   * Returns the document.
   * @return the document
   */
  protected Document getDocument() {
    return document;
  }

  /**
   * Sets the document.
   * @param document the document to set
   */
  private void setDocument(Document document) {
    this.document = document;
  }

  /**
   * Returns the xmlFile.
   * @return the xmlFile
   */
  public String getXmlFile() {
    return xmlFile;
  }

  /**
   * Sets the xmlFile.
   * @param xmlFile the xmlFile to set
   */
  public void setXmlFile(String xmlFile) {
    this.xmlFile = xmlFile;
  }

  /**
   * Returns the pdfFile.
   * @return the pdfFile
   */
  public String getPdfFile() {
    return pdfFile;
  }

  /**
   * Sets the pdfFile.
   * @param pdfFile the pdfFile to set
   */
  public void setPdfFile(String pdfFile) {
    this.pdfFile = pdfFile;
  }

  /**
   * Creates the report pdf file according the print keys.
   */
  public void create() {
    this.printHeader();
    this.printTitle();
    if (printAll) {
      this.printAll();
    } else {
      if (printMaterials) {
        this.printMaterials();
      }
      if (printSections) {
        this.printSections();
      }
      if (printNodes) {
        this.printNodes();
      }
      if (printElements) {
        this.printElements();
      }
      if (printRestraints) {
        this.printRestraints();
      }
      if (printDisplacements) {
        this.printDisplacements();
      }
      if (printReactions) {
        this.printReactions();
      }
      if (printForces) {
        this.printForces();
      }
    }
    this.printFooter();
  }

  /**
   * Create the report title according the analysis model.
   */
  private void printTitle() {
    Phrase inputInfo = new Phrase();
    Chunk inputTitle = new Chunk(this.getTitle());
    inputTitle.setFont(PdfReportTools.boldFont());
    inputInfo.add(inputTitle);
    inputInfo.add(Chunk.NEWLINE);
    inputInfo.add(Chunk.NEWLINE);
    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      System.out.println("Error in GeneralPDFReport->printTitle(): " + e.getMessage());
    }
  }

  /**
   * Create all pdf report.
   */
  private void printAll() {
    this.printMaterials();
    this.printSections();
    this.printNodes();
    this.printElements();
    this.printRestraints();
    this.printDisplacements();
    this.printReactions();
    this.printForces();
  }

  /**
   * Creates an instance factory according analysis model.
   * 
   * @param xml The xml file name
   * @return A instance of PDFReport according analysis model.
   */
  public static PdfReport createInstance(String xml) {
    String am = readAnalysisModel(xml).getText().trim();
    PdfReport report = null;
    if (am.equals("Beam")) {
      report = new BeamPdfReport(xml);
      report.setTitle("BEAM MODEL REPORT");
    } else if (am.equals("Grid")) {
      report = new GridPdfReport(xml);
      report.setTitle("GRID MODEL REPORT");
    } else if (am.equals("PlaneFrame")) {
      report = new PlaneFramePdfReport(xml);
      report.setTitle("PLANE FRAME MODEL REPORT");
    } else if (am.trim().equals("PlaneTruss")) {
      report = new PlaneTrussPdfReport(xml);
      report.setTitle("PLANE TRUSS MODEL REPORT");
    } else if (am.trim().equals("SpaceFrame")) {
      report = new SpaceFramePdfReport(xml);
      report.setTitle("SPACE FRAME MODEL REPORT");
    } else if (am.trim().equals("SpaceTruss")) {
      report = new SpaceTrussPdfReport(xml);
      report.setTitle("SPACE TRUSS MODEL REPORT");
    } else {
      report = new PdfReport(xml);
      report.setTitle(am.toUpperCase() + " MODEL REPORT");
    }
    return report;
  }

  /**
   * Read the analysis model from xml file.
   * 
   * @param xml The xml file name.
   * @return The axiom element for analysis model.
   */
  private static OMElement readAnalysisModel(String xml) {
    OMElement am = null;
    try {
      OMElement root = PdfReportTools.readXmlFile(xml);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      am = modelElement.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel"));
    } catch (Exception e) {
      System.out.println("Error in GeneralPDFReport->raeaAnalysisModel(): " + e.getMessage());
    }
    return am;
  }

  /**
   * Prints the material data for any INSANE material class.
   */
  protected void printMaterials() {
    MaterialsPdfReport mr = new MaterialsPdfReport(this.getDocument(), this.getXmlFile());
    this.setDocument(mr.getDoc());
  }

  /**
   * Prints the cross section data for any INSANE cross section class.
   */
  protected void printSections() {
    SectionsPdfReport sr = new SectionsPdfReport(this.getDocument(), this.getXmlFile());
    this.setDocument(sr.getDoc());
  }

  /**
   * Prints the node data for any INSANE model.
   */
  protected void printNodes() {
    NodesPdfReport nr = new NodesPdfReport(this.getDocument(), this.getXmlFile());
    this.setDocument(nr.getDoc());
  }

  /**
   * Prints the element data for any INSANE model.
   */
  protected void printElements() {
    ElementsPdfReport er = new ElementsPdfReport(this.getDocument(), this.getXmlFile());
    this.setDocument(er.getDoc());
  }

  /**
   * Prints the element forces data for any INSANE model.
   */
  protected void printForces() {
  }

  /**
   * Prints the node reaction data for any INSANE model.
   */
  protected void printReactions() {
  }

  /**
   * Prints the node displacement data for any INSANE model.
   */
  protected void printDisplacements() {
  }

  /**
   * Prints the node restraints data for any INSANE model.
   */
  protected void printRestraints() {
  }

  /**
   * Prints the report page numbers.
   */
  private void printFooter() {
    document.close();
    try {
      PdfReader reader = new PdfReader(this.getPdfFile().split(".pdf")[0] + "-temp.pdf");
      PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(this.getPdfFile()));
      BaseFont baseFont = null;
      baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
      String name = this.getXmlFile().split("/")[this.getXmlFile().split("/").length - 1].split(".pdf")[0];
      Phrase headerPhrase = null;
      if (name.length() < 20) {
        Chunk header = new Chunk("INSANE - Interactive Structural Analysis Environment");
        header.setFont(PdfReportTools.normalFont());
        headerPhrase = new Phrase(header);
      } else if (name.length() < 60) {
        Chunk header = new Chunk("INSANE");
        header.setFont(PdfReportTools.normalFont());
        headerPhrase = new Phrase(header);
      }
      Chunk docName = new Chunk(name);
      docName.setFont(PdfReportTools.normalFont());
      Phrase docNamePhrase = new Phrase(docName);
      for (int i = 1; i < reader.getNumberOfPages() + 1; i++) {
        if (i > 1) {
          PdfContentByte cb = stamper.getOverContent(i);
          ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, headerPhrase, 72, 785, 0);
          ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT, docNamePhrase, 523, 785, 0);
          PdfContentByte line = stamper.getOverContent(i);
          line.setColorStroke(BaseColor.BLACK);
          line.setLineCap(PdfContentByte.LINE_CAP_ROUND);
          line.setLineWidth(1.5f);
          line.moveTo(72, 775);
          line.lineTo(523, 775);
          line.closePathStroke();
        }
        String text = "Page " + i + " of " + reader.getNumberOfPages();
        float textBase = document.bottom() - 20;
        float textSize = baseFont.getWidthPoint(text, 12);
        PdfContentByte cb = stamper.getOverContent(i);
        cb.beginText();
        cb.setFontAndSize(baseFont, 12);
        cb.setTextMatrix(document.right() - textSize, textBase);
        cb.showText(text);
        cb.endText();
      }
      stamper.close();
    } catch (Exception e) {
      System.err.println("Error in PDFReport ->printFooter(): " + e.getMessage());
    }
  }

  /**
   * Prints the report header: INSANE logo, file name and date.
   */
  private void printHeader() {
    try {
      document.setPageSize(PageSize.A4);
      document.setMargins(72, 72, 78, 72);
      document.open();
      // the title image
      Image headerImage = Image.getInstance(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane.jpg"));
      headerImage.setAbsolutePosition(72, 705);
      headerImage.scalePercent(20);
      document.add(headerImage);
      // the title
      Chunk title = new Chunk(
          "                                                                              INSANE REPORT");
      title.append("\n                                                                www.insane.dees.ufmg.br");
      title.append("\n                                  Interactive Structural Analysis Environment");
      title.setFont(new Font(FontFamily.HELVETICA, 15.0f, Font.BOLD));
      Paragraph titleP = new Paragraph(title);
      titleP.setSpacingBefore(-10);
      document.add(titleP);
      // the top line
      String tempPath = this.getPdfFile().split(".pdf")[0] + "-temp.pdf";
      PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(tempPath));
      PdfContentByte line1 = writer.getDirectContent();
      line1.setColorStroke(BaseColor.BLACK);
      line1.setLineCap(PdfContentByte.LINE_CAP_ROUND);
      line1.setLineWidth(2);
      line1.moveTo(72, 679);
      line1.lineTo(523, 679);
      line1.closePathStroke();
      // the top info
      Phrase topInfoPh = new Phrase();
      Chunk infoFile1 = new Chunk("File: ");
      infoFile1.setFont(PdfReportTools.boldFont());
      topInfoPh.add(infoFile1);
      Chunk infoFile2 = new Chunk(
          this.getXmlFile().split("/")[this.getXmlFile().split("/").length - 1].split(".xml")[0]);
      infoFile2.setFont(PdfReportTools.normalFont());
      topInfoPh.add(infoFile2);
      topInfoPh.add(Chunk.NEWLINE);
      Chunk infoDate1 = new Chunk("Date: ");
      infoDate1.setFont(PdfReportTools.boldFont());
      topInfoPh.add(infoDate1);
      Chunk infoDate2;
      GregorianCalendar calendar = new GregorianCalendar();

      String s = calendar.getTime().toString();
      infoDate2 = new Chunk(s);
      infoDate2.setFont(PdfReportTools.normalFont());
      topInfoPh.add(infoDate2);
      topInfoPh.add(Chunk.NEWLINE);
      Paragraph topInfoP = new Paragraph(topInfoPh);
      topInfoP.setSpacingBefore(30);
      topInfoP.setSpacingAfter(20);
      document.add(topInfoP);
      // the middle line
      PdfContentByte line2 = writer.getDirectContent();
      line2.setColorStroke(BaseColor.BLACK);
      line2.setLineCap(PdfContentByte.LINE_CAP_ROUND);
      line2.setLineWidth(2);
      line2.moveTo(72, 635);
      line2.lineTo(523, 635);
      line2.closePathStroke();
    } catch (IOException ioe) {
      System.err.println("Error in PDFReport -> printHeader(): " + ioe.getMessage());
    } catch (BadElementException bee) {
      System.err.println("Error in PDFReport -> printHeader(): " + bee.getMessage());
    } catch (DocumentException de) {
      System.err.println("Error in PDFReport -> printHeader(): " + de.getMessage());
    } catch (NullPointerException ne) {
      System.err.println("Error in PDFReport -> printHeader(): " + ne.getMessage());
    }
  }

}
