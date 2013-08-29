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

package br.ufmg.dees.insane.persistence;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertice;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * @author Samuel Silva Penna
 * 
 */
public class FillHEDSFromNodesData {

	/**
	 * This method fill the nodes list.
	 * 
	 * @throws Exception The exception.
	 * @param modelElement tag.
	 * @param ns namespace.
	 * @param heModel data structure.
	 * @param verticesMap auxiliar map.
	 */
	public static void fillNodesListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertice> verticesMap, OMElement modelElement, String ns) throws Exception {
		if (!heModel.getId().equals("BemModel")) {
			// Read "<NodesList ...>"
			OMElement nodesListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
			fillFEMNodesListFromFile(heModel, verticesMap, nodesListElement, ns);
		} else {
			// Read "<NodesList ...>"
			OMElement bemNodesListElement = modelElement.getFirstChildWithName(new QName(ns, "BemNodeList"));
			fillBemNodesListFromFile(heModel, verticesMap, bemNodesListElement, ns);
		}
	}
	
	/**
	 * This method fill the nodes list.
	 * 
	 * @throws Exception The exception.
	 * @param nodeListElement tag.
	 * @param ns namespace.
	 * @param heModel data structure.
	 * @param verticesMap auxiliar map.
	 */
	@SuppressWarnings("unchecked")
	public static void fillFEMNodesListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertice> verticesMap, OMElement nodeListElement, String ns) throws Exception {
		StringPointValues dofLabels;
		LinkedList<Vertice> vertices = heModel.getVerticesList();
		Vertice vertex;
		IPoint3d coord;

		ProblemDriver prbDriver = ProblemDriver.createInstance((String) heModel.getValue("ProblemDriver"));

		try {
			String text;
			OMElement xmlElement;

			// Read "<NodeList ...>"
			if (!(nodeListElement == null)) {
				Iterator<OMElement> nodeListIter = nodeListElement.getChildElements();
				while (nodeListIter.hasNext()) {
					OMElement isNode = (OMElement) nodeListIter.next();
					// read each node
					if (!(isNode == null) && (isNode.getLocalName().trim().equals("Node"))) {
						vertex = new Vertice();
						vertex.setId((isNode.getAttributeValue(new QName(null, "label"))).trim());
						// Each node has "Coord" and "NodeValues" elements
						// Read "<Coord ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "Coord"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							coord = new IPoint3d();
							StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
							coord.setX(Double.parseDouble(stk.nextToken()));
							coord.setY(Double.parseDouble(stk.nextToken()));
							if (stk.hasMoreTokens()) {
								coord.setZ(Double.parseDouble(stk.nextToken()));
							}
							vertex.setCoords(coord);
						} // end of Read "<Coord ...>"

						// Read all the Node children
						Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
						while (nodeValuesIter.hasNext()) {
							OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
							// read each NodeValues
							if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("NodeValues"))) {
								// read the nodevalues: DOFLabels Restraints
								// PreDisplacements Coefficients

								// Read "<Angle ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									vertex.setValue("Angle", Double.parseDouble(text));
								} // end of Read "<Angle ...>"

								// Read "<DOFLabels ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
								StringPointValues dof = new StringPointValues();
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String s = stk.nextToken();
										dof.addPointValue(s);
									}
									dofLabels = dof;
									vertex.setValue(Node.DOF_LABELS, dof);
								} else {
									AnalysisModel anlModel = AnalysisModel.createInstance((String) heModel.getValue("GlobalAnalysisModel"));
									dofLabels = anlModel.getDOFLabels();
									vertex.setValue(Node.DOF_LABELS, dof);
								} // end of Read "<DOFLabels ...>"

								// Read "<Restraints ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										if (stk.nextToken().toLowerCase().equals("true")) {
											vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), true);
										} else {
											vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), false);
										}
									}
								} // end of Read "<Restraints ...>"

								// Read "<Stiffness ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientCLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getCoefficientCLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Stiffness ...>"

								// Read "<Mass ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientALabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getCoefficientALabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Mass ...>"

								// Read "<Damping ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientBLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getCoefficientBLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Damping ...>"

								// Read "<PreDisplacements ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Pre" + prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<PreDisplacements ...>"

								// Read "<PreVelocities ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Pre" + prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<PreVelocities ...>"

								// Read "<Displacements ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String key = prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i);
										vertex.setValue(key, Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Displacements ...>"

								// Read "<Velocities ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Velocities ...>"

								// Read "<Accelerations ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getSecondDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getSecondDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Accelerations ...>"

								// Read "<Reactions ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getUnknownDualVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getUnknownDualVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Reactions ...>"

							} // end of Read "<NodeValues ...>
						} // end of while (nodeValuesIter.hasNext())

						verticesMap.put(vertex.getId(), vertex);
						vertices.add(vertex);
					} // end of each node
				} // end of node list
			}
		} catch (Exception e) {
			System.out.println("Error fill node list");
		}

	}

	/**
	 * This method fill the nodes list.
	 * 
	 * @throws Exception The exception.
	 * @param nodeListElement tag.
	 * @param ns namespace.
	 * @param heModel data structure.
	 * @param verticesMap auxiliar map.
	 */
	@SuppressWarnings("unchecked")
	public static void fillBemNodesListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertice> verticesMap, OMElement nodeListElement, String ns) throws Exception {
		StringPointValues dofLabels;
		LinkedList<Vertice> vertices = heModel.getVerticesList();
		Vertice vertex;
		IPoint3d coord;

		ProblemDriver prbDriver = ProblemDriver.createInstance((String) heModel.getValue("ProblemDriver"));

		try {
			String text;
			OMElement xmlElement;

			// Read "<NodeList ...>"
			if (!(nodeListElement == null)) {
				Iterator<OMElement> nodeListIter = nodeListElement.getChildElements();
				while (nodeListIter.hasNext()) {
					OMElement isNode = (OMElement) nodeListIter.next();
					// read each node
					if (!(isNode == null) && (isNode.getLocalName().trim().equals("BemNode"))) {
						vertex = new Vertice();
						vertex.setId((isNode.getAttributeValue(new QName(null, "label"))).trim());
						// Each node has "Coord" and "NodeValues" elements
						// Read "<Coord ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "Coord"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							coord = new IPoint3d();
							StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
							coord.setX(Double.parseDouble(stk.nextToken()));
							coord.setY(Double.parseDouble(stk.nextToken()));
							if (stk.hasMoreTokens()) {
								coord.setZ(Double.parseDouble(stk.nextToken()));
							}
							vertex.setCoords(coord);
						} // end of Read "<Coord ...>"

						// Read all the Node children
						Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
						while (nodeValuesIter.hasNext()) {
							OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
							// read each NodeValues
							if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("BemNodeValues"))) {
								// read the nodevalues: DOFLabels Restraints
								// PreDisplacements Coefficients

								// Read "<Internal ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Internal"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									vertex.setValue("Internal", Boolean.parseBoolean(text));
								} // end of Read "<Internal ...>"

								// Read "<Angle ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									vertex.setValue("Angle", Double.parseDouble(text));
								} // end of Read "<Angle ...>"

								// Read "<DOFLabels ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
								StringPointValues dof = new StringPointValues();
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String s = stk.nextToken();
										dof.addPointValue(s);
									}
									dofLabels = dof;
									vertex.setValue(Node.DOF_LABELS, dof);
								} else {
									AnalysisModel anlModel = AnalysisModel.createInstance((String) heModel.getValue("GlobalAnalysisModel"));
									dofLabels = anlModel.getDOFLabels();
									vertex.setValue(Node.DOF_LABELS, dof);
								}  // end of Read "<DOFLabels ...>"

								// Read "<Restraints ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										if (stk.nextToken().toLowerCase().equals("true")) {
											vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), true);
										} else {
											vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), false);
										}
									}
								} // end of Read "<Restraints ...>"

								// Read "<Stiffness ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientCLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getCoefficientCLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Stiffness ...>"

								// Read "<Mass ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientALabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getCoefficientALabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Mass ...>"

								// Read "<Damping ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientBLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getCoefficientBLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Damping ...>"

								// Read "<PreDisplacements ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Pre" + prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<PreDisplacements ...>"

								// Read "<PreVelocities ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue("Pre" + prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<PreVelocities ...>"

								// Read "<Displacements ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String key = prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i);
										vertex.setValue(key, Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Displacements ...>"

								// Read "<Velocities ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Velocities ...>"

								// Read "<Accelerations ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getSecondDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getSecondDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Accelerations ...>"

								// Read "<Reactions ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getUnknownDualVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										vertex.setValue(prbDriver.getUnknownDualVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
									}
								} // end of Read "<Reactions ...>"

							} // end of Read "<NodeValues ...>
						} // end of while (nodeValuesIter.hasNext())

						verticesMap.put(vertex.getId(), vertex);
						vertices.add(vertex);
					} // end of each node
				} // end of node list
			}
		} catch (Exception e) {
			System.out.println("Error fill node list");
		}

	}

}
