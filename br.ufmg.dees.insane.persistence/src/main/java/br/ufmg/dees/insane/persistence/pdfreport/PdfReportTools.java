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

import br.ufmg.dees.insane.persistence.ValidateSaxStream;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;

import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

import java.io.FileInputStream;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.StringTokenizer;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;

/**
 * A class with public methods to help pdf creation.
 * 
 * @author Pitangueira, Roque Luiz
 * @since 21.05.2011
 *
 */
public class PdfReportTools {

  /**
   * The report text font: HELVETICA, 12pt.
   * 
   * @return The report text font.
   */
  public static Font normalFont() {
    return new Font(FontFamily.HELVETICA, 12.0f);
  }

  /**
   * The report text bold font: HELVETICA, 12pt.
   * 
   * @return The report text bold font
   */
  public static Font boldFont() {
    return new Font(FontFamily.HELVETICA, 12.0f, Font.BOLD);
  }

  /**
   * The report title font: HELVETICA, 15pt, bold.
   * 
   * @return The report title font
   */
  public static Font titleFont() {
    return new Font(FontFamily.HELVETICA, 15.0f, Font.BOLD);
  }

  /**
   * The report table font: HELVETICA, 10pt, bold.
   * 
   * @return The report title font
   */
  public static Font tableFont() {
    return new Font(FontFamily.HELVETICA, 10.0f, Font.BOLD);
  }

  /**
   * Formats a number as floating point.
   * 
   * @param d The number.
   * @param nd The number of digits.
   * @return The number in floating point format.
   */
  public static String formatAsFloatPoitNotation(double d, int nd) {
    NumberFormat nf = NumberFormat.getInstance(Locale.FRANCE);
    nf.setMinimumFractionDigits(nd);
    nf.setMaximumFractionDigits(nd);
    return nf.format(d);
  }

  /**
   * Formats a number in scientific notation.
   * 
   * @param d The number.
   * @param nd The number of decimal digits.
   * @return The number in scientific notation.
   */
  public static String formatAsScientificNotation(double d, int nd) {
    NumberFormat nf = new DecimalFormat("0.000E00");
    nf.setMaximumFractionDigits(nd);
    nf.setMinimumFractionDigits(nd);
    return nf.format(d);
  }

  /**
   * Creates a table with some data from xml.
   * 
   * @param dataNode The oxiom element with the data
   * @return A table with some data from xml.
   */
  @SuppressWarnings("rawtypes")
  public static PdfPTable getTable(OMElement dataNode) {
    PdfPTable table = null;
    OMElement xmlElement = dataNode.getFirstElement();
    String s;
    if (!(xmlElement == null)) {
      // The number of columns of the table
      String text = xmlElement.getText().trim();
      StringTokenizer stk = new StringTokenizer(text, " ");
      int cont = stk.countTokens();
      // Construct the table
      table = new PdfPTable(cont + 1);
      table.setHorizontalAlignment(Element.ALIGN_LEFT);
      table.setWidthPercentage((cont + 1) * 16);
      // Fill the table
      Iterator it = dataNode.getChildElements();
      while (it.hasNext()) {
        OMElement data = (OMElement) it.next();
        s = data.getText();
        stk = new StringTokenizer(s, " ");
        s = data.getQName().getLocalPart();
        table.addCell(getCell(s));
        for (int i = 0; i < cont; i++) {
          s = stk.nextToken();
          table.addCell(getCell(s));
        }
      }
    }
    return table;
  }

  /**
   * Creates a table with some data from xml.
   * 
   * @param dataNode The oxiom element with the data
   * @param map The line titles
   * @return A table with some data from xml.
   */
  @SuppressWarnings("rawtypes")
  public static PdfPTable getTable(OMElement dataNode, HashMap<String, String> map) {
    PdfPTable table = null;
    OMElement xmlElement = dataNode.getFirstElement();
    String s;
    if (!(xmlElement == null)) {
      // The number of columns of the table
      String text = xmlElement.getText().trim();
      StringTokenizer stk = new StringTokenizer(text, " ");
      int cont = stk.countTokens();
      // Construct the table
      table = new PdfPTable(cont + 1);
      table.setHorizontalAlignment(Element.ALIGN_LEFT);
      int[] widths = new int[2];
      widths[0] = 40;
      widths[1] = 10;
      try {
        table.setWidths(widths);
      } catch (DocumentException e) {
        e.printStackTrace();
      }
      // Fill the table
      Iterator it = dataNode.getChildElements();
      while (it.hasNext()) {
        OMElement data = (OMElement) it.next();
        s = data.getText();
        stk = new StringTokenizer(s, " ");
        s = data.getQName().getLocalPart();
        table.addCell(getCell(map.get(s)));
        for (int i = 0; i < cont; i++) {
          s = stk.nextToken();
          table.addCell(getCell(s));
        }
      }
    }
    return table;
  }

  /**
   * Creates a text describing some data from xml.
   * 
   * @param dataNode The oxiom element with the data
   * @param map The data titles
   * @return A text describing some data from xml.
   */
  @SuppressWarnings("rawtypes")
  public static String getEnumeration(OMElement dataNode, HashMap<String, String> map) {
    OMElement xmlElement = dataNode.getFirstElement();
    String s;
    String enumeration = "\n";
    if (!(xmlElement == null)) {
      Iterator it = dataNode.getChildElements();
      while (it.hasNext()) {
        OMElement data = (OMElement) it.next();
        s = data.getText();
        StringTokenizer stk = new StringTokenizer(s, " ");
        int cont = stk.countTokens();
        s = data.getQName().getLocalPart();
        enumeration += map.get(s) + " = ";
        for (int i = 0; i < cont; i++) {
          s = stk.nextToken();
          enumeration += s + ";\n";
        }
      }
    }
    return enumeration;
  }

  /**
   * Creates a table with some data from xml.
   * 
   * @param dataNodes The oxiom elements with the data
   * @return A table with some data from xml.
   */
  @SuppressWarnings("rawtypes")
  public static PdfPTable getTable(ArrayList<OMElement> dataNodes) {
    PdfPTable table = null;
    OMElement xmlElement = dataNodes.get(0);
    if (!(xmlElement == null)) {
      // The number of columns of the table
      String text = xmlElement.getText().trim();
      StringTokenizer stk = new StringTokenizer(text, " ");
      int cont = stk.countTokens();
      // Construct the table
      table = new PdfPTable(cont + 1);
      table.setHorizontalAlignment(Element.ALIGN_LEFT);
      table.setWidthPercentage((cont + 1) * 16);
      // Fill the table
      Iterator it = dataNodes.iterator();
      while (it.hasNext()) {
        OMElement data = (OMElement) it.next();
        String s = data.getText();
        stk = new StringTokenizer(s, " ");
        s = data.getQName().getLocalPart();
        table.addCell(getCell(s));
        for (int i = 0; i < cont; i++) {
          s = stk.nextToken();
          table.addCell(getCell(s));
        }
      }
    }
    return table;
  }

  /**
   * Creates a table with some data from xml.
   * 
   * @param titles The titles of the table lines
   * @param dataNodes The oxiom elements with the data
   * @return A table with some data from xml.
   */
  @SuppressWarnings("rawtypes")
  public static PdfPTable getTable(ArrayList<String> titles, ArrayList<OMElement> dataNodes) {
    PdfPTable table = null;
    OMElement xmlElement = dataNodes.get(0);
    if (!(xmlElement == null)) {
      // The number of columns of the table
      String text = xmlElement.getText().trim();
      StringTokenizer stk = new StringTokenizer(text, " ");
      int cont = stk.countTokens();
      // Construct the table
      table = new PdfPTable(cont + 1);
      table.setHorizontalAlignment(Element.ALIGN_LEFT);
      table.setWidthPercentage((cont + 1) * 16);
      // Fill the table
      Iterator it = dataNodes.iterator();
      int t = 0;
      while (it.hasNext()) {
        table.addCell(getCell(titles.get(t)));
        OMElement data = (OMElement) it.next();
        String s = data.getText();
        stk = new StringTokenizer(s, " ");
        for (int i = 0; i < cont; i++) {
          s = stk.nextToken();
          table.addCell(getCell(s));
        }
        t++;
      }
    }
    return table;
  }

  /**
   * A method to get a PdfPCell already formated.
   * 
   * @param s The PdfPCell text
   * @return The PdfPCell
   */
  public static PdfPCell getCell(String s) {
    Chunk c = new Chunk(s + "");
    c.setFont(PdfReportTools.tableFont());
    Phrase p = new Phrase(c);
    PdfPCell cell = new PdfPCell(p);
    cell.setBorderWidth(1);
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    return cell;
  }

  /**
   * A method to get a PdfPCell already formated.
   * 
   * @param s The PdfPCell text
   * @param bgColor True if the cell has a light gray background color
   * @return The PdfPCell
   */
  public static PdfPCell getCell(String s, boolean bgColor) {
    Chunk c = new Chunk(s + "");
    c.setFont(PdfReportTools.tableFont());
    Phrase p = new Phrase(c);
    PdfPCell cell = new PdfPCell(p);
    cell.setBorderWidth(1);
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    if (bgColor) {
      cell.setBackgroundColor(new BaseColor(217, 217, 217));
    }
    return cell;
  }

  /**
   * Reads the root element from a xml file.
   * 
   * @param filename The File Name that will be read
   * @return The xml file root element - an Axiom OMElement object
   * @throws Exception An Exception can be thrown
   */
  public static OMElement readXmlFile(String filename) throws Exception {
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
      StAXOMBuilder builder = new StAXOMBuilder(parser);
      // create the document element
      OMElement elem = builder.getDocumentElement();
      return elem;
    } catch (Exception e) {
      throw new Exception(e.getLocalizedMessage());
    }
  }

  /**
   * A method to get a PdfPCell already formated.
   * 
   * @return The PdfPCell
   */
  public static PdfPCell getEmptyCell() {
    Chunk c = new Chunk("");
    Phrase p = new Phrase(c);
    PdfPCell cell = new PdfPCell(p);
    cell.setBorder(Rectangle.NO_BORDER);
    return cell;
  }

  /**
   * A method to get a PdfPCell already formated.
   * 
   * @param s The PdfPCell text
   * @param bgColor True if the cell has a light gray background color
   * @param span The column span
   * @return The PdfPCell
   */
  public static PdfPCell getCell(String s, boolean bgColor, int span) {
    Chunk c = new Chunk(s + "");
    c.setFont(PdfReportTools.tableFont());
    Phrase p = new Phrase(c);
    PdfPCell cell = new PdfPCell(p);
    cell.setBorderWidth(1);
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    if (bgColor) {
      cell.setBackgroundColor(new BaseColor(217, 217, 217));
    }
    cell.setColspan(span);
    return cell;
  }

}
