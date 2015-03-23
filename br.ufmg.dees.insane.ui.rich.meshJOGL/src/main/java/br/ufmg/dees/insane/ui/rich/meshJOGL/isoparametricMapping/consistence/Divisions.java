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

package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.consistence;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;

/**
 * A class to guarantee the consistency of isoparametric and transfinite meshes.
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz da Silva Pitangueira.
 * @since March, 2014.
 */
public class Divisions {

	/**
	 * A method that returns the previous set number of divisions in an edge. If this number has not been set, returns 1.
	 * @param edge The edge to be inquired.
	 * @return The number of divisions of the edge.
	 */
	public static int getNumberOfDivisions(Edge edge) {
		if (edge.getValues().containsKey("nDivisions")) {
			return (Integer) edge.getValue("nDivisions");
		} else {
			return 1;
		}
	}

	/**
	 * A method that sets the number of divisions in an edge.
	 * @param edge The edge to have it's number of divisions set.
	 * @param divisions The number of divisions to set.
	 */
	public static void setNumberOfDivisions(Edge edge, int divisions) {

		int existingDivisions = getNumberOfDivisions(edge);

		if (divisions != existingDivisions) {

			int ln;
			int rn;

			try {
				ln = edge.getLeftHalfEdge().getLoop().getHalfEdgeList().size();
			} catch (NullPointerException e) {
				ln = 0;
			}

			try {
				rn = edge.getRightHalfEdge().getLoop().getHalfEdgeList().size();
			} catch (NullPointerException e) {
				rn = 0;
			}

			if (ln == 3) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < ln; i++) {
					setNumberOfDivisions(edge.getLeftHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge(), divisions);
				}
			}

			if (ln == 4) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < ln; i++) {
					if ((edge.getLeftHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVStart().isTheSame(edge.getVStart())) || (edge.getLeftHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVStart().isTheSame(edge.getVEnd())) || (edge.getLeftHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVEnd().isTheSame(edge.getVStart())) || (edge.getLeftHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVEnd().isTheSame(edge.getVEnd()))) {
					} else {
						setNumberOfDivisions(edge.getLeftHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge(), divisions);
					}

				}
			}

			if (rn == 3) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < rn; i++) {
					setNumberOfDivisions(edge.getRightHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge(), divisions);
				}
			}

			if (rn == 4) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < rn; i++) {
					if ((edge.getRightHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVStart().isTheSame(edge.getVStart())) || (edge.getRightHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVStart().isTheSame(edge.getVEnd())) || (edge.getRightHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVEnd().isTheSame(edge.getVStart())) || (edge.getRightHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge().getVEnd().isTheSame(edge.getVEnd()))) {
					} else {
						setNumberOfDivisions(edge.getRightHalfEdge().getLoop().getHalfEdgeList().get(i).getEdge(), divisions);
					}
				}
			}
		}
	}
}
