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

package br.ufmg.dees.insane.model.learn;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * ElementValues is a class that contains information about the interaction with the user about the elements.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ElementValues implements Serializable {

	private static final long serialVersionUID = 1L;
	private final Element element;
	private final ArrayList<Vertex> points = new ArrayList<Vertex>();
	private ArrayList<Integer> equationsNumbers;
	private ArrayList<Boolean> restraints;

	/**
	 * Default constructor.
	 * @param element The element
	 */
	public ElementValues(Element element) {
		this.element = element;
		initEquationsNumbers();
		initRestraints();
	}

	/**
	 * Initializes the equations' number list. 
	 */
	public void initEquationsNumbers() {
		ListIterator<ElementNode> incidenceIt = element.getIncidence().listIterator();
		equationsNumbers = new ArrayList<Integer>(element.getNumberOfDegreesOfFreedom());
		int count = 0;
		while (incidenceIt.hasNext()) {
			Node node = incidenceIt.next().getNode();
			for (int i = 0; i < element.getAnalysisModel().getDOFLabels().getSize(); i++) {
				for (int j = 0; j < node.getNodeValues(Node.DOF_LABELS).getSize(); j++) {
					if (element.getAnalysisModel().getDOFLabels().getStringPointValue(i).equals(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(j))) {
						equationsNumbers.add(count, node.getNodeValues(Node.EQUATIONS).getIntPointValue(j));
						count++;
					}
				}
			}
		}
	}

	/**
	 * Initializes the restraints list of booleans. 
	 */
	public void initRestraints() {
		restraints = new ArrayList<Boolean>();
		for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
			restraints.add(false);
		}
		ListIterator<ElementNode> incidenceIt = element.getIncidence().listIterator();
		int cont = 0;
		while (incidenceIt.hasNext()) {
			Node node = incidenceIt.next().getNode();
			PointValues pv = node.getNodeValues(Node.RESTRAINTS);
			if (pv != null) {
				for (int i = 0; i < element.getAnalysisModel().getDOFLabels().getSize(); i++) {
					for (int j = 0; j < node.getNodeValues(Node.DOF_LABELS).getSize(); j++) {
						if (element.getAnalysisModel().getDOFLabels().getStringPointValue(i).equals(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(j))) {
							restraints.set(cont, node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j));
							cont++;
						}
					}
				}
			} else {
				cont += element.getAnalysisModel().getDOFLabels().getSize();
			}
		}
	}

	/**
	 * Removes a point from the list.
	 * @param point The point
	 */
	public void removePoint(Vertex point) {
		points.remove(point);
	}

	/**
	 * Adds a point to the list.
	 * @param point The point
	 */
	public void addPoint(Vertex point) {
		points.add(point);
	}

	/**
	 * Return the points.
	 * @return points The view points
	 */
	public ArrayList<Vertex> getPoints() {
		return points;
	}

	/**
	 * Return the equationsNumbers.
	 * @return equationsNumbers The equationsNumbers
	 */
	public ArrayList<Integer> getEquationsNumbers() {
		return equationsNumbers;
	}

	/**
	 * Return the restraints.
	 * @return restraints The restraints
	 */
	public ArrayList<Boolean> getRestraints() {
		return restraints;
	}

	/**
	 * Set the displacementsVector.
	 * @param displacementsVector The displacementsVector
	 */
	public void setDisplacementsVector(IVector displacementsVector) {
		ListIterator<ElementNode> nodesIt = element.getIncidence().listIterator();
		int cont = 0;
		while (nodesIt.hasNext()) {
			Node node = nodesIt.next().getNode();
			for (int i = 0; i < element.getAnalysisModel().getDOFLabels().getSize(); i++) {
				for (int j = 0; j < node.getNodeValues(Node.DOF_LABELS).getSize(); j++) {
					if (element.getAnalysisModel().getDOFLabels().getStringPointValue(i).equals(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(j))) {
						node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, displacementsVector.getElement(cont));
						cont++;
					}
				}
			}
		}
	}

	/**
	 * Return the displacementsVector.
	 * @return displacementsVector The displacementsVector
	 */
	public IVector getDisplacementsVector() {
		IVector displacementsVector = new IVector(element.getNumberOfDegreesOfFreedom());
		displacementsVector.zero();
		ListIterator<ElementNode> nodesIt = element.getIncidence().listIterator();
		int cont = 0;
		while (nodesIt.hasNext()) {
			Node node = nodesIt.next().getNode();
			for (int i = 0; i < element.getAnalysisModel().getDOFLabels().getSize(); i++) {
				for (int j = 0; j < node.getNodeValues(Node.DOF_LABELS).getSize(); j++) {
					if (element.getAnalysisModel().getDOFLabels().getStringPointValue(i).equals(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(j))) {
						displacementsVector.setElement(cont, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
						cont++;
					}
				}
			}
		}
		return displacementsVector;
	}
}
