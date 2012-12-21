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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/** A class representing a BEM node.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since September 2011 */
public class BemNode extends Node {

	private static final long serialVersionUID = 1L;	
	private Degeneration dgn;

	public static final String DSOI = "DSOI";
	public static final String DSOII = "DSOII";
	public static final String NON_LINEAR_FIELD_EQS = "NON_LINEAR_FIELD_EQS";

	// (* Key to identify if its a internal or boundary node. *)

	private boolean internal = false;	
	private boolean active = true;

	/** Constructs a BemNode settings its point and initializing the map.
	 * @param p The point of this Node. */	
	public BemNode(IPoint3d p) {
		this.setPoint(p);
		this.setNodeValues(new HashMap<String, Object>());
	}

	/** Constructs a Node and and initialize the map. */
	public BemNode() {
		this.setNodeValues(new HashMap<String, Object>());
	}

	/**Updates all variables of the degeneration of this BemNode. */
	public void update() {
		this.getDgn().update();
	}

	/** Get this node degeneration.
	 *  @return This node degeneration. */	
	public Degeneration getDgn() {
		return dgn;
	}

	/** Set this node degeneration.
	 *  @param dgn The degeneration to be set. */	
	public void setDgn(Degeneration dgn) {
		this.dgn = dgn;
	}

	/** Get if this node is internal or not.
	 *  @return This node internal status (true/false). */	
	public boolean isInternal() {
		return internal;
	}

	/** Set this node internal status (true/false).
	 *  @param internal The boolean value to be set. */	
	public void setInternal(boolean internal) {
		this.internal = internal;
	}

	/** Get if this node is active-as-collocation-point or not.
	 *  @return This node internal status (true/false). */
	public boolean isActive() {
		return active;
	}

	/** Set this node active-as-collocation-point status (true/false).
	 *  @param active The boolean value to be set. */	
	public void setActive(boolean active) {
		this.active = active;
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

	@Override
	public String toString() {
		String s = "\n";
		
		s += this.getLabel();
		
		if (this.isActive()) { s += " >> Active"; } else { s += " >> Inactive"; }
		if (this.isInternal()) { s += " >> Internal"; }
		
		s += "\nCoordinates:\t";
		for (int i = 0; i < this.getCoords().length; i++) {
			s += this.getCoords()[i] + "   ";
		}
		
		if (!this.isInternal()) {
			
			if (this.getNodeValues().containsKey(Node.RESTRAINTS)) {	
				s += "\nRESTRAINTS: \t";
				ArrayList<Boolean> bpv = this.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
				for (int i = 0; i < bpv.size(); i++) {
					s += bpv.get(i) + "   ";
				}
			}
			
			if (this.getNodeValues().containsKey(Node.EQUATIONS)) {	
				s += "\nEQUATIONS:  ";
				ArrayList<Integer> ipv = this.getNodeValues(Node.EQUATIONS).getIntPointValue();
				for (int i = 0; i < ipv.size(); i++) {
					s += "\t" + ipv.get(i);
				}
			}
			
			if (this.getNodeValues().containsKey(Node.STATE_VARIABLE)) {
				s += "\nSTATE_VAR:  ";
				ArrayList<Double> dpv = this.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
				for (int i = 0; i < dpv.size(); i++) {
					s += "\t" + dpv.get(i);
				}
			}
			
		}		
		
		if (this.getNodeValues().containsKey(Node.DIVEQUATIONS)) {	
			s += "\nDIVEQUATIONS:";
			ArrayList<Integer> ipv = this.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
			for (int i = 0; i < ipv.size(); i++) {
				s += "\t" + ipv.get(i);
			}
		}

		
		
		s += "\n";
		
		return s;

	}



}