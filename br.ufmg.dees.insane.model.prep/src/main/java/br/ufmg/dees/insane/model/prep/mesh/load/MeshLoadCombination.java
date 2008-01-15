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
package br.ufmg.dees.insane.model.prep.mesh.load;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a load combination.
 * @author  Ferreira, Reginaldo & Pitangueira, Roque
 * @since  September 2003
 * @version 14/01/2008
 */
public class MeshLoadCombination implements Serializable {

	private static final long				serialVersionUID	= 1L;
	private String							label;
	private final ArrayList<MeshLoadCase>	loadCases			= new ArrayList<MeshLoadCase>();

//  ****************************************************************************	
	
	/**
	 * @return Returns the label.
	 */
	public String getLabel() {
		return label;
	}

//  ****************************************************************************	
	
	/**
	 * @param label The label to set.
	 */
	public void setLabel(String label) {
		this.label = label;
	}

//  ****************************************************************************	
	
	/**
	 * @return loadCases.size()
	 */
	public int getNumberOfLoadCases() {
		return (loadCases.size());
	}
	
//  ****************************************************************************
	
	/**
	 * @return loadCases
	 */
	public ArrayList<MeshLoadCase> getLoadCasesList() {
		return (loadCases);
	}

//  ****************************************************************************
	
	/**
	 * @param a The string with the load case name.
	 * @return the load case
	 */
	public MeshLoadCase getLoadCase(String a) {
		MeshLoadCase lc;
		ListIterator<MeshLoadCase> lcs = loadCases.listIterator();
		while (lcs.hasNext()) {
			lc = lcs.next();
			if (lc.getLabel().equals(a)) {
				return (lc);
			}
		}
		return (null);
	}

//  ****************************************************************************
	
	/**
	 * @param lc The MeshLoadCase
	 */
	public void add(MeshLoadCase lc) {
		loadCases.add(lc);
	}
	
//  ****************************************************************************
	/**
	 * @param l The MeshLoadCase
	 */
	public void remove(MeshLoadCase l) {
		MeshLoadCase lc;
		ListIterator<MeshLoadCase> lcs = loadCases.listIterator();
		while (lcs.hasNext()) {
			lc = lcs.next();
			if (lc.getLabel().equals(l.getLabel())) {
				loadCases.remove(lc);
			}
		}
	}
	
//  ****************************************************************************
}
