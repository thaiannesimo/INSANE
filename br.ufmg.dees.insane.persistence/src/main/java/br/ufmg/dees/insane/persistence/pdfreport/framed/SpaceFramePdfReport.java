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
import br.ufmg.dees.insane.persistence.pdfreport.PdfReportTools;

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
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

/**
 * A class to create a pdf report file from a INSANE xml file for a space frame
 * model.
 * 
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public class SpaceFramePdfReport extends FramedModelPdfReport {

  /**
   * Constructs an instance of PDFReport for space truss model and initializes
   * the xml root and name space.
   * 
   * @param xmlFile The xml file name
   * @param pdfFile The report pdf file
   */
  public SpaceFramePdfReport(String xmlFile, String pdfFile) {
    super(xmlFile, pdfFile);
  }

  /**
   * Constructs an instance of PDFReport for space truss model and initializes
   * the xml root and name space.
   * 
   * @param xmlFile The xml file name
   */
  public SpaceFramePdfReport(String xmlFile) {
    super(xmlFile);
  }

  @Override
  public String[] getDisplacementLabels() {
    String[] s = new String[6];
    s[0] = "Dx";
    s[1] = "Dy";
    s[2] = "Dz";
    s[3] = "Rx";
    s[4] = "Ry";
    s[5] = "Rz";
    return s;
  }

  @Override
  public String[] getForceLabels() {
    String[] s = new String[6];
    s[0] = "Fx";
    s[1] = "Fy";
    s[2] = "Fz";
    s[3] = "Mx";
    s[4] = "My";
    s[5] = "Mz";
    return s;
  }

  @Override
  public String[] getSectionLabels() {
    String[] s = new String[4];
    s[0] = "Area";
    s[1] = "Ix";
    s[2] = "Iy";
    s[3] = "Iz";
    return s;
  }

  /** {@inheritDoc} */
  @Override
  @SuppressWarnings("rawtypes")
  protected void printForces() {
    boolean exists = false;
    ArrayList<OMElement> elementList = this.getElements();
    String[] forcesLabels = this.getForceLabels();
    PdfPTable table1 = new PdfPTable(forcesLabels.length + 1);
    table1.addCell(PdfReportTools.getEmptyCell());
    table1.addCell(PdfReportTools.getCell("Initial Node", true, forcesLabels.length));
    table1.addCell(PdfReportTools.getCell("Bar", true));
    for (int i = 0; i < forcesLabels.length; i++) {
      table1.addCell(PdfReportTools.getCell(forcesLabels[i], true));
    }
    table1.setHorizontalAlignment(Element.ALIGN_LEFT);
    table1.setWidthPercentage((forcesLabels.length + 1) * 14);
    table1.setHeaderRows(2);

    PdfPTable table2 = new PdfPTable(forcesLabels.length + 1);
    table2.addCell(PdfReportTools.getEmptyCell());
    table2.addCell(PdfReportTools.getCell("Final Node", true, forcesLabels.length));
    table2.addCell(PdfReportTools.getEmptyCell());
    for (int i = 0; i < forcesLabels.length; i++) {
      table2.addCell(PdfReportTools.getCell(forcesLabels[i], true));
    }
    table2.setHorizontalAlignment(Element.ALIGN_LEFT);
    table2.setWidthPercentage((forcesLabels.length + 1) * 14);
    table2.setHeaderRows(2);

    // scientific notation
    NumberFormat nfS = new DecimalFormat("0.000E00");
    nfS.setMaximumFractionDigits(3);
    nfS.setMinimumFractionDigits(3);

    if (!(elementList == null)) {
      Iterator elemListIter = elementList.iterator();
      while (elemListIter.hasNext()) {
        OMElement elem = (OMElement) elemListIter.next();
        if (!(elem == null)) {
          OMElement elemValue = elem
              .getFirstChildWithName(new QName(this.getNs(), "ElementNodeValues"));
          if (!(elemValue == null)) {
            ArrayList<OMElement> nodes = XMLTools.getAllValidChild(elemValue);
            if (!(nodes == null)) {
              exists = true;
              OMElement ome1 = (OMElement) nodes.get(0);
              if (!(ome1 == null)) {
                OMElement force1 = ome1
                    .getFirstChildWithName(new QName(this.getNs(), "NodalGeneralizedStresses"));
                if (!(force1 == null)) {
                  String forces1 = force1.getText().trim();
                  StringTokenizer st1 = new StringTokenizer(forces1, " ");
                  table1.addCell(PdfReportTools
                      .getCell(elem.getAttributeValue(new QName(null, "label")).trim()));
                  for (int i = 0; i < forcesLabels.length; i++) {
                    String f1 = st1.nextToken();
                    table1.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(f1)) + ""));
                  }
                }
              }

              OMElement ome2 = (OMElement) nodes.get(1);
              if (!(ome2 == null)) {
                OMElement force2 = ome2
                    .getFirstChildWithName(new QName(this.getNs(), "NodalGeneralizedStresses"));
                if (!(force2 == null)) {
                  String forces2 = force2.getText().trim();
                  StringTokenizer st2 = new StringTokenizer(forces2, " ");
                  table2.addCell(PdfReportTools
                      .getCell(elem.getAttributeValue(new QName(null, "label")).trim()));
                  for (int i = 0; i < forcesLabels.length; i++) {
                    String f2 = st2.nextToken();
                    table2.addCell(PdfReportTools.getCell(nfS.format(Double.parseDouble(f2)) + ""));
                  }
                }
              }
            }
          }
        }
      }
    }
    Phrase inputInfo = new Phrase();
    if (exists) {
      inputInfo.add(this.getForcesTitle());
      inputInfo.add(table1);
      inputInfo.add(Chunk.NEWLINE);
      inputInfo.add(table2);
      inputInfo.add(Chunk.NEWLINE);
    }

    try {
      this.getDocument().add(inputInfo);
    } catch (DocumentException e) {
      e.printStackTrace();
    }
  }

}
