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
package br.ufmg.dees.insane.model.gfemModel.discontinuity;

import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a discontinuity by GFEM.
 * 
 * @author Leandro Lopes, Roque Pitangueira
 * @since May 2015
 */
public class DiscontinuityByGFEM {
	
	/** The label of this Discontinuity. */
	private String label;

	/** The first point of this discontinuity. */
	private IPoint3d firstPoint;

	/** The second point of this discontinuity. */
	private IPoint3d secondPoint;

	/** The discontinuous enrichment. */
	private DiscontinuousEnrichment enrichment = new DiscontinuousEnrichment();
	
	/** The Model. */
	private Model model;
	
	/** Model's Elements list. */
	private ArrayList<Element> elements;
	
	/** List of elements with this discontinuity. */
	private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();		
	
	/** List of nodes enriched with this discontinuity. */
	private ArrayList<Node> nodesEnriched = new ArrayList<Node>();	
		
	/** List of nodes that will not be enriched, among those belonging to the elements containing this discontinuity. */
	private ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();	
	
	/* The keys */
	
	/** The first point of discontinuity in the element. */
	public static final String ELM_FIRST_POINT = "ELM_FIRST_POINT";
	
	/** The second point of discontinuity in the element. */
	public static final String ELM_SECOND_POINT = "ELM_SECOND_POINT";
	
	/**
	 * The default constructor of this Discontinuity.
	 */	
	public DiscontinuityByGFEM() {
		
	}
		
	/**
	 * The constructor of this Discontinuity with parameters.
	 * @param firstPoint The first point of this linear Discontinuity.
	 * @param secondPoint The second point of this linear Discontinuity.
	 * @param label Discontinuity's label.
	 * @param model The Model.
	 */
	public DiscontinuityByGFEM(IPoint3d firstPoint, IPoint3d secondPoint, String label, Model model) {
		this.firstPoint = firstPoint;
		this.secondPoint = secondPoint;
		this.label = label;
		this.model = model;
		this.elements = model.getElementsList();
		
		this.enrichment.setLabel(label);
		this.enrichment.setFirstPoint(firstPoint);
		this.enrichment.setSecondPoint(secondPoint);
		
		this.init();
	}
	
	/**
	 * Initializes the representation of discontinuity by the nodal enrichment with discontinuous function.
	 */
	@SuppressWarnings("unchecked")
	private void init() {
		boolean onlyOneElement = false;
		IPoint3d pIni;
		IPoint3d pFin;
		IPoint3d extendedIntersection;
		
		// Sets the element that contains the first point of the discontinuity.
		for (int i = 0; i < elements.size(); i++) {
			if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getIncidence())) {
				if (ComputationalGeometry.isPointInOrOnPolygon(secondPoint, elements.get(i).getIncidence())) {
					elemDiscontinuity.add(elements.get(i));
					onlyOneElement = true;
					break;
				} else {
					if (ComputationalGeometry.isPointInPolygon(firstPoint, elements.get(i).getIncidence())) {
						elemDiscontinuity.add(elements.get(i));
						break;
					} else {
						boolean stop = false;
						for (int j = 0; j < elements.get(i).getIncidence().size(); j++) {
							pIni = elements.get(i).getIncidence().get(j);
							if ((j + 1) != elements.get(i).getIncidence().size()) {
								pFin = elements.get(i).getIncidence().get(j + 1);
							} else {
								pFin = elements.get(i).getIncidence().get(0);
							}
							if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
								elemDiscontinuity.add(elements.get(i));
								stop = true;
								break;
							}							
						}
						if (stop) {
							break;
						}
					}
				}
			}
		}
		
		// Sets other elements, if more than one element interacts with the discontinuity
		if (!onlyOneElement) {
			// Sets the element that contains the second (last) point of the discontinuity.
			for (int i = 0; i < elements.size(); i++) {
				if (ComputationalGeometry.isPointInOrOnPolygon(secondPoint, elements.get(i).getIncidence())) {
					if (ComputationalGeometry.isPointInPolygon(secondPoint, elements.get(i).getIncidence())) {
						elemDiscontinuity.add(elements.get(i));
						break;
					} else {
						boolean stop = false;
						for (int j = 0; j < elements.get(i).getIncidence().size(); j++) {
							pIni = elements.get(i).getIncidence().get(j);
							if ((j + 1) != elements.get(i).getIncidence().size()) {
								pFin = elements.get(i).getIncidence().get(j + 1);
							} else {
								pFin = elements.get(i).getIncidence().get(0);
							}
							if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
								elemDiscontinuity.add(elements.get(i));
								stop = true;
								break;
							}							
						}
						if (stop) {
							break;
						}	
					}	
				}
			}
			
			// Define the other elements that contain this discontinuity.			
			for (int i = 0; i < elements.size(); i++) {
				for (int j = 0; j < elements.get(i).getIncidence().size(); j++) {
					pIni = elements.get(i).getIncidence().get(j);
					if ((j + 1) != elements.get(i).getIncidence().size()) {
						pFin = elements.get(i).getIncidence().get(j + 1);
					} else {
						pFin = elements.get(i).getIncidence().get(0);
					}
					if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
						if (!elemDiscontinuity.contains(elements.get(i))) {
							elemDiscontinuity.add(elements.get(i));
							break;							
						}
					}								
				}
			}	
		}
		
		// Sets the first and the last point of interaction of the discontinuity with each intercepted elements.
		if (onlyOneElement) {
			elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_FIRST_POINT, firstPoint);
			elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_SECOND_POINT, secondPoint);
		} else {
			// The first element.
			elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_FIRST_POINT, firstPoint);
			for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
				pIni = elemDiscontinuity.get(0).getIncidence().get(i);
				if ((i + 1) != elemDiscontinuity.get(0).getIncidence().size()) {
					pFin = elemDiscontinuity.get(0).getIncidence().get(i + 1);
				} else {
					pFin = elemDiscontinuity.get(0).getIncidence().get(0);
				}
				if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
					elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_SECOND_POINT, ComputationalGeometry.intersection(firstPoint, secondPoint, pIni, pFin));
					break;
				}								
			}
			
			// The second (last) element.
			for (int i = 0; i < elemDiscontinuity.get(1).getIncidence().size(); i++) {
				pIni = elemDiscontinuity.get(1).getIncidence().get(i);
				if ((i + 1) != elemDiscontinuity.get(1).getIncidence().size()) {
					pFin = elemDiscontinuity.get(1).getIncidence().get(i + 1);
				} else {
					pFin = elemDiscontinuity.get(1).getIncidence().get(0);
				}
				if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
					elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_FIRST_POINT, ComputationalGeometry.intersection(firstPoint, secondPoint, pIni, pFin));
					break;
				}								
			}
			elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_SECOND_POINT, secondPoint);
			
			// The other elements.
			ArrayList<IPoint3d> intersection = new ArrayList<IPoint3d>(2);
			for (int i = 2; i < elemDiscontinuity.size(); i++) {
				intersection.clear();
				for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
					pIni = elemDiscontinuity.get(i).getIncidence().get(j);
					if ((j + 1) != elemDiscontinuity.get(i).getIncidence().size()) {
						pFin = elemDiscontinuity.get(i).getIncidence().get(j + 1);
					} else {
						pFin = elemDiscontinuity.get(i).getIncidence().get(0);
					}
					if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
						intersection.add(ComputationalGeometry.intersection(firstPoint, secondPoint, pIni, pFin));
						if (intersection.size() == 2) {
							if (firstPoint.distance(intersection.get(0)) < firstPoint.distance(intersection.get(1))) {
								elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_FIRST_POINT, intersection.get(0));
								elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_SECOND_POINT, intersection.get(1));								
							} else {
								elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_FIRST_POINT, intersection.get(1));
								elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGFEM.ELM_SECOND_POINT, intersection.get(0));								
							}
							break;							
						}
					}				
				}
			}
		}

		System.out.println("\nElements that contain the discontinuity " + label + ": \n");
		for (int i = 0; i < elemDiscontinuity.size(); i++) {
			pIni = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGFEM.ELM_FIRST_POINT);
			pFin = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGFEM.ELM_SECOND_POINT);
			System.out.println(elemDiscontinuity.get(i).getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: "  + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());
		}
		
		// Sets the nodes that will not be enriched, among those belonging to the elements containing this discontinuity.
		ArrayList<ElementLine> firstElementEdges;
		ArrayList<ElementLine> lastElementEdges;	
		
		if (onlyOneElement) {
			// The single element.
			firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
			
			if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getIncidence()) && ComputationalGeometry.isPointInPolygon(secondPoint, elemDiscontinuity.get(0).getIncidence())) {
				for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
					if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
						nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
					}
				}
			} else if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getIncidence()) || ComputationalGeometry.isPointInPolygon(secondPoint, elemDiscontinuity.get(0).getIncidence())) {
				IPoint3d pointOnEdge;
				if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getIncidence())) {
					pointOnEdge = secondPoint;
				} else {
					pointOnEdge = firstPoint;
				}				
				
				ElementLine edgeDiscontinuityTip = new ElementLine();
				boolean isOuterContourEdge = true;							
				for (int i = 0; i < firstElementEdges.size(); i++) {
					pIni = firstElementEdges.get(i).getNodes().get(0);
					pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);			
					if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
						edgeDiscontinuityTip = firstElementEdges.get(i);
						break;
					}
				}			
				pIni = edgeDiscontinuityTip.getNodes().get(0);
				pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);				
				int cont = 0;
				for (int i = 0; i < elements.size(); i++) {
					if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
						cont++;
						if (cont == 2) {
							isOuterContourEdge = false;
							break;
						}
					}
				}
				
				if (!isOuterContourEdge) {
					for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
						if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
							nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
						}
					}				
				} else {
					ElementLine edgeInterceptedByExtension = new ElementLine();
					for (int i = 0; i < firstElementEdges.size(); i++) {
						pIni = firstElementEdges.get(i).getNodes().get(0);
						pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);			
						if (!ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
							extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, secondPoint, pIni, pFin);
							if (extendedIntersection != null) {
								if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
									edgeInterceptedByExtension = firstElementEdges.get(i);
									break;
								}						
							}
						}
					}
					
					for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
						if (!edgeDiscontinuityTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i)) || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
							if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
								nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
							}							
						}
					}	
				}	
			} else {
				ElementLine edgeDiscontinuityFirstTip = new ElementLine();
				boolean isFirstOuterContourEdge = true;				
				for (int i = 0; i < firstElementEdges.size(); i++) {
					pIni = firstElementEdges.get(i).getNodes().get(0);
					pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);			
					if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
						edgeDiscontinuityFirstTip = firstElementEdges.get(i);
						break;
					}
				}
				pIni = edgeDiscontinuityFirstTip.getNodes().get(0);
				pFin = edgeDiscontinuityFirstTip.getNodes().get(edgeDiscontinuityFirstTip.getNodes().size() - 1);				
				int cont = 0;
				for (int i = 0; i < elements.size(); i++) {
					if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
						cont++;
						if (cont == 2) {
							isFirstOuterContourEdge = false;
							break;
						}
					}
				}				
				
				ElementLine edgeDiscontinuityLastTip = new ElementLine();
				boolean isLastOuterContourEdge = true;	
				for (int i = 0; i < firstElementEdges.size(); i++) {
					pIni = firstElementEdges.get(i).getNodes().get(0);
					pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);			
					if (ComputationalGeometry.isPointOnStraightLine(secondPoint, pIni, pFin)) {
						edgeDiscontinuityLastTip = firstElementEdges.get(i);
						break;
					}
				}
				pIni = edgeDiscontinuityLastTip.getNodes().get(0);
				pFin = edgeDiscontinuityLastTip.getNodes().get(edgeDiscontinuityLastTip.getNodes().size() - 1);
				cont = 0;
				for (int i = 0; i < elements.size(); i++) {
					if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
						cont++;
						if (cont == 2) {
							isLastOuterContourEdge = false;
							break;
						}
					}
				}				
				
				if (!isFirstOuterContourEdge && !isLastOuterContourEdge) {
					for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
						if (edgeDiscontinuityFirstTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i)) || edgeDiscontinuityLastTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
							if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
								nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
							}							
						}
					}		
				} else if (!isFirstOuterContourEdge) {
					for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
						if (edgeDiscontinuityFirstTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
							if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
								nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
							}							
						}
					}							
				} else if (!isLastOuterContourEdge) {
					for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
						if (edgeDiscontinuityLastTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
							if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
								nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
							}							
						}
					}					
				}	
			}	
		} else {
			firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
			lastElementEdges = elemDiscontinuity.get(1).getShape().getLines(elemDiscontinuity.get(1).getIncidence());			

			// The first element.					
			if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getIncidence())) {
				ElementLine interceptedEdge = new ElementLine();
				for (int i = 0; i < firstElementEdges.size(); i++) {
					pIni = firstElementEdges.get(i).getNodes().get(0);
					pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
					if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
						interceptedEdge = firstElementEdges.get(i);
						break;
					}	
				}
				
				ElementLine edgeInterceptedByExtension = new ElementLine();
				for (int i = 0; i < firstElementEdges.size(); i++) {
					pIni = firstElementEdges.get(i).getNodes().get(0);
					pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);			
					if (!ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
						extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, secondPoint, pIni, pFin);
						if (extendedIntersection != null) {
							if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
								edgeInterceptedByExtension = firstElementEdges.get(i);
								break;
							}						
						}
					}
				}
				
				for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
					if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i)) || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
						if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
							nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
						}							
					}
				}
				
			} else {
				ElementLine edgeDiscontinuityTip = new ElementLine();
				boolean isOuterContourEdge = true;
				for (int i = 0; i < firstElementEdges.size(); i++) {
					pIni = firstElementEdges.get(i).getNodes().get(0);
					pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);			
					if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
						edgeDiscontinuityTip = firstElementEdges.get(i);
						break;
					}
				}

				pIni = edgeDiscontinuityTip.getNodes().get(0);
				pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
				int cont = 0;
				for (int i = 0; i < elements.size(); i++) {
					if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
						cont++;
						if (cont == 2) {
							isOuterContourEdge = false;
							break;
						}
					}
				}
				
				if (!isOuterContourEdge) {
					for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
						if (edgeDiscontinuityTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
							if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
								nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
							}							
						}
					}					
				}				
			}
			
			// The second (last) element.
			if (ComputationalGeometry.isPointInPolygon(secondPoint, elemDiscontinuity.get(1).getIncidence())) {
				ElementLine interceptedEdge = new ElementLine();
				for (int i = 0; i < lastElementEdges.size(); i++) {
					pIni = lastElementEdges.get(i).getNodes().get(0);
					pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
					if (ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
						interceptedEdge = lastElementEdges.get(i);
						break;
					}	
				}
				
				ElementLine edgeInterceptedByExtension = new ElementLine();
				for (int i = 0; i < lastElementEdges.size(); i++) {
					pIni = lastElementEdges.get(i).getNodes().get(0);
					pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);			
					if (!ComputationalGeometry.intersects(firstPoint, secondPoint, pIni, pFin)) {
						extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, secondPoint, pIni, pFin);
						if (extendedIntersection != null) {
							if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
								edgeInterceptedByExtension = lastElementEdges.get(i);
								break;
							}						
						}
					}
				}
				
				for (int i = 0; i < elemDiscontinuity.get(1).getIncidence().size(); i++) {
					if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i)) || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i))) {
						if (!nodesNotEnriched.contains(elemDiscontinuity.get(1).getIncidence().get(i).getNode())) {
							nodesNotEnriched.add(elemDiscontinuity.get(1).getIncidence().get(i).getNode());
						}							
					}
				}
				
			} else {
				ElementLine edgeDiscontinuityTip = new ElementLine();
				boolean isOuterContourEdge = true;
				for (int i = 0; i < lastElementEdges.size(); i++) {
					pIni = lastElementEdges.get(i).getNodes().get(0);
					pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);			
					if (ComputationalGeometry.isPointOnStraightLine(secondPoint, pIni, pFin)) {
						edgeDiscontinuityTip = lastElementEdges.get(i);
						break;
					}
				}

				pIni = edgeDiscontinuityTip.getNodes().get(0);
				pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
				int cont = 0;
				for (int i = 0; i < elements.size(); i++) {
					if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
						cont++;
						if (cont == 2) {
							isOuterContourEdge = false;
							break;
						}
					}
				}
				
				if (!isOuterContourEdge) {
					for (int i = 0; i < elemDiscontinuity.get(1).getIncidence().size(); i++) {
						if (edgeDiscontinuityTip.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i))) {
							if (!nodesNotEnriched.contains(elemDiscontinuity.get(1).getIncidence().get(i).getNode())) {
								nodesNotEnriched.add(elemDiscontinuity.get(1).getIncidence().get(i).getNode());
							}							
						}
					}					
				}				
			}	
		}
		
		// Sets nodes to be enriched.
		for (int i = 0; i < elemDiscontinuity.size(); i++) {
			for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
				if (!nodesNotEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode()) && !nodesEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
					nodesEnriched.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
				}
			}
		}
			
		// Enriching the nodes.
		for (int i = 0; i < nodesEnriched.size(); i++) {
			ArrayList<String> dOFLabels = elements.get(0).getAnalysisModel().getDOFLabels().getPointValue();
			
			// Assigns enrichment.
			if (nodesEnriched.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
				((ArrayList<EnrichmentType>) nodesEnriched.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichment);
			} else {
				ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
				enrich.add(enrichment);
				nodesEnriched.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
			}
			
			// Includes DOFLabels relating to enrichment.
			if (nodesEnriched.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
				for (int j = 0; j < dOFLabels.size(); j++) {
					((StringPointValues) nodesEnriched.get(i).getNodeValues().get(Node.DOF_LABELS)).addPointValue(label + "-" + dOFLabels.get(j));
				}
			} else {
				StringPointValues spvDOFLabels = new StringPointValues();
				for (int j = 0; j < dOFLabels.size(); j++) {
					spvDOFLabels.addPointValue(dOFLabels.get(j));
				}
				for (int j = 0; j < dOFLabels.size(); j++) {
					spvDOFLabels.addPointValue(label + "-" + dOFLabels.get(j));
				}
				nodesEnriched.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);	
			}
			
			// Includes restraint relating to enrichment.
			if (nodesEnriched.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
				for (int j = 0; j < dOFLabels.size(); j++) {
					((BooleanPointValues) nodesEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
				}
			}
			
			// Includes spring relating to enrichment, if the node requires this information.
			if (nodesEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
				for (int j = 0; j < dOFLabels.size(); j++) {
					((DoublePointValues) nodesEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
				}
			}
			
			// Includes pre state variable relating to enrichment, if the node requires this information.
			if (nodesEnriched.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
				for (int j = 0; j < dOFLabels.size(); j++) {
					((DoublePointValues) nodesEnriched.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
				}
			}
		
			// Includes element pre state variable relating to enrichment, if the node requires this information.
			if (nodesEnriched.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
				for (int j = 0; j < dOFLabels.size(); j++) {
					((DoublePointValues) nodesEnriched.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
				}
			}
			
			// Includes nodal loads relating to enrichment, if the node requires this information.
			for (int j = 0; j < model.getLoadingList().size(); j++) {
				if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesEnriched.get(i))) {
					for (int k = 0; k < dOFLabels.size(); k++) {
						model.getLoadingList().get(j).getNodalValues().get(nodesEnriched.get(i)).addPointValue(0.0);						
					}
				}
			}	
		}

		System.out.println("\nEnriched nodes due to the discontinuity " + label + ": \n");
		for (int i = 0; i < nodesEnriched.size(); i++) {
			System.out.println(nodesEnriched.get(i).getLabel());
		}
	}

	/**
	 * Updates the representation of discontinuity due to the propagation.
	 */
	public void update() {
		
	}

	/**
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * @return the firstPoint
	 */
	public IPoint3d getFirstPoint() {
		return firstPoint;
	}

	/**
	 * @param firstPoint the firstPoint to set
	 */
	public void setFirstPoint(IPoint3d firstPoint) {
		this.firstPoint = firstPoint;
	}

	/**
	 * @return the secondPoint
	 */
	public IPoint3d getSecondPoint() {
		return secondPoint;
	}

	/**
	 * @param secondPoint the secondPoint to set
	 */
	public void setSecondPoint(IPoint3d secondPoint) {
		this.secondPoint = secondPoint;
	}

	/**
	 * @return the enrichment
	 */
	public DiscontinuousEnrichment getEnrichment() {
		return enrichment;
	}

	/**
	 * @param enrichment the enrichment to set
	 */
	public void setEnrichment(DiscontinuousEnrichment enrichment) {
		this.enrichment = enrichment;
	}

	/**
	 * @return the elements
	 */
	public ArrayList<Element> getElements() {
		return elements;
	}

	/**
	 * @param elements the elements to set
	 */
	public void setElements(ArrayList<Element> elements) {
		this.elements = elements;
	}

	/**
	 * @return the elemDiscontinuity
	 */
	public ArrayList<Element> getElemDiscontinuity() {
		return elemDiscontinuity;
	}

	/**
	 * @param elemDiscontinuity the elemDiscontinuity to set
	 */
	public void setElemDiscontinuity(ArrayList<Element> elemDiscontinuity) {
		this.elemDiscontinuity = elemDiscontinuity;
	}

	/**
	 * @return the nodesEnriched
	 */
	public ArrayList<Node> getNodesEnriched() {
		return nodesEnriched;
	}

	/**
	 * @param nodesEnriched the nodesEnriched to set
	 */
	public void setNodesEnriched(ArrayList<Node> nodesEnriched) {
		this.nodesEnriched = nodesEnriched;
	}
	
}
