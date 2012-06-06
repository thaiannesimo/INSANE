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

package br.ufmg.dees.insane.model.bemModel.node;

import java.util.HashMap;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/** A class representing a BEM node.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since September 2011
 */

public class BemNode extends Node {

	private static final long serialVersionUID = 1L;	
	private Degeneration dgn;
	private boolean internal;
	
	/* The possible keys for the boundary element matrix HashMaps. */
	
	// Free terms coefficients.
	public static final String mFijkl = "mFijkl";
	public static final String mFeijkl = "mFeijkl";

	/**
	 * Constructs a BemNode settings its point and initializing the map.
	 * @param p The point of this Node.
	 */	
	public BemNode(IPoint3d p) {
		this.setPoint(p);
		this.setNodeValues(new HashMap<String, Object>(3));
		internal = false;
	}
	
	/**
	 * Constructs a Node and and initialize the map.
	 */
	public BemNode() {
		this.setNodeValues(new HashMap<String, Object>(3));
	}

	/**
	 *  Get this node Degeneration.
	 *  @return this node degeneration.
	 */	
	public Degeneration getDgn() {
		return dgn;
	}


	/**
	 *  Set this node degeneration.
	 *  @param dgn the degeneration to be set.
	 */	
	public void setDgn(Degeneration dgn) {
		this.dgn = dgn;
	}

	/**
	 *  Get if this node is internal or not.
	 *  @return this node internal status (true/false).
	 */	
	public boolean isInternal() {
		return internal;
	}

	/**
	 *  Set this node internal status (true/false).
	 *  @param internal the boolean value to be set.
	 */	
	public void setInternal(boolean internal) {
		this.internal = internal;
	}

	/** {@inheritDoc} */
	@Override
	public void init(PointValues dofLabels) {

		this.setNodeValues(DOF_LABELS, dofLabels);

		DoublePointValues stateVar = new DoublePointValues();			
		IntPointValues  equations = new IntPointValues();
		IntPointValues  divequations = new IntPointValues();
		
		for (int i = 0; i < dofLabels.getSize(); i++) {
			stateVar.addPointValue(0.0);
			equations.addPointValue(0);
		}
		
		for (int i = 0; i < dgn.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
			divequations.addPointValue(0);
		}
		
		this.setNodeValues(Node.STATE_VARIABLE, stateVar);
		this.setNodeValues(Node.EQUATIONS, equations);
		this.setNodeValues(Node.DIVEQUATIONS, divequations);
		
	}
	
}