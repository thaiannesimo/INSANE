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

package br.ufmg.dees.insane.parser;

import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;

/**
 * This class creates a half edge model from a post processor model.
 * @author Samuel Silva Penna
 * @since 16/06/2006
 */
public class ParserHalfEdge extends Observable implements Observer {

	private final ArrayList<HalfEdgeDataStructure> dataStructureList;
	private final OldStepPostp stepPostp;

	/**
	 * The Constructor method for this class.
	 * @param stepPostp The step postp
	 */
	public ParserHalfEdge(OldStepPostp stepPostp) {
		dataStructureList = new ArrayList<HalfEdgeDataStructure>();
		this.stepPostp = stepPostp;
	}

	/**
	 * @return a list of half edges data structures
	 */
	public synchronized ArrayList<HalfEdgeDataStructure> getHalfEdgeList() {
		GeoPostModelToHalfEdge parser = new GeoPostModelToHalfEdge();
		for (int i = 0; i < this.stepPostp.getGeoPostpModelList().size(); i++) {
			if (this.stepPostp.getGeoPostpModelList().get(i) != null) {
				parser = new GeoPostModelToHalfEdge(this.stepPostp.getGeoPostpModelList().get(i));
				this.dataStructureList.add(parser.getHEModel());
			}
		}
		return this.dataStructureList;
	}

	/** {@inheritDoc} */
	
	public void update(Observable arg0, Object arg1) {
		// TODO Auto-generated method stub

	}

	/**The method return the getDataStructureList.
	 * @return the dataStructureList
	 */
	public ArrayList<HalfEdgeDataStructure> getDataStructureList() {
		return dataStructureList;
	}

	/**The method return the getStepPostp.
	 * @return the stepPostp
	 */
	public OldStepPostp getStepPostp() {
		return stepPostp;
	}

} //end of this class
