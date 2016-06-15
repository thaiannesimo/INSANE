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
package br.ufmg.dees.insane.solution.parser;

import java.awt.Polygon;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.solution.J_integral.J_integralPath;
import br.ufmg.dees.insane.solution.J_integral.stressMethod;

/**
 * A class representing a fem parser for LEFM crack propagation process.
 * @author Mohammad Malekan, Samuel Penna, Felicio Barros, Roque Pitangueira
 * @since June 2016
 */
public class femParser {
	
	private FemModel model;
	private ComputationalGeometry geometry;
//	private Polygon outerPoly;
//	private Polygon innerPoly;
	private ArrayList<ArrayList<Double>> nodesOnOuterPoly = new ArrayList<ArrayList<Double>>();
	private J_integralPath j_IntegralPath;
	private stressMethod stressMethod;

	/**
	 * 
	 * @return
	 */
	public Polygon getOuterPolygon() {
		J_integralPath j_IntegralPath = new J_integralPath();
		double radius = j_IntegralPath.getPathOuterRadius();
		Polygon outerPoly;
		double[] theta0 = {45, 135, 225, 315};
		
		int xp[] = new int[4];
		int yp[] = new int[4];
		for (int i = 0; i < theta0.length; i++) {
			double x = radius * Math.cos(theta0[i]);
			xp[i] = (int) x;
			double y = radius * Math.sin(theta0[i]);
			yp[i] = (int) y;
		}
		
		outerPoly = new Polygon(xp, yp, xp.length);
		return outerPoly;
	}
	/**
	 * 
	 * @return
	 */
	public Polygon getInnerPolygon() {
		J_integralPath j_IntegralPath = new J_integralPath();
		double radius = j_IntegralPath.getpPathInnerRadius();
		Polygon innerPoly;
		double[] theta0 = {45, 135, 225, 315};
		
		int xp[] = new int[4];
		int yp[] = new int[4];
		for (int i = 0; i < theta0.length; i++) {
			double x = radius * Math.cos(theta0[i]);
			xp[i] = (int) x;
			double y = radius * Math.sin(theta0[i]);
			yp[i] = (int) y;
		}
		
		innerPoly = new Polygon(xp, yp, xp.length);
		return innerPoly;
	}
	
	/**
	 * 
	 * @return
	 */
	public ArrayList<Element> getElementsOverPath() {
		ArrayList<Element> listOfElement = new ArrayList<Element>();
		ListIterator<Element> elements = this.model.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			//Coordinates of outer polygon nodes
			double[] xpOutPoly = Arrays.stream(getOuterPolygon().xpoints).asDoubleStream().toArray();
			double[] ypOutPoly = Arrays.stream(getOuterPolygon().ypoints).asDoubleStream().toArray();
			//Coordinates of inner polygon nodes
			double[] xpInPoly = Arrays.stream(getInnerPolygon().xpoints).asDoubleStream().toArray();
			double[] ypInPoly = Arrays.stream(getInnerPolygon().ypoints).asDoubleStream().toArray();
			
			// Loop over element nodes
			int nodeOnOuterPolygon = 0;
			for (int i = 0; i < element.getIncidence().size(); i++) {
				// check if node is over the outer polygon
				if (geometry.pointInPolygon(xpOutPoly, ypOutPoly, element.getIncidence().get(i).getX(), element.getIncidence().get(i).getY())) {
					nodeOnOuterPolygon = i;
					if (geometry.pointInPolygon(xpInPoly, ypInPoly, element.getIncidence().get(i).getX(), element.getIncidence().get(i).getY())) {
						listOfElement.add(element);
						//Storing nodes over the outer polygon
						ArrayList<Double> node = new ArrayList<Double>();
						node.add(Double.parseDouble(element.getIncidence().get(nodeOnOuterPolygon).getLabel()));
						node.add(element.getIncidence().get(nodeOnOuterPolygon).getX());
						node.add(element.getIncidence().get(nodeOnOuterPolygon).getY());
						this.nodesOnOuterPoly.add(node);
						//
						break;
					}
				}
			}
		}
		return listOfElement;
	}
	
	/**
	 * 
	 * @return
	 */
	public ArrayList<ArrayList<Double>> getNodeCloudOfElement() {
		ArrayList<ArrayList<Double>> nodesCloud = new ArrayList<ArrayList<Double>>();
		ListIterator<Node> nodes = this.model.getNodesList().listIterator();
		while (nodes.hasNext()) {
			Node node = nodes.next();
			ArrayList<Double> aux = new ArrayList<Double>();
			//node label
			aux.add(Double.parseDouble(node.getLabel()));
			ListIterator<Element> elements = this.model.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				double[] xpElem = new double[element.getIncidence().size()];
				double[] ypElem = new double[element.getIncidence().size()];
				for (int i = 0; i < element.getIncidence().size(); i++) {
					xpElem[i] = element.getIncidence().get(i).getX();
					ypElem[i] = element.getIncidence().get(i).getY();
				}
				//
				// check if node is in the element incidence or not
				if (geometry.pointInPolygon(xpElem, ypElem, node.getX(), node.getY())) {
					//element label
					aux.add(Double.parseDouble(element.getLabel()));
				}
			}
			nodesCloud.add(aux);
		}
		return nodesCloud;
	}
	public ArrayList<ArrayList<Element>> getCloudOfNode() {
		ArrayList<ArrayList<Element>> nodesCloud = new ArrayList<ArrayList<Element>>();
		ListIterator<Node> nodes = this.model.getNodesList().listIterator();
		int count = 0;
		while (nodes.hasNext()) {
			Node node = nodes.next();
//			ArrayList<Double> aux = new ArrayList<Double>();
			//node label
			count = Integer.parseInt(node.getLabel());
			ListIterator<Element> elements = this.model.getElementsList().listIterator();
			ArrayList<Element> cloud = new ArrayList<Element>();
			while (elements.hasNext()) {
				Element element = elements.next();
				double[] xpElem = new double[element.getIncidence().size()];
				double[] ypElem = new double[element.getIncidence().size()];
				for (int i = 0; i < element.getIncidence().size(); i++) {
					xpElem[i] = element.getIncidence().get(i).getX();
					ypElem[i] = element.getIncidence().get(i).getY();
				}
				//
				// check if node is in the element incidence or not
				if (geometry.pointInPolygon(xpElem, ypElem, node.getX(), node.getY())) {
					cloud.add(element);
				}
			}
			nodesCloud.add(count, cloud);
		}
		return nodesCloud;
	}
	
	/**
	 * 
	 * @return
	 */
	public ArrayList<Element> getElementsAroundCrackTip() {
		ArrayList<Element> listOfElement = new ArrayList<Element>();
		ArrayList<Double> crackTip = j_IntegralPath.getCrackTipPoint();
		//
		if (j_IntegralPath.getNumberOfElementLayers() == 1) {
			ListIterator<Element> elements = this.model.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				double[] xpElem = new double[element.getIncidence().size()];
				double[] ypElem = new double[element.getIncidence().size()];
				for (int i = 0; i < element.getIncidence().size(); i++) {
					xpElem[i] = element.getIncidence().get(i).getX();
					ypElem[i] = element.getIncidence().get(i).getY();
				}
				// check if crack tip is lying in the element
				if (geometry.pointInPolygon(xpElem, ypElem, crackTip.get(0), crackTip.get(1))) {
					for (int i = 0; i < element.getIncidence().size(); i++) {
						
						if (crackTip.get(0) == element.getIncidence().get(i).getX() 
								&& crackTip.get(1) == element.getIncidence().get(i).getY()) {
							int nodeLabel = Integer.parseInt(element.getIncidence().get(i).getLabel());
							
							for (int j = 0; j < this.getNodeCloudOfElement().size(); j++) {
								if (this.getNodeCloudOfElement().get(j).get(0) == nodeLabel) {
									for (int k = 1; k < this.getNodeCloudOfElement().get(j).size(); k++) {
										for (int l = 0; l < this.getCloudOfNode().get(nodeLabel).size(); l++) {
											//getting all elements in the cloud of this node 
											listOfElement.add(this.getCloudOfNode().get(nodeLabel).get(l));
											System.out.println("Element label is:   " + this.getCloudOfNode().get(nodeLabel).get(l).getLabel());
										}
									}
								}
							}							
						} else {
							
						}
					}
				}
			}
		} else if (j_IntegralPath.getNumberOfElementLayers() == 2) {
			
		} else if (j_IntegralPath.getNumberOfElementLayers() == 3) {
			
		}
		
		return listOfElement;
	}
	
	/**
	 * 
	 * @return
	 */
	public ArrayList<Element> getElementsAroundCrackTip1() {
		ArrayList<Element> listOfElement = new ArrayList<Element>();
		ArrayList<Double> crackTip = j_IntegralPath.getCrackTipPoint();
		//
		if (j_IntegralPath.getNumberOfElementLayers() == 1) {
			ListIterator<Element> elements = this.model.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
//				double[] xpElem = new double[element.getIncidence().size()];
//				double[] ypElem = new double[element.getIncidence().size()];
//				for (int i = 0; i < element.getIncidence().size(); i++) {
//					xpElem[i] = element.getIncidence().get(i).getX();
//					ypElem[i] = element.getIncidence().get(i).getY();
//				}
				
				for (int i = 0; i < j_IntegralPath.getElementOnPath().size(); i++) {
					if (element.getLabel().equalsIgnoreCase(j_IntegralPath.getElementOnPath().get(i).toString())) {
						listOfElement.add(element);
						System.out.println("Element label is: " + element.getLabel());
						break;
					}
				}
			}
		}
		
		return listOfElement;
	}
	
	/**
	 * @return nodesOnOuterPoly
	 */
	public ArrayList<ArrayList<Double>> getNodesOnOuterPoly() {
		return nodesOnOuterPoly;
	}

	public FemModel getModel() {
		return model;
	}

	public void setModel(FemModel model) {
		this.model = model;
	}
	
	public J_integralPath getJ_IntegralPath() {
		return j_IntegralPath;
	}
	
	public void setJ_IntegralPath(J_integralPath j_IntegralPath) {
		this.j_IntegralPath = j_IntegralPath;
	}
	
	public stressMethod getStressMethod() {
		return stressMethod;
	}
	
	public void setStressMethod(stressMethod stressMethod) {
		this.stressMethod = stressMethod;
	}
}