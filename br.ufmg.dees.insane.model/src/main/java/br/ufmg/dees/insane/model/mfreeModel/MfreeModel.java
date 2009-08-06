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

package br.ufmg.dees.insane.model.mfreeModel;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.mfreeModel.cell.MfreeCell;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;
import br.ufmg.dees.insane.model.mfreeModel.weight.MfreeWeight;

/**
 * A class representing a Mesh Free model.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified May 2009
 * @see MfreeNode
 * @see Element
// * @see AnalysisModel
// * @see ContinuousPointModel
// * @see Shape
// * @see Degeneration
// * @see ProblemDriver 
// * @see MaterialMedia
 **/

public class MfreeModel extends FemModel {
	
	private static final long serialVersionUID = 1L;
	
	/** This MfreeModel's Nodes list. */
	private ArrayList<MfreeNode> nodes = new ArrayList<MfreeNode>();

	/** This MfreeModel's Cells list. */
	private ArrayList<MfreeCell> cells = new ArrayList<MfreeCell>();

	/** This MfreeModel's shape. */
	private MfreeShape shape;

	/** This MfreeModel's weight. */
	private MfreeWeight weight;

	/**
	 * Returns the MfreeModel's field nodes (or mesh free nodes).
	 * @return The field nodes list.
	 */
	public ArrayList<MfreeNode> getNodes() {
		return this.nodes;
	}

	/**
	 * Sets the MfreeModel's field nodes (or mesh free nodes).
	 * @param n The field nodes list.
	 */
	public void setNodes(ArrayList<MfreeNode> n) {
		this.nodes = n;
	}
	
	/**
	 * Returns the MfreeModel's cells list.
	 * @return The cells list.
	 */
	public ArrayList<MfreeCell> getCells() {
		return this.cells;
	}
	
	/**
	 * Returns the MfreeModel's cells list.
	 * @param c The cells list.
	 */
	public void setCells(ArrayList<MfreeCell> c) {
		this.cells = c;
	}
	
	/**
	 * Returns the mesh free model's shape.
	 * @return The shape
	 */
	public MfreeShape getShape() {
		return this.shape;
	}

	/**
	 * Sets the mesh free model's shape.
	 * @param shp The shape to set.
	 */
	public void setShape(MfreeShape shp) {
		this.shape = shp;
	}

	/**
	 * Returns the mesh free model's weight.
	 * @return The weight
	 */
	public MfreeWeight getWeight() {
		return this.weight;
	}
	
	/**
	 * Sets the mesh free model's weight.
	 * @param w The weight to set.
	 */
	public void setWeight(MfreeWeight w) {
		this.weight = w;
	}
	
}
