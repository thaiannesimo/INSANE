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

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;

/**
 * This class represents a parser between GeoJOGLModel and MeshJOGLModel.
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 28 July 2009
 */
public class ParserGeoJOGLToMeshJOGL {

	private ArrayList<Edge> edgesList;
	//private String combineElements;

	/**
	 *  The default constructor.
	 */
	public ParserGeoJOGLToMeshJOGL() {
		edgesList = new ArrayList<Edge>();
	}

	/** 
	 * Returns a copy of GeoMeshModel's Planar Subdivision. 
	 * @param geoModel The preprocessor geometric model
	 * @return a copy of the geometric model
	 */
	public HalfEdgeDataStructure copyDataStructure(HalfEdgeDataStructure geoModel) {
		return geoModel.clone();
	}

	/** 
	 * Returns the edge with the same id.
	 * @param id The id of an specified edge.
	 * @return an edge
	 */
	private Edge getEdgeWithId(String id) {
		Edge edge = new Edge();
		for (int i = 0; i < edgesList.size(); i++) {
			if (id.equals((edgesList.get(i).getId()))) {
				edge = (edgesList.get(i));
			}
		}
		return edge;
	}


}
