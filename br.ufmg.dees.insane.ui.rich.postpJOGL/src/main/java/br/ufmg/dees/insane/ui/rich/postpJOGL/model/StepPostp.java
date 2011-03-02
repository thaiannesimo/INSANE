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
package br.ufmg.dees.insane.ui.rich.postpJOGL.model;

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

import java.io.Serializable;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;

/**
 * This class represent the basics structures of this PostpModel. The fields can be initiate by a
 * points list and a defined Boudaries, or a points list and the respectives Patches, or just a
 * points list.
 * @author Samuel Silva Penna
 * @since 13/06/2006
 */
public class StepPostp implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * The label of this PostpModel.
	 */
	private String label;

	/**
	 * The patches list of this PostpModel.
	 */
	private HalfEdgeDataStructure model;

	/**
	 * The default constructor.
	 */
	public StepPostp() {

	}

	/**
	 * Return the String.
	 * @return the label the String.
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * Set the String to label.
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * Return the HalfEdgeDataStructure.
	 * @return the model the HalfEdgeDataStructure.
	 */
	public HalfEdgeDataStructure getModel() {
		return model;
	}

	/**
	 * Set the HalfEdgeDataStructure to model.
	 * @param model the model to set
	 */
	public void setModel(HalfEdgeDataStructure model) {
		this.model = model;
	}

} // end of this class
