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

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

public class ElementValues {

	private final Element element;
	private final ArrayList<Vertex> points = new ArrayList<Vertex>();
	private int[] equationsNumbers;
	private IVector displacementsVector;

	public ElementValues(Element element) {
		this.element = element;
		initEquationsNumbers();
		initDisplacements();
	}
	
	private void initEquationsNumbers() {
		equationsNumbers = new int[element.getIncidence().size() * element.getIncidence().get(0).getNumberOfDegreesOfFreedom()];
		ListIterator<ElementNode> incidenceIt = element.getIncidence().listIterator();
		int count = 0;
		while (incidenceIt.hasNext()) {
			Node node = incidenceIt.next().getNode();
			IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
			for (int i = 0; i < equations.getSize(); i++) {
				equationsNumbers[count] = equations.getIntPointValue(i);
				count++;
			}
		}
	}
	
	private void initDisplacements() {
		displacementsVector = new IVector(element.getIncidence().size() * element.getIncidence().get(0).getNumberOfDegreesOfFreedom());
		displacementsVector.zero();
	}

	public void removePoint(Vertex point) {
		points.remove(point);
	}

	public void addPoint(Vertex point) {
		points.add(point);
	}

	public ArrayList<Vertex> getPoints() {
		return points;
	}

	public int[] getEquationsNumbers() {
		return equationsNumbers;
	}
	
	public void setDisplacementsVector(IVector displacementsVector) {
		this.displacementsVector = displacementsVector;
	}
	
	public IVector getDisplacementsVector() {
		return displacementsVector;
	}
}
