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

package br.ufmg.dees.insane.report.framedStaticLinear;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.report.Report;
import br.ufmg.dees.insane.util.loads.LineLoad;
import br.ufmg.dees.insane.util.loads.LoadingUtil;
import br.ufmg.dees.insane.util.loads.PointLoadUtil;
import br.ufmg.dees.insane.util.loads.PontualLoad;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;

/**
 * A class that represents the level "Plane Frame" on the Report Hierarchy (regarding the Framed Static Linear Analysis types).
 * @author Vilela, Carlos Henrique Belem
 * @since 15/03/2010
 */
public class PlaneFrameStaticLinearReport extends Report {

	/**
	 * The Document instance.
	 */
	private Document document;
	
	/**
	 * The constructor method.
	 * @param file The PDF file
	 * @param path The path to save the PDF file
	 * @param dataStructure The Half Edge Data Structure
	 * @param combinable The Combinable
	 * @param activeLoadCombination The active Load Combination label
	 */
	public PlaneFrameStaticLinearReport(File file, String path, HalfEdgeDataStructure dataStructure, Combinable combinable, String activeLoadCombination) {
		super.setFile(file);
		super.setPath(path);
		super.setDataStructure(dataStructure);
		super.setCombinable(combinable);
		super.setLoadComb(activeLoadCombination);
		document = super.getDocument();
	}

	/** {@inheritDoc} */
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
			
/**************************************************   INPUT DATA INFO   **************************************************/
			
			// Input Data info
			Phrase inputInfo = new Phrase();
			
			Chunk inputTitle = new Chunk("Dados de Entrada"); // 0 spaces
			inputTitle.setFont(super.getFont("title"));
			inputInfo.add(inputTitle);
			
			inputInfo.add(Chunk.NEWLINE);
			inputInfo.add(Chunk.NEWLINE);
			
			// Materials table
			Chunk inputMaterials = new Chunk("Lista de Materiais"); // 0 spaces
			inputMaterials.setFont(super.getFont("bold"));
			inputInfo.add(inputMaterials);
			
			PdfPTable tableMat = new PdfPTable(4);
			
			tableMat.addCell(getCell("Elemento", true));
			tableMat.addCell(getCell("E", true));
			tableMat.addCell(getCell("G", true));
			tableMat.addCell(getCell("Poisson", true));
			tableMat.setHorizontalAlignment(Element.ALIGN_LEFT);
			tableMat.setWidthPercentage(4 * 16);
			tableMat.setHeaderRows(1);
			
			for (int i = 0; i < super.getCombinable().getMaterialsKeys().size(); i++) {
				HashMap<String, Double> map = super.getCombinable().getMaterialValues(super.getCombinable().getMaterialsKeys().get(i));
				tableMat.addCell(getCell(super.getCombinable().getMaterialsKeys().get(i)));
				tableMat.addCell(getCell(nfS.format(map.get(Material.ELASTICITY)) + ""));
				tableMat.addCell(getCell(nf3.format(map.get(Material.SHEAR_MODULUS)) + ""));
				tableMat.addCell(getCell(nf2.format(map.get(Material.POISSON)) + ""));
			}
			
			inputInfo.add(tableMat);
			inputInfo.add(Chunk.NEWLINE);
			
			// Cross Sections table
			Chunk inputCSs = new Chunk("Lista de Seções Transversais"); // 0 spaces
			inputCSs.setFont(super.getFont("bold"));
			inputInfo.add(inputCSs);
			
			PdfPTable tableCSs = new PdfPTable(3);
			tableCSs.addCell(getCell("Seção Transversal", true));
			tableCSs.addCell(getCell("Iz", true));
			tableCSs.addCell(getCell("Área", true));
			tableCSs.setHorizontalAlignment(Element.ALIGN_LEFT);
			tableCSs.setWidthPercentage(3 * 16);
			tableCSs.setHeaderRows(1);
			
			for (int i = 0; i < super.getCombinable().getDegenerationsKeys().size(); i++) {
				HashMap<String, Double> map = super.getCombinable().getDegenerationValues(super.getCombinable().getDegenerationsKeys().get(i));
				tableCSs.addCell(getCell(super.getCombinable().getDegenerationsKeys().get(i)));
				tableCSs.addCell(getCell(nfS.format(map.get(Degeneration.INERTIA_Z)) + ""));
				tableCSs.addCell(getCell(nfS.format(map.get(Degeneration.AREA)) + ""));
			}
			
			inputInfo.add(tableCSs);
			inputInfo.add(Chunk.NEWLINE);
			
			// Nodal Coordinates and Angle
			Chunk inputNodes = new Chunk("Coordenadas Nodais e Ângulo Nodal"); // 0 spaces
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
			
			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
				tableNodes.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
				tableNodes.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getCoords().getX()) + ""));
				tableNodes.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getCoords().getY()) + ""));
				tableNodes.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getCoords().getZ()) + ""));
				//tableNodes.addCell(getCell(nf.format(super.getDataStructure().getVerticesList().get(i).getValue("ANGLE-X")) + "");
				tableNodes.addCell(getCell("0,000"));
			}
			
			inputInfo.add(tableNodes);
			inputInfo.add(Chunk.NEWLINE);
			
			// Element Attributes
			Chunk inputElements = new Chunk("Atributos dos Elementos"); // 0 spaces
			inputElements.setFont(super.getFont("bold"));
			inputInfo.add(inputElements);
			
			PdfPTable tableElements = new PdfPTable(6);
			tableElements.addCell(getCell("Elemento", true));
			tableElements.addCell(getCell("Nó Inicial", true));
			tableElements.addCell(getCell("Nó Final", true));
			tableElements.addCell(getCell("Material", true));
			tableElements.addCell(getCell("Seção Transversal", true));
			tableElements.addCell(getCell("Modelo de Análise", true));
			tableElements.setHorizontalAlignment(Element.ALIGN_LEFT);
			tableElements.setWidthPercentage(6 * 16);
			tableElements.setHeaderRows(1);
			
			for (int i = 0; i < super.getDataStructure().getEdgesList().size(); i++) {
				tableElements.addCell(getCell(super.getDataStructure().getEdgesList().get(i).getVStart().getId() + "-" + super.getDataStructure().getEdgesList().get(i).getVEnd().getId()));
				tableElements.addCell(getCell(super.getDataStructure().getEdgesList().get(i).getVStart().getId()));
				tableElements.addCell(getCell(super.getDataStructure().getEdgesList().get(i).getVEnd().getId()));
				tableElements.addCell(getCell("material"));
				tableElements.addCell(getCell("seção transv."));
				tableElements.addCell(getCell(super.getAnalysisModelLabel()));
			}
			
			inputInfo.add(tableElements);
			inputInfo.add(Chunk.NEWLINE);
			
			// Nodal Restraints
			Chunk inputRestraints = new Chunk("Restrições Nodais"); // 0 spaces
			inputRestraints.setFont(super.getFont("bold"));
			
			PdfPTable tableRestraints = new PdfPTable(4);
			tableRestraints.addCell(getCell("Nó", true));
			tableRestraints.addCell(getCell("Dx", true));
			tableRestraints.addCell(getCell("Dy", true));
			tableRestraints.addCell(getCell("Rz", true));
			tableRestraints.setHorizontalAlignment(Element.ALIGN_LEFT);
			tableRestraints.setWidthPercentage(4 * 16);
			tableRestraints.setHeaderRows(1);
			
			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
				boolean dx = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dx") + "");
				boolean dy = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dy") + "");
				boolean rz = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Rz") + "");
				
				if (dx || dy || rz) {
					tableRestraints.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
					tableRestraints.addCell(getCell(dx + ""));
					tableRestraints.addCell(getCell(dy + ""));
					tableRestraints.addCell(getCell(rz + ""));
				}
			}

			if (tableRestraints.getRows().size() > 1) {
				inputInfo.add(inputRestraints);
				inputInfo.add(tableRestraints);
				inputInfo.add(Chunk.NEWLINE);
			}

			// adding the Input Data to the document
			Paragraph inputInfoP = new Paragraph(inputInfo);
			inputInfoP.setSpacingBefore(5);
			inputInfoP.setSpacingAfter(20);
			document.add(inputInfoP);
			
			// division line
//			PdfContentByte line2 = super.getPdfWriter().getDirectContent();
//			line2.setColorStroke(BaseColor.BLACK);
//			line2.setLineCap(PdfContentByte.LINE_CAP_ROUND);
//			line2.setLineWidth(1.5f);
//			line2.moveTo(72, y);
//			line2.lineTo(523, y);
//			line2.closePathStroke();
			
/**************************************************   LOADINGS DATA INFO   **************************************************/
			
			// Loadings Data info
			Phrase loadingsInfo = new Phrase();
			
			Chunk loadingsTitle = new Chunk("Carregamentos"); // 0 spaces
			loadingsTitle.setFont(super.getFont("title"));
			loadingsInfo.add(loadingsTitle);
			
			loadingsInfo.add(Chunk.NEWLINE);
			loadingsInfo.add(Chunk.NEWLINE);
			
			// for each Loading (contained in the active Load Combination)
			for (int i = 0; i < super.getCombinable().getLoadCombination(super.getLoadComb()).getLoadCasesList().size(); i++) {
				LoadingUtil loading = super.getCombinable().getLoadCombination(super.getLoadComb()).getLoadCasesList().get(i).getLoading();
				Chunk loadingsNodalLoadsMainTitle = new Chunk(loading.getId()); // 0 spaces
				loadingsNodalLoadsMainTitle.setFont(super.getFont("bold"));
				loadingsInfo.add(loadingsNodalLoadsMainTitle);
				loadingsInfo.add(Chunk.NEWLINE);
				
				// Nodal Loads
				Chunk loadingsNodalLoads = new Chunk("Cargas Nodais"); // 0 spaces
				loadingsNodalLoads.setFont(super.getFont("bold"));
				
				PdfPTable tableNodalLoads = new PdfPTable(4);
				tableNodalLoads.addCell(getCell("Nó", true));
				tableNodalLoads.addCell(getCell("Fx", true));
				tableNodalLoads.addCell(getCell("Fy", true));
				tableNodalLoads.addCell(getCell("Mz", true));
				tableNodalLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
				tableNodalLoads.setWidthPercentage(4 * 16);
				tableNodalLoads.setHeaderRows(1);

				ArrayList<String> nodes = new ArrayList<String>();
				nodes.addAll(loading.getNodalLoads().keySet());
				
				for (int j = 0; j < nodes.size(); j++) {
					double fx = loading.getNodalLoads().get(nodes.get(j)).getPointValue(0);
					double fy = loading.getNodalLoads().get(nodes.get(j)).getPointValue(1);
					double mz = loading.getNodalLoads().get(nodes.get(j)).getPointValue(2);
					
					if (fx != 0.0 || fy != 0.0 || mz != 0.0) {
						tableNodalLoads.addCell(getCell(nodes.get(j)));
						tableNodalLoads.addCell(getCell(nfS.format(fx)));
						tableNodalLoads.addCell(getCell(nfS.format(fy)));
						tableNodalLoads.addCell(getCell(nfS.format(mz)));
					}
				}

				if (tableNodalLoads.getRows().size() > 1) {
					loadingsInfo.add(loadingsNodalLoads);
					loadingsInfo.add(tableNodalLoads);
					loadingsInfo.add(Chunk.NEWLINE);
				}

				// Element Concentrated Loads
				Chunk loadingsConcentratedLoads = new Chunk("Cargas Concentradas nos Elementos"); // 0 spaces
				loadingsConcentratedLoads.setFont(super.getFont("bold"));
				
				PdfPTable tableConcentratedLoads = new PdfPTable(5);
				tableConcentratedLoads.addCell(getCell("Elemento", true));
				tableConcentratedLoads.addCell(getCell("A", true));
				tableConcentratedLoads.addCell(getCell("Fx", true));
				tableConcentratedLoads.addCell(getCell("Fy", true));
				tableConcentratedLoads.addCell(getCell("Mz", true));
				tableConcentratedLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
				tableConcentratedLoads.setWidthPercentage(5 * 14);
				tableConcentratedLoads.setHeaderRows(1);

				ArrayList<String> elements = new ArrayList<String>();
				elements.addAll(loading.getElementLoads().keySet());
				
				for (int j = 0; j < elements.size(); j++) {
					PointLoadUtil load = null;
					
					// for each element
					for (int k = 0; k < loading.getElementLoads().get(elements.get(j)).size(); k++) {
						if (loading.getElementLoads().get(elements.get(j)).get(k) instanceof PontualLoad) {
							// for each concentrated load
							for (int l = 0; l < loading.getElementLoads().get(elements.get(j)).get(k).getList().size(); l++) {
								load = (PointLoadUtil) loading.getElementLoads().get(elements.get(j)).get(k).getList().get(l);
								
								double a = load.getLoads().getPoint().getX();
								double fx = load.getLoads().getPointValue(0);
								double fy = load.getLoads().getPointValue(1);
								double mz = load.getLoads().getPointValue(2);
								
								if (fx != 0.0 || fy != 0.0 || mz != 0.0) {
									tableConcentratedLoads.addCell(getCell(super.getDataStructure().getEdgesList().get(Integer.parseInt(elements.get(j)) - 1).getVStart().getId() + "-" + super.getDataStructure().getEdgesList().get(Integer.parseInt(elements.get(j)) - 1).getVEnd().getId()));
									//tableConcentratedLoads.addCell(getCell(super.getDataStructure().getEdge(elements.get(j)).getVStart().getId() + "-" + super.getDataStructure().getEdge(elements.get(j)).getVEnd().getId());
									tableConcentratedLoads.addCell(getCell(nf3.format(a)));
									tableConcentratedLoads.addCell(getCell(nf3.format(fx)));
									tableConcentratedLoads.addCell(getCell(nf3.format(fy)));
									tableConcentratedLoads.addCell(getCell(nf3.format(mz)));
								}
							}
						}
					}
				}

				if (tableConcentratedLoads.getRows().size() > 1) {
					loadingsInfo.add(loadingsConcentratedLoads);
					loadingsInfo.add(tableConcentratedLoads);
					loadingsInfo.add(Chunk.NEWLINE);
				}
				
				// Element Distributed Loads
				Chunk loadingsDistributedLoads = new Chunk("Cargas Distribuídas nos Elementos"); // 0 spaces
				loadingsDistributedLoads.setFont(super.getFont("bold"));
				
				PdfPTable tableDistributedLoads = new PdfPTable(5);
				tableDistributedLoads.addCell(getEmptyCell());
				tableDistributedLoads.addCell(getEmptyCell());
				tableDistributedLoads.addCell(getCell("Força em A", true, 3));
				tableDistributedLoads.addCell(getCell("Elemento", true));
				tableDistributedLoads.addCell(getCell("A", true));
				tableDistributedLoads.addCell(getCell("Fx", true));
				tableDistributedLoads.addCell(getCell("Fy", true));
				tableDistributedLoads.addCell(getCell("Mz", true));
				tableDistributedLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
				tableDistributedLoads.setWidthPercentage(5 * 14);
				tableDistributedLoads.setHeaderRows(2);

				for (int j = 0; j < elements.size(); j++) {
					PointLoadUtil loadA = null;
					
					// for each element
					for (int k = 0; k < loading.getElementLoads().get(elements.get(j)).size(); k++) {
						// for each distributed load
						if (loading.getElementLoads().get(elements.get(j)).get(k) instanceof LineLoad) {
							loadA = (PointLoadUtil) loading.getElementLoads().get(elements.get(j)).get(k).getList().get(0);
							
							double a = loadA.getLoads().getPoint().getX();
							double fxA = loadA.getLoads().getPointValue(0);
							double fyA = loadA.getLoads().getPointValue(1);
							double mzA = loadA.getLoads().getPointValue(2);
							
							if (fxA != 0.0 || fyA != 0.0 || mzA != 0.0) {
								tableDistributedLoads.addCell(getCell(super.getDataStructure().getEdgesList().get(Integer.parseInt(elements.get(j)) - 1).getVStart().getId() + "-" + super.getDataStructure().getEdgesList().get(Integer.parseInt(elements.get(j))).getVEnd().getId()));
								//tableDistributedLoads.addCell(getCell(super.getDataStructure().getEdge(elements.get(j)).getVStart().getId() + "-" + super.getDataStructure().getEdge(elements.get(j)).getVEnd().getId());
								tableDistributedLoads.addCell(getCell(nf3.format(a)));
								tableDistributedLoads.addCell(getCell(nf3.format(fxA)));
								tableDistributedLoads.addCell(getCell(nf3.format(fyA)));
								tableDistributedLoads.addCell(getCell(nf3.format(mzA)));
							}
						}
					}
				}

				PdfPTable tableDistributedLoads2 = new PdfPTable(5);
				tableDistributedLoads2.addCell(getEmptyCell());
				tableDistributedLoads2.addCell(getEmptyCell());
				tableDistributedLoads2.addCell(getCell("Força em B", true, 3));
				tableDistributedLoads2.addCell(getCell("Elemento", true));
				tableDistributedLoads2.addCell(getCell("B", true));
				tableDistributedLoads2.addCell(getCell("Fx", true));
				tableDistributedLoads2.addCell(getCell("Fy", true));
				tableDistributedLoads2.addCell(getCell("Mz", true));
				tableDistributedLoads2.setHorizontalAlignment(Element.ALIGN_LEFT);
				tableDistributedLoads2.setWidthPercentage(5 * 14);
				tableDistributedLoads2.setHeaderRows(2);

				for (int j = 0; j < elements.size(); j++) {
					PointLoadUtil loadB = null;
					
					// for each element
					for (int k = 0; k < loading.getElementLoads().get(elements.get(j)).size(); k++) {
						// for each distributed load
						if (loading.getElementLoads().get(elements.get(j)).get(k) instanceof LineLoad) {
							loadB = (PointLoadUtil) loading.getElementLoads().get(elements.get(j)).get(k).getList().get(1);
							
							double b = loadB.getLoads().getPoint().getX();
							double fxB = loadB.getLoads().getPointValue(0);
							double fyB = loadB.getLoads().getPointValue(1);
							double mzB = loadB.getLoads().getPointValue(2);
							
							if (fxB != 0.0 || fyB != 0.0 || mzB != 0.0) {
								tableDistributedLoads2.addCell(getCell(super.getDataStructure().getEdgesList().get(Integer.parseInt(elements.get(j)) - 1).getVStart().getId() + "-" + super.getDataStructure().getEdgesList().get(Integer.parseInt(elements.get(j))).getVEnd().getId()));
								//tableDistributedLoads2.addCell(getCell(super.getDataStructure().getEdge(elements.get(j)).getVStart().getId() + "-" + super.getDataStructure().getEdge(elements.get(j)).getVEnd().getId());
								tableDistributedLoads2.addCell(getCell(nf3.format(b)));
								tableDistributedLoads2.addCell(getCell(nf3.format(fxB)));
								tableDistributedLoads2.addCell(getCell(nf3.format(fyB)));
								tableDistributedLoads2.addCell(getCell(nf3.format(mzB)));
							}
						}
					}
				}
				
				if (tableDistributedLoads.getRows().size() > 2 || tableDistributedLoads2.getRows().size() > 2) {
					loadingsInfo.add(loadingsDistributedLoads);
					loadingsInfo.add(tableDistributedLoads);
					loadingsInfo.add(Chunk.NEWLINE);
					loadingsInfo.add(tableDistributedLoads2);
					loadingsInfo.add(Chunk.NEWLINE);
				}
			}
			
			// adding the Loadings Data to the document
			Paragraph loadingsInfoP = new Paragraph(loadingsInfo);
			loadingsInfoP.setSpacingBefore(5);
			loadingsInfoP.setSpacingAfter(20);
			document.add(loadingsInfoP);
			
			// division line
//			PdfContentByte line3 = super.getPdfWriter().getDirectContent();
//			line3.setColorStroke(BaseColor.BLACK);
//			line3.setLineCap(PdfContentByte.LINE_CAP_ROUND);
//			line3.setLineWidth(1.5f);
//			line3.moveTo(72, y);
//			line3.lineTo(523, y);
//			line3.closePathStroke();
			
/**************************************************   OUTPUT DATA INFO   **************************************************/
			
			// Output Data info
			Phrase outputInfo = new Phrase();
			
			Chunk outputTitle = new Chunk("Dados de Saída"); // 0 spaces
			outputTitle.setFont(new Font(FontFamily.HELVETICA, 15.0f, Font.BOLD));
			outputInfo.add(outputTitle);
			
			outputInfo.add(Chunk.NEWLINE);
			outputInfo.add(Chunk.NEWLINE);
			
			// Nodal Displacements
			Chunk outputDisplacements = new Chunk("Deslocamentos Nodais"); // 0 spaces
			outputDisplacements.setFont(super.getFont("bold"));
			outputInfo.add(outputDisplacements);
			
			PdfPTable tableDisp = new PdfPTable(4);
			tableDisp.addCell(getCell("Nó", true));
			tableDisp.addCell(getCell("Dx", true));
			tableDisp.addCell(getCell("Dy", true));
			tableDisp.addCell(getCell("Rz", true));
			tableDisp.setHorizontalAlignment(Element.ALIGN_LEFT);
			tableDisp.setWidthPercentage(4 * 16);
			tableDisp.setHeaderRows(1);
			
			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
				tableDisp.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
				tableDisp.addCell(getCell(nfS.format(super.getDataStructure().getVerticesList().get(i).getValue("Displacement-Dx"))));
				tableDisp.addCell(getCell(nfS.format(super.getDataStructure().getVerticesList().get(i).getValue("Displacement-Dy"))));
				tableDisp.addCell(getCell(nfS.format(super.getDataStructure().getVerticesList().get(i).getValue("Displacement-Rz"))));
			}
			
			outputInfo.add(tableDisp);
			outputInfo.add(Chunk.NEWLINE);
			
			// Actions on the Supports
			Chunk outputActions = new Chunk("Reações nos Apoios Inelásticos"); // 0 spaces
			outputActions.setFont(super.getFont("bold"));
			
			PdfPTable tableActions = new PdfPTable(4);
			tableActions.addCell(getCell("Nó", true));
			tableActions.addCell(getCell("Fx", true));
			tableActions.addCell(getCell("Fy", true));
			tableActions.addCell(getCell("Mz", true));
			tableActions.setHorizontalAlignment(Element.ALIGN_LEFT);
			tableActions.setWidthPercentage(4 * 16);
			tableActions.setHeaderRows(1);
			
			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
				boolean dx = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dx") + "");
				boolean dy = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dy") + "");
				boolean rz = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Rz") + "");
				
				if (dx || dy || rz) {
					tableActions.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
					tableActions.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getValue("Unknown Force-Dx"))));
					tableActions.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getValue("Unknown Force-Dy"))));
					tableActions.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getValue("Unknown Force-Rz"))));
				}
			}
			
			if (tableActions.getRows().size() > 1) {
				outputInfo.add(outputActions);
				outputInfo.add(tableActions);
				outputInfo.add(Chunk.NEWLINE);
			}
			
			// Actions on the Element's Extremities
			Chunk outputActionsElements = new Chunk("Ações nas Extremidades dos Elementos"); // 0 spaces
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
			
			for (int i = 0; i < super.getDataStructure().getEdgesList().size(); i++) {
				tableActionsElements.addCell(getCell(super.getDataStructure().getEdgesList().get(i).getVStart().getId() + "-" + super.getDataStructure().getEdgesList().get(i).getVEnd().getId()));
				for (int j = 0; j < super.getCombinable().getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
					String key = super.getCombinable().getAnalysisModel().getDualInternalVariablesLabels()[j] + "-i";
					tableActionsElements.addCell(getCell(nf3.format(Double.parseDouble(super.getDataStructure().getFacesList().get(i).getValue(key) + ""))));
				}
				for (int j = 0; j < super.getCombinable().getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
					String key = super.getCombinable().getAnalysisModel().getDualInternalVariablesLabels()[j] + "-f";
					tableActionsElements.addCell(getCell(nf3.format(Double.parseDouble(super.getDataStructure().getFacesList().get(i).getValue(key) + ""))));
				}
			}
			
			for (int i = 0; i < tableActionsElements.getChunks().size(); i++) {
				tableActionsElements.getChunks().get(i).setFont(super.getFont("table"));
			}

			outputInfo.add(tableActionsElements);
			
			// adding the Output Data to the document
			Paragraph outputInfoP = new Paragraph(outputInfo);
			outputInfoP.setSpacingBefore(5);
			outputInfoP.setSpacingAfter(20);
			document.add(outputInfoP);

			document.close();
			
/**************************************************   HEADER & FOOTER   **************************************************/

			PdfReader reader = new PdfReader(super.getPath().split(".pdf")[0] + "-temp.pdf");
			PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(super.getPath()));
			
			BaseFont baseFont = null;
			baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
			
			String name = super.getPath().split("/")[super.getPath().split("/").length - 1].split(".pdf")[0] + ".isn";
			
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
				//Chunk header = new Chunk("");
				//header.setFont(font);
				//headerPhrase = new Phrase(header);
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
