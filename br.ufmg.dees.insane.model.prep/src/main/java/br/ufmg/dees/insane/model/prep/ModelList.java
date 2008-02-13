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
package br.ufmg.dees.insane.model.prep;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;

/**
 * The class represents a ModelList, that is composed of many Models.
 * @author Samuel Silva Penna & Ferreira, Reginaldo
 * @since 13/06/2006
 * @version 13/02/2008
 */
public class ModelList implements Serializable {

	private static final long serialVersionUID = 1L;

	private static ArrayList<GeoPrepModel> geoModelList = new ArrayList<GeoPrepModel>();

	private static ArrayList<MeshPrepModel> meshModelList = new ArrayList<MeshPrepModel>();

	/**
	 * @return the geoModelList
	 */
	public static ArrayList<GeoPrepModel> getGeoModelList() {
		return geoModelList;
	}

	/**
	 * @param geoModelList the geoModelList to set
	 */
	public static void setGeoModelList(ArrayList<GeoPrepModel> geoModelList) {
		ModelList.geoModelList = geoModelList;
	}

	/**
	 * @return the meshModelList
	 */
	public static ArrayList<MeshPrepModel> getMeshModelList() {
		return meshModelList;
	}

	/**
	 * @param meshModelList the meshModelList to set
	 */
	public static void setMeshModelList(ArrayList<MeshPrepModel> meshModelList) {
		ModelList.meshModelList = meshModelList;
	}

	// ****************************************************************************
}
