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
import br.ufmg.dees.insane.util.loads.DomainLineLoad;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;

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
 * A class that represents the level "Space Truss" on the Report Hierarchy (regarding the Framed Static Linear Analysis types).
 * @author Vilela, Carlos Henrique Belem
 * @since 27/04/2010
 */
public class SpaceTrussStaticLinearReport extends Report {

	@Override
	public boolean composeReport() {
		// TODO Auto-generated method stub
		return false;
	}
//
//	/**
//	 * The Document instance.
//	 */
//	private Document document;
//	
//	/**
//	 * The constructor method.
//	 * @param file The PDF file
//	 * @param path The path to save the PDF file
//	 * @param dataStructure The Half Edge Data Structure
//	 * @param combinable The Combinable
//	 * @param activeLoadCombination The active Load Combination label
//	 */
//	public SpaceTrussStaticLinearReport(File file, String path, HalfEdgeDataStructure dataStructure, Combinable combinable, String activeLoadCombination) {
//		super.setFile(file);
//		super.setPath(path);
//		super.setDataStructure(dataStructure);
//		super.setCombinable(combinable);
//		super.setLoadComb(activeLoadCombination);
//		document = super.getDocument();
//	}
//
//	/** {@inheritDoc} */
//	@SuppressWarnings("unchecked")
//	public boolean composeReport() {
//		boolean okay = true;
//
//		// scientific notation
//		NumberFormat nfS = new DecimalFormat("0.000E00");
//		nfS.setMaximumFractionDigits(3);
//		nfS.setMinimumFractionDigits(3);
//		
//		// two fraction digits
//		NumberFormat nf2 = NumberFormat.getInstance(Locale.FRANCE);
//		nf2.setMinimumFractionDigits(2);
//		nf2.setMaximumFractionDigits(2);
//		
//		// three fraction digits
//		NumberFormat nf3 = NumberFormat.getInstance(Locale.FRANCE);
//		nf3.setMinimumFractionDigits(3);
//		nf3.setMaximumFractionDigits(3);
//		
//		try {
//			init();
//			
//			document.newPage();
//			
///**************************************************   INPUT DATA INFO   **************************************************/
//			
//			// Input Data info
//			Phrase inputInfo = new Phrase();
//			
//			Chunk inputTitle = new Chunk("Dados de Entrada"); // 0 spaces
//			inputTitle.setFont(super.getFont("title"));
//			inputInfo.add(inputTitle);
//			
//			inputInfo.add(Chunk.NEWLINE);
//			inputInfo.add(Chunk.NEWLINE);
//			
//			// Materials
//			Chunk inputMaterials = new Chunk("Lista de Materiais"); // 0 spaces
//			inputMaterials.setFont(super.getFont("bold"));
//			inputInfo.add(inputMaterials);
//			
//			PdfPTable tableMat = new PdfPTable(4);
//			
//			tableMat.addCell(getCell("Material", true));
//			tableMat.addCell(getCell("E", true));
//			tableMat.addCell(getCell("G", true));
//			tableMat.addCell(getCell("Poisson", true));
//			tableMat.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableMat.setWidthPercentage(4 * 16);
//			tableMat.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getCombinable().getMaterialsKeys().size(); i++) {
//				HashMap<String, Double> map = super.getCombinable().getMaterialValues(super.getCombinable().getMaterialsKeys().get(i));
//				tableMat.addCell(getCell(super.getCombinable().getMaterialsKeys().get(i)));
//				tableMat.addCell(getCell(nfS.format(map.get(Material.ELASTICITY)) + ""));
//				tableMat.addCell(getCell(nf3.format(map.get(Material.SHEAR_MODULUS)) + ""));
//				tableMat.addCell(getCell(nf2.format(map.get(Material.POISSON)) + ""));
//			}
//			
//			inputInfo.add(tableMat);
//			inputInfo.add(Chunk.NEWLINE);
//			
//			// Cross Sections
//			Chunk inputCSs = new Chunk("Lista de Seções Transversais"); // 0 spaces
//			inputCSs.setFont(super.getFont("bold"));
//			inputInfo.add(inputCSs);
//			
//			PdfPTable tableCSs = new PdfPTable(6);
//			tableCSs.addCell(getCell("Seção Transversal", true));
//			tableCSs.addCell(getCell("Ix", true));
//			tableCSs.addCell(getCell("Iy", true));
//			tableCSs.addCell(getCell("Iz", true));
//			tableCSs.addCell(getCell("Área", true));
//			tableCSs.addCell(getCell("Material", true));
//			tableCSs.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableCSs.setWidthPercentage(6 * 16);
//			tableCSs.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getCombinable().getDegenerationsKeys().size(); i++) {
//				HashMap<String, Double> map = super.getCombinable().getDegenerationValues(super.getCombinable().getDegenerationsKeys().get(i));
//				tableCSs.addCell(getCell(super.getCombinable().getDegenerationsKeys().get(i)));
//				tableCSs.addCell(getCell(nfS.format(map.get(Degeneration.INERTIA_X)) + ""));
//				tableCSs.addCell(getCell(nfS.format(map.get(Degeneration.INERTIA_Y)) + ""));
//				tableCSs.addCell(getCell(nfS.format(map.get(Degeneration.INERTIA_Z)) + ""));
//				tableCSs.addCell(getCell(nfS.format(map.get(Degeneration.AREA)) + ""));
//				tableCSs.addCell(getCell(super.getCombinable().getMaterialKey(((Degeneration) super.getCombinable().getDegenerationsMap().get(super.getCombinable().getDegenerationsKeys().get(i))).getMaterial())));
//			}
//			
//			inputInfo.add(tableCSs);
//			inputInfo.add(Chunk.NEWLINE);
//			
//			// Nodal Coordinates and Angle
//			Chunk inputNodes = new Chunk("Coordenadas Nodais e Ângulo Nodal"); // 0 spaces
//			inputNodes.setFont(super.getFont("bold"));
//			inputInfo.add(inputNodes);
//			
//			PdfPTable tableNodes = new PdfPTable(5);
//			tableNodes.addCell(getCell("Nó", true));
//			tableNodes.addCell(getCell("X", true));
//			tableNodes.addCell(getCell("Y", true));
//			tableNodes.addCell(getCell("Z", true));
//			tableNodes.addCell(getCell("Ângulo", true));
//			tableNodes.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableNodes.setWidthPercentage(5 * 16);
//			tableNodes.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
//				tableNodes.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
//				tableNodes.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getCoords().getX()) + ""));
//				tableNodes.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getCoords().getY()) + ""));
//				tableNodes.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getCoords().getZ()) + ""));
//				//tableNodes.addCell(getCell(nf.format(super.getDataStructure().getVerticesList().get(i).getValue("ANGLE-X")) + "");
//				tableNodes.addCell(getCell("0,000"));
//			}
//			
//			inputInfo.add(tableNodes);
//			inputInfo.add(Chunk.NEWLINE);
//			
//			// Element Attributes
//			Chunk inputElements = new Chunk("Atributos dos Elementos"); // 0 spaces
//			inputElements.setFont(super.getFont("bold"));
//			inputInfo.add(inputElements);
//			
//			PdfPTable tableElements = new PdfPTable(4);
//			tableElements.addCell(getCell("Elemento", true));
//			tableElements.addCell(getCell("Nó Inicial", true));
//			tableElements.addCell(getCell("Nó Final", true));
//			tableElements.addCell(getCell("Seção Transversal", true));
//			tableElements.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableElements.setWidthPercentage(4 * 16);
//			tableElements.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getDataStructure().getFacesList().size(); i++) {
//				tableElements.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(i).getValue("Incidence")).get(0) + "-"
//						+ ((ArrayList<String>) super.getDataStructure().getFacesList().get(i).getValue("Incidence")).get(1)));
//				tableElements.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(i).getValue("Incidence")).get(0)));
//				tableElements.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(i).getValue("Incidence")).get(1)));
//				tableElements.addCell(getCell((String) super.getDataStructure().getFacesList().get(i).getValue("DEGENERATION")));
//			}
//			
//			inputInfo.add(tableElements);
//			inputInfo.add(Chunk.NEWLINE);
//			
//			// Releases
//			Chunk inputReleases = new Chunk("Liberações nas Extremidades dos Elementos"); // 0 spaces
//			inputReleases.setFont(super.getFont("bold"));
//			
//			PdfPTable tableReleases = new PdfPTable(7);
//			tableReleases.addCell(getEmptyCell());
//			tableReleases.addCell(getCell("Nó inicial", true, 3));
//			tableReleases.addCell(getCell("Nó final", true, 3));
//			tableReleases.addCell(getCell("Elemento", true));
//			tableReleases.addCell(getCell("Dx", true));
//			tableReleases.addCell(getCell("Dy", true));
//			tableReleases.addCell(getCell("Dz", true));
//			tableReleases.addCell(getCell("Dx", true));
//			tableReleases.addCell(getCell("Dy", true));
//			tableReleases.addCell(getCell("Dz", true));
//			tableReleases.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableReleases.setWidthPercentage(7 * 14);
//			tableReleases.setHeaderRows(2);
//			
//			for (int i = 0; i < super.getDataStructure().getFacesList().size(); i++) {
//				String ini = ((ArrayList<String>) super.getDataStructure().getFacesList().get(i).getValue("Incidence")).get(0) + "";
//				String end = ((ArrayList<String>) super.getDataStructure().getFacesList().get(i).getValue("Incidence")).get(1) + "";
//				
//				boolean dxi = Boolean.parseBoolean(super.getDataStructure().getVertex(ini).getValue("LIBERATIONS-Dx") + "");
//				boolean dyi = Boolean.parseBoolean(super.getDataStructure().getVertex(ini).getValue("LIBERATIONS-Dy") + "");
//				boolean dzi = Boolean.parseBoolean(super.getDataStructure().getVertex(ini).getValue("LIBERATIONS-Dz") + "");
//				
//				boolean dxf = Boolean.parseBoolean(super.getDataStructure().getVertex(end).getValue("LIBERATIONS-Dx") + "");
//				boolean dyf = Boolean.parseBoolean(super.getDataStructure().getVertex(end).getValue("LIBERATIONS-Dy") + "");
//				boolean dzf = Boolean.parseBoolean(super.getDataStructure().getVertex(end).getValue("LIBERATIONS-Dz") + "");
//				
//				if (dxi || dyi || dzi || dxf || dyf || dzf) {
//					tableReleases.addCell(getCell(super.getDataStructure().getFacesList().get(i).getId()));
//					tableReleases.addCell(getCell(dxi + ""));
//					tableReleases.addCell(getCell(dyi + ""));
//					tableReleases.addCell(getCell(dzi + ""));
//					tableReleases.addCell(getCell(dxf + ""));
//					tableReleases.addCell(getCell(dyf + ""));
//					tableReleases.addCell(getCell(dzf + ""));
//				}
//			}
//			
//			if (tableReleases.getRows().size() > 2) {
//				inputInfo.add(inputReleases);
//				inputInfo.add(tableReleases);
//				inputInfo.add(Chunk.NEWLINE);
//			}
//			
//			// Nodal Restraints
//			Chunk inputRestraints = new Chunk("Restrições Nodais"); // 0 spaces
//			inputRestraints.setFont(super.getFont("bold"));
//			
//			PdfPTable tableRestraints = new PdfPTable(4);
//			tableRestraints.addCell(getCell("Nó", true));
//			tableRestraints.addCell(getCell("Dx", true));
//			tableRestraints.addCell(getCell("Dy", true));
//			tableRestraints.addCell(getCell("Dz", true));
//			tableRestraints.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableRestraints.setWidthPercentage(4 * 14);
//			tableRestraints.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
//				boolean dx = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dx") + "");
//				boolean dy = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dy") + "");
//				boolean dz = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dz") + "");
//				
//				if (dx || dy || dz) {
//					tableRestraints.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
//					tableRestraints.addCell(getCell(dx + ""));
//					tableRestraints.addCell(getCell(dy + ""));
//					tableRestraints.addCell(getCell(dz + ""));
//				}
//			}
//
//			if (tableRestraints.getRows().size() > 1) {
//				inputInfo.add(inputRestraints);
//				inputInfo.add(tableRestraints);
//				inputInfo.add(Chunk.NEWLINE);
//			}
//			
//			// Nodal Springs
//			Chunk inputSprings = new Chunk("Molas"); // 0 spaces
//			inputSprings.setFont(super.getFont("bold"));
//			
//			PdfPTable tableSprings = new PdfPTable(4);
//			tableSprings.addCell(getCell("Nó", true));
//			tableSprings.addCell(getCell("Dx", true));
//			tableSprings.addCell(getCell("Dy", true));
//			tableSprings.addCell(getCell("Dz", true));
//			tableSprings.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableSprings.setWidthPercentage(4 * 14);
//			tableSprings.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
//				double dx = Double.parseDouble(super.getDataStructure().getVerticesList().get(i).getValue("Nodal Stiffness-Dx") + "");
//				double dy = Double.parseDouble(super.getDataStructure().getVerticesList().get(i).getValue("Nodal Stiffness-Dy") + "");
//				double dz = Double.parseDouble(super.getDataStructure().getVerticesList().get(i).getValue("Nodal Stiffness-Dz") + "");
//				
//				if (dx != 0.0 || dy != 0.0 || dz != 0.0) {
//					tableSprings.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
//					tableSprings.addCell(getCell(nfS.format(dx)));
//					tableSprings.addCell(getCell(nfS.format(dy)));
//					tableSprings.addCell(getCell(nfS.format(dz)));
//				}
//			}
//
//			if (tableSprings.getRows().size() > 1) {
//				inputInfo.add(inputSprings);
//				inputInfo.add(tableSprings);
//				inputInfo.add(Chunk.NEWLINE);
//			}
//			
//			// Nodal Pre-displacements
//			Chunk inputPreDisp = new Chunk("Deslocamentos Prescritos"); // 0 spaces
//			inputPreDisp.setFont(super.getFont("bold"));
//			
//			PdfPTable tablePreDisp = new PdfPTable(4);
//			tablePreDisp.addCell(getCell("Nó", true));
//			tablePreDisp.addCell(getCell("Dx", true));
//			tablePreDisp.addCell(getCell("Dy", true));
//			tablePreDisp.addCell(getCell("Dz", true));
//			tablePreDisp.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tablePreDisp.setWidthPercentage(4 * 14);
//			tablePreDisp.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
//				double dx = Double.parseDouble(super.getDataStructure().getVerticesList().get(i).getValue("Prescribed Displacement-Dx") + "");
//				double dy = Double.parseDouble(super.getDataStructure().getVerticesList().get(i).getValue("Prescribed Displacement-Dy") + "");
//				double dz = Double.parseDouble(super.getDataStructure().getVerticesList().get(i).getValue("Prescribed Displacement-Dz") + "");
//				
//				if (dx != 0.0 || dy != 0.0 || dz != 0.0) {
//					tablePreDisp.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
//					tablePreDisp.addCell(getCell(nfS.format(dx)));
//					tablePreDisp.addCell(getCell(nfS.format(dy)));
//					tablePreDisp.addCell(getCell(nfS.format(dz)));
//				}
//			}
//
//			if (tablePreDisp.getRows().size() > 1) {
//				inputInfo.add(inputPreDisp);
//				inputInfo.add(tablePreDisp);
//				inputInfo.add(Chunk.NEWLINE);
//			}
//			
//			// adding the Input Data to the document
//			Paragraph inputInfoP = new Paragraph(inputInfo);
//			inputInfoP.setSpacingBefore(5);
//			inputInfoP.setSpacingAfter(20);
//			document.add(inputInfoP);
//			
//			// division line
////			PdfContentByte line2 = super.getPdfWriter().getDirectContent();
////			line2.setColorStroke(BaseColor.BLACK);
////			line2.setLineCap(PdfContentByte.LINE_CAP_ROUND);
////			line2.setLineWidth(1.5f);
////			line2.moveTo(72, y);
////			line2.lineTo(523, y);
////			line2.closePathStroke();
//			
///**************************************************   LOADINGS DATA INFO   **************************************************/
//			
//			// Loadings Data info
//			Phrase loadingsInfo = new Phrase();
//			
//			Chunk loadingsTitle = new Chunk("Carregamentos"); // 0 spaces
//			loadingsTitle.setFont(super.getFont("title"));
//			loadingsInfo.add(loadingsTitle);
//			
//			loadingsInfo.add(Chunk.NEWLINE);
//			loadingsInfo.add(Chunk.NEWLINE);
//			
//			// for each Loading (contained in the active Load Combination)
//			for (int i = 0; i < super.getCombinable().getLoadCombination(super.getLoadComb()).getLoadCasesList().size(); i++) {
//				Loading loading = super.getCombinable().getLoadCombination(super.getLoadComb()).getLoadCasesList().get(i).getLoading();
//				Chunk loadingsNodalLoadsMainTitle = new Chunk(loading.getId()); // 0 spaces
//				loadingsNodalLoadsMainTitle.setFont(super.getFont("bold"));
//				loadingsInfo.add(loadingsNodalLoadsMainTitle);
//				loadingsInfo.add(Chunk.NEWLINE);
//				
//				// Nodal Loads
//				Chunk loadingsNodalLoads = new Chunk("Cargas Nodais"); // 0 spaces
//				loadingsNodalLoads.setFont(super.getFont("bold"));
//				
//				PdfPTable tableNodalLoads = new PdfPTable(4);
//				tableNodalLoads.addCell(getCell("Nó", true));
//				tableNodalLoads.addCell(getCell("Fx", true));
//				tableNodalLoads.addCell(getCell("Fy", true));
//				tableNodalLoads.addCell(getCell("Fz", true));
//				tableNodalLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
//				tableNodalLoads.setWidthPercentage(4 * 14);
//				tableNodalLoads.setHeaderRows(1);
//
//				ArrayList<String> nodes = new ArrayList<String>();
//				nodes.addAll(loading.getNodalLoads().keySet());
//				
//				for (int j = 0; j < nodes.size(); j++) {
//					double fx = loading.getNodalLoads().get(nodes.get(j)).getPointValue(0);
//					double fy = loading.getNodalLoads().get(nodes.get(j)).getPointValue(1);
//					double fz = loading.getNodalLoads().get(nodes.get(j)).getPointValue(2);
//					
//					if (fx != 0.0 || fy != 0.0 || fz != 0.0) {
//						tableNodalLoads.addCell(getCell(nodes.get(j)));
//						tableNodalLoads.addCell(getCell(nf3.format(fx)));
//						tableNodalLoads.addCell(getCell(nf3.format(fy)));
//						tableNodalLoads.addCell(getCell(nf3.format(fz)));
//					}
//				}
//
//				if (tableNodalLoads.getRows().size() > 1) {
//					loadingsInfo.add(loadingsNodalLoads);
//					loadingsInfo.add(tableNodalLoads);
//					loadingsInfo.add(Chunk.NEWLINE);
//				}
//
//				// Element Concentrated Loads
//				Chunk loadingsConcentratedLoads = new Chunk("Cargas Concentradas nos Elementos"); // 0 spaces
//				loadingsConcentratedLoads.setFont(super.getFont("bold"));
//				
//				PdfPTable tableConcentratedLoads = new PdfPTable(5);
//				tableConcentratedLoads.addCell(getCell("Elemento", true));
//				tableConcentratedLoads.addCell(getCell("A", true));
//				tableConcentratedLoads.addCell(getCell("Fx", true));
//				tableConcentratedLoads.addCell(getCell("Fy", true));
//				tableConcentratedLoads.addCell(getCell("Fz", true));
//				tableConcentratedLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
//				tableConcentratedLoads.setWidthPercentage(5 * 14);
//				tableConcentratedLoads.setHeaderRows(1);
//
//				ArrayList<String> elements = new ArrayList<String>();
//				elements.addAll(loading.getElementLoads().keySet());
//				
//				for (int j = 0; j < elements.size(); j++) {
//					PointLoad load = null;
//					
//					// for each element
//					for (int k = 0; k < loading.getElementLoads().get(elements.get(j)).size(); k++) {
//						if (loading.getElementLoads().get(elements.get(j)).get(k) instanceof DomainPontualLoad) {
//							// for each concentrated load
//							for (int l = 0; l < loading.getElementLoads().get(elements.get(j)).get(k).getList().size(); l++) {
//								load = (PointLoad) loading.getElementLoads().get(elements.get(j)).get(k).getList().get(l);
//								
//								double a = load.getLoads().getPoint().getX();
//								double fx = load.getLoads().getPointValue(0);
//								double fy = load.getLoads().getPointValue(1);
//								double fz = load.getLoads().getPointValue(2);
//								
//								if (fx != 0.0 || fy != 0.0 || fz != 0.0) {
//									tableConcentratedLoads.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(0) + "-"
//											+ ((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(1)));
//									tableConcentratedLoads.addCell(getCell(nf3.format(a)));
//									tableConcentratedLoads.addCell(getCell(nf3.format(fx)));
//									tableConcentratedLoads.addCell(getCell(nf3.format(fy)));
//									tableConcentratedLoads.addCell(getCell(nf3.format(fz)));
//								}
//							}
//						}
//					}
//				}
//
//				if (tableConcentratedLoads.getRows().size() > 1) {
//					loadingsInfo.add(loadingsConcentratedLoads);
//					loadingsInfo.add(tableConcentratedLoads);
//					loadingsInfo.add(Chunk.NEWLINE);
//				}
//				
//				// Element Distributed Loads
//				Chunk loadingsDistributedLoads = new Chunk("Cargas Distribuídas nos Elementos"); // 0 spaces
//				loadingsDistributedLoads.setFont(super.getFont("bold"));
//				
//				PdfPTable tableDistributedLoads = new PdfPTable(9);
//				tableDistributedLoads.addCell(getEmptyCell());
//				tableDistributedLoads.addCell(getEmptyCell());
//				tableDistributedLoads.addCell(getEmptyCell());
//				tableDistributedLoads.addCell(getCell("Força em A", true, 3));
//				tableDistributedLoads.addCell(getCell("Força em B", true, 3));
//				tableDistributedLoads.addCell(getCell("Elemento", true));
//				tableDistributedLoads.addCell(getCell("A", true));
//				tableDistributedLoads.addCell(getCell("B", true));
//				tableDistributedLoads.addCell(getCell("Fx", true));
//				tableDistributedLoads.addCell(getCell("Fy", true));
//				tableDistributedLoads.addCell(getCell("Fz", true));
//				tableDistributedLoads.addCell(getCell("Fx", true));
//				tableDistributedLoads.addCell(getCell("Fy", true));
//				tableDistributedLoads.addCell(getCell("Fz", true));
//				tableDistributedLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
//				tableDistributedLoads.setWidthPercentage(9 * 11);
//				tableDistributedLoads.setHeaderRows(2);
//
//				for (int j = 0; j < elements.size(); j++) {
//					PointLoad loadA = null;
//					PointLoad loadB = null;
//					
//					// for each element
//					for (int k = 0; k < loading.getElementLoads().get(elements.get(j)).size(); k++) {
//						// for each distributed load
//						if (loading.getElementLoads().get(elements.get(j)).get(k) instanceof DomainLineLoad) {
//							loadA = (PointLoad) loading.getElementLoads().get(elements.get(j)).get(k).getList().get(0);
//							loadB = (PointLoad) loading.getElementLoads().get(elements.get(j)).get(k).getList().get(1);
//							
//							double a = loadA.getCoord().getX();
//							double b = loadA.getCoord().getX();
//							
//							double fxA = loadA.getLoads().getPointValue(0);
//							double fyA = loadA.getLoads().getPointValue(1);
//							double fzA = loadA.getLoads().getPointValue(2);
//							
//							double fxB = loadB.getLoads().getPointValue(0);
//							double fyB = loadB.getLoads().getPointValue(1);
//							double fzB = loadB.getLoads().getPointValue(2);
//							
//							if (fxA != 0.0 || fyA != 0.0 || fzA != 0.0 || fxB != 0.0 || fyB != 0.0 || fzB != 0.0) {
//								tableDistributedLoads.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(0) + "-"
//										+ ((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(1)));
//								tableDistributedLoads.addCell(getCell(nf3.format(a)));
//								tableDistributedLoads.addCell(getCell(nf3.format(b)));
//								tableDistributedLoads.addCell(getCell(nf3.format(fxA)));
//								tableDistributedLoads.addCell(getCell(nf3.format(fyA)));
//								tableDistributedLoads.addCell(getCell(nf3.format(fzA)));
//								tableDistributedLoads.addCell(getCell(nf3.format(fxB)));
//								tableDistributedLoads.addCell(getCell(nf3.format(fyB)));
//								tableDistributedLoads.addCell(getCell(nf3.format(fzB)));
//							}
//						}
//					}
//				}
//
//				if (tableDistributedLoads.getRows().size() > 2) {
//					loadingsInfo.add(loadingsDistributedLoads);
//					loadingsInfo.add(tableDistributedLoads);
//					loadingsInfo.add(Chunk.NEWLINE);
//				}
//				
//				// Temperature Loads
//				Chunk temperatureLoads = new Chunk("Carregamentos de Temperatura nos Elementos"); // 0 spaces
//				temperatureLoads.setFont(super.getFont("bold"));
//				
//				PdfPTable tableTemperatureLoads = new PdfPTable(4);
//				tableTemperatureLoads.addCell(getCell("Elemento", true));
//				tableTemperatureLoads.addCell(getCell("Ts", true));
//				tableTemperatureLoads.addCell(getCell("Tm", true));
//				tableTemperatureLoads.addCell(getCell("Ti", true));
//				tableTemperatureLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
//				tableTemperatureLoads.setWidthPercentage(4 * 14);
//				tableTemperatureLoads.setHeaderRows(1);
//
//				for (int j = 0; j < super.getDataStructure().getFacesList().size(); j++) {
//					if (loading.getTemperature().containsKey(super.getDataStructure().getFacesList().get(j).getId())) {
//						double ts = loading.getTemperature().get(super.getDataStructure().getFacesList().get(j).getId()).getDoublePointValue().get(0);
//						double tm = loading.getTemperature().get(super.getDataStructure().getFacesList().get(j).getId()).getDoublePointValue().get(1);
//						double ti = loading.getTemperature().get(super.getDataStructure().getFacesList().get(j).getId()).getDoublePointValue().get(2);
//						
//						if (ts != 0.0 || tm != 0.0 || ti != 0.0) {
//							tableTemperatureLoads.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(0) + "-"
//									+ ((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(1)));
//							tableTemperatureLoads.addCell(getCell(nf3.format(ts)));
//							tableTemperatureLoads.addCell(getCell(nf3.format(tm)));
//							tableTemperatureLoads.addCell(getCell(nf3.format(ti)));
//						}
//					}
//				}
//
//				if (tableTemperatureLoads.getRows().size() > 1) {
//					loadingsInfo.add(temperatureLoads);
//					loadingsInfo.add(tableTemperatureLoads);
//					loadingsInfo.add(Chunk.NEWLINE);
//				}
//				
//				// Pre-Strains
//				Chunk loadingsPreStrainsLoads = new Chunk("Esforços Prévios nos Elementos"); // 0 spaces
//				loadingsPreStrainsLoads.setFont(super.getFont("bold"));
//				
//				PdfPTable tablePreStrainsLoads = new PdfPTable(7);
//				tablePreStrainsLoads.addCell(getEmptyCell());
//				tablePreStrainsLoads.addCell(getCell("Nó inicial", true, 3));
//				tablePreStrainsLoads.addCell(getCell("Nó final", true, 3));
//				tablePreStrainsLoads.addCell(getCell("Elemento", true));
//				tablePreStrainsLoads.addCell(getCell("Fx", true));
//				tablePreStrainsLoads.addCell(getCell("Fy", true));
//				tablePreStrainsLoads.addCell(getCell("Fz", true));
//				tablePreStrainsLoads.addCell(getCell("Fx", true));
//				tablePreStrainsLoads.addCell(getCell("Fy", true));
//				tablePreStrainsLoads.addCell(getCell("Fz", true));
//				tablePreStrainsLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
//				tablePreStrainsLoads.setWidthPercentage(7 * 14);
//				tablePreStrainsLoads.setHeaderRows(2);
//
//				for (int j = 0; j < super.getDataStructure().getFacesList().size(); j++) {
//					if (loading.getPreStrains().containsKey(super.getDataStructure().getFacesList().get(j).getId() + "-I") || loading.getPreStrains().containsKey(super.getDataStructure().getFacesList().get(j).getId() + "-F")) {
//						double fxI = loading.getPreStrains().get(super.getDataStructure().getFacesList().get(j).getId() + "-I").getDoublePointValue().get(0);
//						double fyI = loading.getPreStrains().get(super.getDataStructure().getFacesList().get(j).getId() + "-I").getDoublePointValue().get(1);
//						double fzI = loading.getPreStrains().get(super.getDataStructure().getFacesList().get(j).getId() + "-I").getDoublePointValue().get(2);
//						
//						double fxF = loading.getPreStrains().get(super.getDataStructure().getFacesList().get(j).getId() + "-F").getDoublePointValue().get(0);
//						double fyF = loading.getPreStrains().get(super.getDataStructure().getFacesList().get(j).getId() + "-F").getDoublePointValue().get(1);
//						double fzF = loading.getPreStrains().get(super.getDataStructure().getFacesList().get(j).getId() + "-F").getDoublePointValue().get(2);
//						
//						tablePreStrainsLoads.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(0) + "-"
//								+ ((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(1)));
//						tablePreStrainsLoads.addCell(getCell(nf3.format(fxI)));
//						tablePreStrainsLoads.addCell(getCell(nf3.format(fyI)));
//						tablePreStrainsLoads.addCell(getCell(nf3.format(fzI)));
//						tablePreStrainsLoads.addCell(getCell(nf3.format(fxF)));
//						tablePreStrainsLoads.addCell(getCell(nf3.format(fyF)));
//						tablePreStrainsLoads.addCell(getCell(nf3.format(fzF)));
//					}
//				}
//
//				if (tablePreStrainsLoads.getRows().size() > 2) {
//					loadingsInfo.add(loadingsPreStrainsLoads);
//					loadingsInfo.add(tablePreStrainsLoads);
//					loadingsInfo.add(Chunk.NEWLINE);
//				}
//				
//				// Initial Equivalent Nodal Forces
//				Chunk loadingsInitialEqLoads = new Chunk("Carregamentos Nodais Iniciais Equivalentes nos Elementos"); // 0 spaces
//				loadingsInitialEqLoads.setFont(super.getFont("bold"));
//				
//				PdfPTable tableInitialEqLoads = new PdfPTable(7);
//				tableInitialEqLoads.addCell(getEmptyCell());
//				tableInitialEqLoads.addCell(getCell("Nó inicial", true, 3));
//				tableInitialEqLoads.addCell(getCell("Nó final", true, 3));
//				tableInitialEqLoads.addCell(getCell("Elemento", true));
//				tableInitialEqLoads.addCell(getCell("Fx", true));
//				tableInitialEqLoads.addCell(getCell("Fy", true));
//				tableInitialEqLoads.addCell(getCell("Fz", true));
//				tableInitialEqLoads.addCell(getCell("Fx", true));
//				tableInitialEqLoads.addCell(getCell("Fy", true));
//				tableInitialEqLoads.addCell(getCell("Fz", true));
//				tableInitialEqLoads.setHorizontalAlignment(Element.ALIGN_LEFT);
//				tableInitialEqLoads.setWidthPercentage(7 * 14);
//				tableInitialEqLoads.setHeaderRows(2);
//
//				for (int j = 0; j < super.getDataStructure().getFacesList().size(); j++) {
//					if (loading.getInitialEquivalentNodalLoads().containsKey(super.getDataStructure().getFacesList().get(j).getId() + "-I") || loading.getInitialEquivalentNodalLoads().containsKey(super.getDataStructure().getFacesList().get(j).getId() + "-F")) {
//						double fxI = loading.getInitialEquivalentNodalLoads().get(super.getDataStructure().getFacesList().get(j).getId() + "-I").getDoublePointValue().get(0);
//						double fyI = loading.getInitialEquivalentNodalLoads().get(super.getDataStructure().getFacesList().get(j).getId() + "-I").getDoublePointValue().get(1);
//						double fzI = loading.getInitialEquivalentNodalLoads().get(super.getDataStructure().getFacesList().get(j).getId() + "-I").getDoublePointValue().get(2);
//						
//						double fxF = loading.getInitialEquivalentNodalLoads().get(super.getDataStructure().getFacesList().get(j).getId() + "-F").getDoublePointValue().get(0);
//						double fyF = loading.getInitialEquivalentNodalLoads().get(super.getDataStructure().getFacesList().get(j).getId() + "-F").getDoublePointValue().get(1);
//						double fzF = loading.getInitialEquivalentNodalLoads().get(super.getDataStructure().getFacesList().get(j).getId() + "-F").getDoublePointValue().get(2);
//
//						tableInitialEqLoads.addCell(getCell(((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(0) + "-"
//								+ ((ArrayList<String>) super.getDataStructure().getFacesList().get(j).getValue("Incidence")).get(1)));
//						tableInitialEqLoads.addCell(getCell(nf3.format(fxI)));
//						tableInitialEqLoads.addCell(getCell(nf3.format(fyI)));
//						tableInitialEqLoads.addCell(getCell(nf3.format(fzI)));
//						tableInitialEqLoads.addCell(getCell(nf3.format(fxF)));
//						tableInitialEqLoads.addCell(getCell(nf3.format(fyF)));
//						tableInitialEqLoads.addCell(getCell(nf3.format(fzF)));
//					}
//				}
//
//				if (tableInitialEqLoads.getRows().size() > 2) {
//					loadingsInfo.add(loadingsInitialEqLoads);
//					loadingsInfo.add(tableInitialEqLoads);
//					loadingsInfo.add(Chunk.NEWLINE);
//				}
//				
//			}
//			
//			// adding the Loadings Data to the document
//			Paragraph loadingsInfoP = new Paragraph(loadingsInfo);
//			loadingsInfoP.setSpacingBefore(5);
//			loadingsInfoP.setSpacingAfter(20);
//			document.add(loadingsInfoP);
//			
//			// division line
////			PdfContentByte line3 = super.getPdfWriter().getDirectContent();
////			line3.setColorStroke(BaseColor.BLACK);
////			line3.setLineCap(PdfContentByte.LINE_CAP_ROUND);
////			line3.setLineWidth(1.5f);
////			line3.moveTo(72, y);
////			line3.lineTo(523, y);
////			line3.closePathStroke();
//			
///**************************************************   OUTPUT DATA INFO   **************************************************/
//			
//			// Output Data info
//			Phrase outputInfo = new Phrase();
//			
//			Chunk outputTitle = new Chunk("Dados de Saída"); // 0 spaces
//			outputTitle.setFont(new Font(FontFamily.HELVETICA, 15.0f, Font.BOLD));
//			outputInfo.add(outputTitle);
//			
//			outputInfo.add(Chunk.NEWLINE);
//			outputInfo.add(Chunk.NEWLINE);
//			
//			// Nodal Displacements
//			Chunk outputDisplacements = new Chunk("Deslocamentos Nodais"); // 0 spaces
//			outputDisplacements.setFont(super.getFont("bold"));
//			outputInfo.add(outputDisplacements);
//			
//			PdfPTable tableDisp = new PdfPTable(4);
//			tableDisp.addCell(getCell("Nó", true));
//			tableDisp.addCell(getCell("Dx", true));
//			tableDisp.addCell(getCell("Dy", true));
//			tableDisp.addCell(getCell("Dz", true));
//			tableDisp.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableDisp.setWidthPercentage(4 * 14);
//			tableDisp.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
//				tableDisp.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
//				tableDisp.addCell(getCell(nfS.format(super.getDataStructure().getVerticesList().get(i).getValue("Displacement-Dx"))));
//				tableDisp.addCell(getCell(nfS.format(super.getDataStructure().getVerticesList().get(i).getValue("Displacement-Dy"))));
//				tableDisp.addCell(getCell(nfS.format(super.getDataStructure().getVerticesList().get(i).getValue("Displacement-Dz"))));
//			}
//			
//			outputInfo.add(tableDisp);
//			outputInfo.add(Chunk.NEWLINE);
//			
//			// Actions on the Supports
//			Chunk outputActions = new Chunk("Reações nos Apoios Inelásticos"); // 0 spaces
//			outputActions.setFont(super.getFont("bold"));
//			
//			PdfPTable tableActions = new PdfPTable(4);
//			tableActions.addCell(getCell("Nó", true));
//			tableActions.addCell(getCell("Fx", true));
//			tableActions.addCell(getCell("Fy", true));
//			tableActions.addCell(getCell("Fz", true));
//			tableActions.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableActions.setWidthPercentage(4 * 14);
//			tableActions.setHeaderRows(1);
//			
//			for (int i = 0; i < super.getDataStructure().getVerticesList().size(); i++) {
//				boolean fx = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dx") + "");
//				boolean fy = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dy") + "");
//				boolean fz = Boolean.parseBoolean(super.getDataStructure().getVerticesList().get(i).getValue("RESTRAINTS-Dz") + "");
//				
//				if (fx || fy || fz) {
//					tableActions.addCell(getCell(super.getDataStructure().getVerticesList().get(i).getId()));
//					tableActions.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getValue("Unknown Force-Dx"))));
//					tableActions.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getValue("Unknown Force-Dy"))));
//					tableActions.addCell(getCell(nf3.format(super.getDataStructure().getVerticesList().get(i).getValue("Unknown Force-Dz"))));
//				}
//			}
//			
//			if (tableActions.getRows().size() > 1) {
//				outputInfo.add(outputActions);
//				outputInfo.add(tableActions);
//				outputInfo.add(Chunk.NEWLINE);
//			}
//			
//			// Actions on the Element's Extremities
//			Chunk outputActionsElements = new Chunk("Ações nas Extremidades dos Elementos"); // 0 spaces
//			outputActionsElements.setFont(super.getFont("bold"));
//			outputInfo.add(outputActionsElements);
//			
//			PdfPTable tableActionsElements = new PdfPTable(7);
//			tableActionsElements.addCell(getEmptyCell());
//			tableActionsElements.addCell(getCell("Nó Inicial", true, 3));
//			tableActionsElements.addCell(getCell("Nó Final", true, 3));
//			tableActionsElements.addCell(getCell("Elemento", true));
//			tableActionsElements.addCell(getCell("Fx", true));
//			tableActionsElements.addCell(getCell("Fy", true));
//			tableActionsElements.addCell(getCell("Fz", true));
//			tableActionsElements.addCell(getCell("Fx", true));
//			tableActionsElements.addCell(getCell("Fy", true));
//			tableActionsElements.addCell(getCell("Fz", true));
//			tableActionsElements.setHorizontalAlignment(Element.ALIGN_LEFT);
//			tableActionsElements.setWidthPercentage(7 * 14);
//			tableActionsElements.setHeaderRows(2);
//			
//			for (int i = 0; i < super.getDataStructure().getEdgesList().size(); i++) {
//				tableActionsElements.addCell(getCell(super.getDataStructure().getEdgesList().get(i).getVStart().getId() + "-" + super.getDataStructure().getEdgesList().get(i).getVEnd().getId()));
//				
//				for (int j = 0; j < super.getCombinable().getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
//					String key = super.getCombinable().getAnalysisModel().getDualInternalVariablesLabels()[j] + "-i";
//					tableActionsElements.addCell(getCell(nf3.format(Double.parseDouble(super.getDataStructure().getFacesList().get(i).getValue(key) + ""))));
//				}
//				
//				for (int j = 0; j < super.getCombinable().getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
//					String key = super.getCombinable().getAnalysisModel().getDualInternalVariablesLabels()[j] + "-f";
//					tableActionsElements.addCell(getCell(nf3.format(Double.parseDouble(super.getDataStructure().getFacesList().get(i).getValue(key) + ""))));
//				}
//			}
//			
//			for (int i = 0; i < tableActionsElements.getChunks().size(); i++) {
//				tableActionsElements.getChunks().get(i).setFont(super.getFont("table"));
//			}
//			
//			outputInfo.add(tableActionsElements);
//			outputInfo.add(Chunk.NEWLINE);
//			
//			// adding the Output Data to the document
//			Paragraph outputInfoP = new Paragraph(outputInfo);
//			outputInfoP.setSpacingBefore(5);
//			outputInfoP.setSpacingAfter(20);
//			document.add(outputInfoP);
//
//			document.close();
//			
///**************************************************   HEADER & FOOTER   **************************************************/
//
//			PdfReader reader = new PdfReader(super.getPath().split(".pdf")[0] + "-temp.pdf");
//			PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(super.getPath()));
//			
//			BaseFont baseFont = null;
//			baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
//			
//			String name = super.getPath().split("/")[super.getPath().split("/").length - 1].split(".pdf")[0] + ".isn";
//			
//			Phrase headerPhrase = null;
//			
//			if (name.length() < 20) {
//				Chunk header = new Chunk("INSANE - Interactive Structural Analysis Environment");
//				header.setFont(super.getFont("normal"));
//				headerPhrase = new Phrase(header);
//			} else if (name.length() < 60) {
//				Chunk header = new Chunk("INSANE");
//				header.setFont(super.getFont("normal"));
//				headerPhrase = new Phrase(header);
//			} else {
//				//Chunk header = new Chunk("");
//				//header.setFont(font);
//				//headerPhrase = new Phrase(header);
//			}
//			
//			Chunk docName = new Chunk(name);
//			docName.setFont(super.getFont("normal"));
//			Phrase docNamePhrase = new Phrase(docName);
//			
//			for (int i = 1; i < reader.getNumberOfPages() + 1; i++) {
//				if (i > 1) {
//					PdfContentByte cb = stamper.getOverContent(i);
//					ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, headerPhrase, 72, 785, 0);
//					ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT, docNamePhrase, 523, 785, 0);
//					
//					PdfContentByte line = stamper.getOverContent(i);
//					line.setColorStroke(BaseColor.BLACK);
//					line.setLineCap(PdfContentByte.LINE_CAP_ROUND);
//					line.setLineWidth(1.5f);
//					line.moveTo(72, 775);
//					line.lineTo(523, 775);
//					line.closePathStroke();
//				}
//				
//				String text = "Página " + i + " de " + reader.getNumberOfPages();
//				float textBase = document.bottom() - 20;
//				float textSize = baseFont.getWidthPoint(text, 12);
//				
//				PdfContentByte cb = stamper.getOverContent(i);
//				cb.beginText();
//				cb.setFontAndSize(baseFont, 12);
//				cb.setTextMatrix(document.right() - textSize, textBase);
//				cb.showText(text);
//				cb.endText();
//			}
//			
//			stamper.close();
//			
//		} catch (DocumentException de) {
//			System.err.println("PlaneFrameStaticLinearReport - " + de.getMessage());
//			okay = false;
//		} catch (NullPointerException ne) {
//			System.err.println("PlaneFrameStaticLinearReport - " + ne.getMessage());
//			okay = false;
//		} catch (IOException ioe) {
//			System.err.println("PlaneFrameStaticLinearReport - " + ioe.getMessage());
//			okay = false;
//		}
//		
//		return okay;
//	}
//	
//	/**
//	 * A method to get a PdfPCell already formated.
//	 * @return The PdfPCell
//	 */
//	private PdfPCell getEmptyCell() {
//		Chunk c = new Chunk("");
//		Phrase p = new Phrase(c);
//		PdfPCell cell = new PdfPCell(p);
//		cell.setBorder(Rectangle.NO_BORDER);
//		return cell;
//	}
//	
//	/**
//	 * A method to get a PdfPCell already formated.
//	 * @param s The PdfPCell text
//	 * @return The PdfPCell
//	 */
//	private PdfPCell getCell(String s) {
//		Chunk c = new Chunk(s + "");
//		c.setFont(super.getFont("table"));
//		Phrase p = new Phrase(c);
//		PdfPCell cell = new PdfPCell(p);
//		cell.setBorderWidth(1);
//		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
//		return cell;
//	}
//	
//	/**
//	 * A method to get a PdfPCell already formated.
//	 * @param s The PdfPCell text
//	 * @param bgColor True if the cell has a light gray background color
//	 * @return The PdfPCell
//	 */
//	private PdfPCell getCell(String s, boolean bgColor) {
//		Chunk c = new Chunk(s + "");
//		c.setFont(super.getFont("table"));
//		Phrase p = new Phrase(c);
//		PdfPCell cell = new PdfPCell(p);
//		cell.setBorderWidth(1);
//		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
//		if (bgColor) {
//			cell.setBackgroundColor(new BaseColor(217, 217, 217));
//		}
//		return cell;
//	}
//	
//	/**
//	 * A method to get a PdfPCell already formated.
//	 * @param s The PdfPCell text
//	 * @param bgColor True if the cell has a light gray background color
//	 * @param span The column span
//	 * @return The PdfPCell
//	 */
//	private PdfPCell getCell(String s, boolean bgColor, int span) {
//		Chunk c = new Chunk(s + "");
//		c.setFont(super.getFont("table"));
//		Phrase p = new Phrase(c);
//		PdfPCell cell = new PdfPCell(p);
//		cell.setBorderWidth(1);
//		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
//		if (bgColor) {
//			cell.setBackgroundColor(new BaseColor(217, 217, 217));
//		}
//		cell.setColspan(span);
//		return cell;
//	}

}
