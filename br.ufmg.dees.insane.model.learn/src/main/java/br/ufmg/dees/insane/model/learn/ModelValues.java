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

import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

public class ModelValues {

	private LearnModel learnModel;
	private ArrayList<Integer> equationsNumbers;
	private ArrayList<Boolean> restraints;
	private IVector displacementsVector;

	public ModelValues(LearnModel learnModel) {
		this.learnModel = learnModel;
		initEquationsNumbers();
		initRestraints();
		initDisplacements();
	}

	public void initEquationsNumbers() {
		equationsNumbers = new ArrayList<Integer>(learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		ListIterator<Node> nodesIt = learnModel.getFemModel().getNodesList().listIterator();
		int count = 0;
		while (nodesIt.hasNext()) {
			Node node = nodesIt.next();
			IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
			for (int i = 0; i < equations.getSize(); i++) {
				equationsNumbers.add(count, equations.getIntPointValue(i));
				count++;
			}
		}
	}

	public void initRestraints() {
		restraints = new ArrayList<Boolean>();
		for (int i = 0; i < learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(); i++) {
			restraints.add(false);
		}
		ListIterator<Node> nodesIt = learnModel.getFemModel().getNodesList().listIterator();
		int cont = 0;
		while (nodesIt.hasNext()) {
			Node node = nodesIt.next();
			PointValues pv = node.getNodeValues(Node.RESTRAINTS);
			if (pv != null) {
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);

				for (int i = 0; i < labels.getSize(); i++) {
					if (labels.getStringPointValue(i).equals("Dx") && pv.getBooleanPointValue(i)) {
						restraints.add(cont, true);
					}
					if (labels.getStringPointValue(i).equals("Dy") && pv.getBooleanPointValue(i)) {
						restraints.add(cont, true);
					}
					if (labels.getStringPointValue(i).equals("Dz") && pv.getBooleanPointValue(i)) {
						restraints.add(cont, true);
					}
					if (labels.getStringPointValue(i).equals("Rx") && pv.getBooleanPointValue(i)) {
						restraints.add(cont, true);
					}
					if (labels.getStringPointValue(i).equals("Ry") && pv.getBooleanPointValue(i)) {
						restraints.add(cont, true);
					}
					if (labels.getStringPointValue(i).equals("Rz") && pv.getBooleanPointValue(i)) {
						restraints.add(cont, true);
					}
					cont++;
				}
			} else {
				cont += node.getNodeValues(Node.DOF_LABELS).getSize();
			}
		}
	}

	public void initDisplacements() {
		displacementsVector = new IVector(learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		displacementsVector.zero();

		ListIterator<Node> nodesIt = learnModel.getFemModel().getNodesList().listIterator();
		int cont = 0;
		while (nodesIt.hasNext()) {
			Node node = nodesIt.next();
			for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
				displacementsVector.setElement(cont, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
				cont++;
			}
		}
	}

	public ArrayList<Integer> getEquationsNumbers() {
		return equationsNumbers;
	}

	public ArrayList<Boolean> getRestraints() {
		return restraints;
	}

	public void setDisplacementsVector(IVector displacementsVector) {
		this.displacementsVector = displacementsVector;
	}

	public IVector getDisplacementsVector() {
		return displacementsVector;
	}
}
