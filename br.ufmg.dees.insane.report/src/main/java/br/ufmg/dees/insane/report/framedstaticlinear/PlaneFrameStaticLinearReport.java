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

package br.ufmg.dees.insane.report.framedstaticlinear;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.report.Report;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * A class that represents the level "Plane Frame" on the Report Hierarchy
 * (regarding the Framed Static Linear Analysis types).
 * 
 * @author Carlos Henrique Belem Vilela
 * @since 27/04/2010
 */
public class PlaneFrameStaticLinearReport extends Report {

  /**
   * The Document instance.
   */
  private Document document;

  /**
   * The constructor method.
   * 
   * @param file The PDF file
   * @param path The path to save the PDF file
   * @param dataStructure The Half Edge Data Structure
   */
  public PlaneFrameStaticLinearReport(File file, String path, Model dataStructure) {
    super.setFile(file);
    super.setPath(path);
    super.setDataStructure(dataStructure);
    document = super.getDocument();
  }

  /** 
   * {@inheritDoc}.
   **/
  @Override
  public boolean composeReport() {
    boolean okay = true;

    // scientific notation
    NumberFormat nfS = new DecimalFormat("0.000E00");
    nfS.setMaximumFractionDigits(3);
    nfS.setMinimumFractionDigits(3);

    // two fraction digits
    NumberFormat nf2 = NumberFormat.getInstance(Locale.FRANCE);
    nf2.setMinimumFractionDigits(2);
    nf2.setMaximumFractionDigits(2);

    // three fraction digits
    NumberFormat nf3 = NumberFormat.getInstance(Locale.FRANCE);
    nf3.setMinimumFractionDigits(3);
    nf3.setMaximumFractionDigits(3);

    try {
      init();

      document.newPage();

      // Input Data info
      Phrase inputInfo = new Phrase();

      Chunk inputTitle = new Chunk("Dados de Entrada"); // 0 spaces
      inputTitle.setFont(super.getFont("title"));
      inputInfo.add(inputTitle);

      inputInfo.add(Chunk.NEWLINE);
      inputInfo.add(Chunk.NEWLINE);

      // Materials
      Chunk inputMaterials = new Chunk("Lista de Materiais"); // 0 spaces
      inputMaterials.setFont(super.getFont("bold"));
      inputInfo.add(inputMaterials);

      PdfPTable tableMat = new PdfPTable(4);

      tableMat.addCell(getCell("Material", true));
      tableMat.addCell(getCell("E", true));
      tableMat.addCell(getCell("G", true));
      tableMat.addCell(getCell("Poisson", true));
      tableMat.setHorizontalAlignment(Element.ALIGN_LEFT);
      tableMat.setWidthPercentage(4 * 16);
      tableMat.setHeaderRows(1);

      for (int i = 0; i < super.getDataStructure().getMaterialsList().size(); i++) {
        Material mat = super.getDataStructure().getMaterialsList().get(i);
        tableMat.addCell(getCell(mat.getLabel()));
        tableMat.addCell(getCell(nfS.format(mat.getMaterialValues(Material.ELASTICITY)) + ""));
        tableMat.addCell(getCell(nfS.format(mat.getMaterialValues(Material.SHEAR_MODULUS)) + ""));
        tableMat.addCell(getCell(nfS.format(mat.getMaterialValues(Material.POISSON)) + ""));
      }

      inputInfo.add(tableMat);
      inputInfo.add(Chunk.NEWLINE);

      // Cross Sections
      Chunk inputCSs = new Chunk("Lista de Seções Transversais"); // 0
      // spaces
      inputCSs.setFont(super.getFont("bold"));
      inputInfo.add(inputCSs);

      PdfPTable tableCSs = new PdfPTable(4);
      tableCSs.addCell(getCell("Seção Transversal", true));
      tableCSs.addCell(getCell("Iz", true));
      tableCSs.addCell(getCell("Área", true));
      tableCSs.addCell(getCell("Material", true));
      tableCSs.setHorizontalAlignment(Element.ALIGN_LEFT);
      tableCSs.setWidthPercentage(4 * 16);
      tableCSs.setHeaderRows(1);

      for (int i = 0; i < super.getDataStructure().getDegenerationsList().size(); i++) {
        Degeneration dg = super.getDataStructure().getDegenerationsList().get(i);
        tableCSs.addCell(getCell(dg.getLabel()));
        tableCSs.addCell(
            getCell(nfS.format(dg.getDegenerationValues().get(Degeneration.INERTIA_Z)) + ""));
        tableCSs
            .addCell(getCell(nfS.format(dg.getDegenerationValues().get(Degeneration.AREA)) + ""));
        tableCSs.addCell(getCell(dg.getMaterial().getLabel() + ""));
      }

      inputInfo.add(tableCSs);
      inputInfo.add(Chunk.NEWLINE);

      // Nodal Coordinates and Angle
      Chunk inputNodes = new Chunk("Coordenadas Nodais e Ângulo Nodal");
      inputNodes.setFont(super.getFont("bold"));
      inputInfo.add(inputNodes);

      PdfPTable tableNodes = new PdfPTable(5);
      tableNodes.addCell(getCell("Nó", true));
      tableNodes.addCell(getCell("X", true));
      tableNodes.addCell(getCell("Y", true));
      tableNodes.addCell(getCell("Z", true));
      tableNodes.addCell(getCell("Ângulo", true));
      tableNodes.setHorizontalAlignment(Element.ALIGN_LEFT);
      tableNodes.setWidthPercentage(5 * 16);
      tableNodes.setHeaderRows(1);

      for (int i = 0; i < super.getDataStructure().getNodesList().size(); i++) {
        tableNodes.addCell(getCell(super.getDataStructure().getNodesList().get(i).getLabel()));
        tableNodes.addCell(getCell(
            nf3.format(super.getDataStructure().getNodesList().get(i).getPoint().getX()) + ""));
        tableNodes.addCell(getCell(
            nf3.format(super.getDataStructure().getNodesList().get(i).getPoint().getY()) + ""));
        tableNodes.addCell(getCell(
            nf3.format(super.getDataStructure().getNodesList().get(i).getPoint().getZ()) + ""));
        tableNodes.addCell(getCell("0,000"));
      }

      inputInfo.add(tableNodes);
      inputInfo.add(Chunk.NEWLINE);

      // Element Attributes
      Chunk inputElements = new Chunk("Atributos dos Elementos");

      inputElements.setFont(super.getFont("bold"));
      inputInfo.add(inputElements);

      PdfPTable tableElements = new PdfPTable(4);
      tableElements.addCell(getCell("Elemento", true));
      tableElements.addCell(getCell("Nó Inicial", true));
      tableElements.addCell(getCell("Nó Final", true));
      tableElements.addCell(getCell("Seção Transversal", true));
      tableElements.setHorizontalAlignment(Element.ALIGN_LEFT);
      tableElements.setWidthPercentage(4 * 16);
      tableElements.setHeaderRows(1);

      for (int i = 0; i < super.getDataStructure().getElementsList().size(); i++) {
        tableElements.addCell(super.getDataStructure().getElementsList().get(i).getIncidence()
            .get(0).getLabel() + "-"
            + super.getDataStructure().getElementsList().get(i).getIncidence().get(1).getLabel());
        tableElements.addCell(
            super.getDataStructure().getElementsList().get(i).getIncidence().get(0).getLabel());
        tableElements.addCell(
            super.getDataStructure().getElementsList().get(i).getIncidence().get(1).getLabel());
        tableElements.addCell(
            super.getDataStructure().getElementsList().get(i).getDegenerations().get(0).getLabel());

      }

      inputInfo.add(tableElements);
      inputInfo.add(Chunk.NEWLINE);

      // adding the Input Data to the document
      Paragraph inputInfoP = new Paragraph(inputInfo);
      inputInfoP.setSpacingBefore(5);
      inputInfoP.setSpacingAfter(20);
      document.add(inputInfoP);

      // Loadings Data info
      Phrase loadingsInfo = new Phrase();

      Chunk loadingsTitle = new Chunk("Carregamentos"); // 0 spaces
      loadingsTitle.setFont(super.getFont("title"));
      loadingsInfo.add(loadingsTitle);

      loadingsInfo.add(Chunk.NEWLINE);
      loadingsInfo.add(Chunk.NEWLINE);

      // adding the Loadings Data to the document
      Paragraph loadingsInfoP = new Paragraph(loadingsInfo);
      loadingsInfoP.setSpacingBefore(5);
      loadingsInfoP.setSpacingAfter(20);
      document.add(loadingsInfoP);


      // Output Data info
      Phrase outputInfo = new Phrase();

      Chunk outputTitle = new Chunk("Dados de Saída"); // 0 spaces
      outputTitle.setFont(new Font(FontFamily.HELVETICA, 15.0f, Font.BOLD));
      outputInfo.add(outputTitle);

      outputInfo.add(Chunk.NEWLINE);
      outputInfo.add(Chunk.NEWLINE);

      // Nodal Displacements
      Chunk outputDisplacements = new Chunk("Deslocamentos Nodais"); // 0

      outputDisplacements.setFont(super.getFont("bold"));
      outputInfo.add(outputDisplacements);

      PdfPTable tableDisp = new PdfPTable(4);
      tableDisp.addCell(getCell("Nó", true));
      tableDisp.addCell(getCell("Dx", true));
      tableDisp.addCell(getCell("Dy", true));
      tableDisp.addCell(getCell("Rz", true));
      tableDisp.setHorizontalAlignment(Element.ALIGN_LEFT);
      tableDisp.setWidthPercentage(4 * 14);
      tableDisp.setHeaderRows(1);

      for (int i = 0; i < super.getDataStructure().getNodesList().size(); i++) {
        Node node = super.getDataStructure().getNodesList().get(i);
        tableDisp.addCell(getCell(node.getLabel()));
        tableDisp.addCell(
            getCell(nfS.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0))));
        tableDisp.addCell(
            getCell(nfS.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1))));
        tableDisp.addCell(
            getCell(nfS.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2))));
      }

      outputInfo.add(tableDisp);
      outputInfo.add(Chunk.NEWLINE);

      // Actions on the Supports
      Chunk outputActions = new Chunk("Reações nos Apoios Inelásticos"); // 0
      // spaces
      outputActions.setFont(super.getFont("bold"));

      PdfPTable tableActions = new PdfPTable(4);
      tableActions.addCell(getCell("Nó", true));
      tableActions.addCell(getCell("Fx", true));
      tableActions.addCell(getCell("Fy", true));
      tableActions.addCell(getCell("Mz", true));
      tableActions.setHorizontalAlignment(Element.ALIGN_LEFT);
      tableActions.setWidthPercentage(4 * 14);
      tableActions.setHeaderRows(1);

      for (int i = 0; i < super.getDataStructure().getNodesList().size(); i++) {
        Node node = super.getDataStructure().getNodesList().get(i);
        boolean fx = node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0);
        boolean fy = node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(1);
        boolean mz = node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(2);

        if (fx || fy || mz) {
          tableActions.addCell(getCell(node.getLabel()));
          tableActions.addCell(getCell(
              nf3.format(node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(0))));
          tableActions.addCell(getCell(
              nf3.format(node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(1))));
          tableActions.addCell(getCell(
              nf3.format(node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(2))));
        }
      }

      if (tableActions.getRows().size() > 1) {
        outputInfo.add(outputActions);
        outputInfo.add(tableActions);
        outputInfo.add(Chunk.NEWLINE);
      }

      // Actions on the Element's Extremities
      Chunk outputActionsElements = new Chunk("Ações nas Extremidades dos Elementos"); // 0

      outputActionsElements.setFont(super.getFont("bold"));
      outputInfo.add(outputActionsElements);

      PdfPTable tableActionsElements = new PdfPTable(7);
      tableActionsElements.addCell(getEmptyCell());
      tableActionsElements.addCell(getCell("Nó Inicial", true, 3));
      tableActionsElements.addCell(getCell("Nó Final", true, 3));
      tableActionsElements.addCell(getCell("Elemento", true));
      tableActionsElements.addCell(getCell("Fx", true));
      tableActionsElements.addCell(getCell("Fy", true));
      tableActionsElements.addCell(getCell("Mz", true));
      tableActionsElements.addCell(getCell("Fx", true));
      tableActionsElements.addCell(getCell("Fy", true));
      tableActionsElements.addCell(getCell("Mz", true));
      tableActionsElements.setHorizontalAlignment(Element.ALIGN_LEFT);
      tableActionsElements.setWidthPercentage(7 * 14);
      tableActionsElements.setHeaderRows(2);

      for (int i = 0; i < tableActionsElements.getChunks().size(); i++) {
        tableActionsElements.getChunks().get(i).setFont(super.getFont("table"));
      }

      outputInfo.add(tableActionsElements);
      outputInfo.add(Chunk.NEWLINE);

      // adding the Output Data to the document
      Paragraph outputInfoP = new Paragraph(outputInfo);
      outputInfoP.setSpacingBefore(5);
      outputInfoP.setSpacingAfter(20);
      document.add(outputInfoP);

      document.close();

      // HEADER & FOOTER

      PdfReader reader = new PdfReader(super.getPath().split(".pdf")[0] + "-temp.pdf");
      PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(super.getPath()));

      BaseFont baseFont = null;
      baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);

      String name = super.getPath().split("/")[super.getPath().split("/").length - 1]
          .split(".pdf")[0] + ".isn";

      Phrase headerPhrase = null;

      if (name.length() < 20) {
        Chunk header = new Chunk("INSANE - Interactive Structural Analysis Environment");
        header.setFont(super.getFont("normal"));
        headerPhrase = new Phrase(header);
      } else if (name.length() < 60) {
        Chunk header = new Chunk("INSANE");
        header.setFont(super.getFont("normal"));
        headerPhrase = new Phrase(header);
      } else {
        // Chunk header = new Chunk("");
        // header.setFont(font);
        // headerPhrase = new Phrase(header);
      }

      Chunk docName = new Chunk(name);
      docName.setFont(super.getFont("normal"));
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

        String text = "Página " + i + " de " + reader.getNumberOfPages();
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

    } catch (DocumentException de) {
      System.err.println("PlaneFrameStaticLinearReport - " + de.getMessage());
      okay = false;
    } catch (NullPointerException ne) {
      System.err.println("PlaneFrameStaticLinearReport - " + ne.getMessage());
      okay = false;
    } catch (IOException ioe) {
      System.err.println("PlaneFrameStaticLinearReport - " + ioe.getMessage());
      okay = false;
    }

    return okay;
  }

  /**
   * A method to get a PdfPCell already formated.
   * 
   * @return The PdfPCell
   */
  private PdfPCell getEmptyCell() {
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
   * @return The PdfPCell
   */
  private PdfPCell getCell(String s) {
    Chunk c = new Chunk(s + "");
    c.setFont(super.getFont("table"));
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
  private PdfPCell getCell(String s, boolean bgColor) {
    Chunk c = new Chunk(s + "");
    c.setFont(super.getFont("table"));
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
   * A method to get a PdfPCell already formated.
   * 
   * @param s The PdfPCell text
   * @param bgColor True if the cell has a light gray background color
   * @param span The column span
   * @return The PdfPCell
   */
  private PdfPCell getCell(String s, boolean bgColor, int span) {
    Chunk c = new Chunk(s + "");
    c.setFont(super.getFont("table"));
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
