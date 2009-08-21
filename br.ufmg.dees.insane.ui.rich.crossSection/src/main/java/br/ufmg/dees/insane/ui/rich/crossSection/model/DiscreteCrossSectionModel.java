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
package br.ufmg.dees.insane.ui.rich.crossSection.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This is the model of a dicretized cross section.
 * @author Debora Cordeiro
 * @since 2008
 */
public class DiscreteCrossSectionModel implements Serializable {

	private static final long serialVersionUID = 1L;
	private String label;
	//private Degeneration dg = new CrossSection();
	private HalfEdgeDataStructure discreteDataStructure = new HalfEdgeDataStructure();
	private IPoint3d centroid;
	private HashMap<String, Object> map = new HashMap<String, Object>();
	private ArrayList<Material> materialsList = new ArrayList<Material>();	

	/**
	 * The Constructor method for this class.
	 */
	public DiscreteCrossSectionModel() {
		
	}
			
//	/**
//	 * The Constructor method for this class.
//	 * @param dg the degeneration.
//	 * @param discreteDataStructure the {@link HalfEdgeDataStructure}.
//	 */
//	public DiscreteCrossSectionModel(Degeneration dg, HalfEdgeDataStructure discreteDataStructure) {
//		this.dg = dg;
//		this.discreteDataStructure = discreteDataStructure;
//	}
	
	/**
	 * The Constructor method for this class.
	 * @param discreteDataStructure the {@link HalfEdgeDataStructure}.
	 */
	public DiscreteCrossSectionModel(HalfEdgeDataStructure discreteDataStructure) {
		this.discreteDataStructure = discreteDataStructure;
	}
	
//
//	/**
//	 * @return the dg
//	 */
//	public Degeneration getDg() {
//		return dg;
//	}
//
//	/**
//	 * @param dg the dg to set
//	 */
//	public void setDg(Degeneration dg) {
//		this.dg = dg;
//	}

	/**
	 * @return the discreteDataStructure
	 */
	public HalfEdgeDataStructure getDiscreteDataStructure() {
		return discreteDataStructure;
	}

	/**
	 * @param discreteDataStructure the discreteDataStructure to set
	 */
	public void setDiscreteDataStructure(HalfEdgeDataStructure discreteDataStructure) {
		this.discreteDataStructure = discreteDataStructure;
	}

	/**
	 * @return the centroid
	 */
	public IPoint3d getCentroid() {
		return centroid;
	}

	/**
	 * @param centroid the centroid to set
	 */
	public void setCentroid(IPoint3d centroid) {
		this.centroid = centroid;
	}
	
	/**
	 * @return the map
	 */
	public HashMap<String, Object> getMap() {
		return map;
	}

	/**
	 * @param map the map to set
	 */
	public void setMap(HashMap<String, Object> map) {
		this.map = map;
	}
	
	/**
	 * @return the materialsList
	 */
	public ArrayList<Material> getMaterialsList() {
		return materialsList;
	}

	/**
	 * @param materialsList the materialsList to set
	 */
	public void setMaterialsList(ArrayList<Material> materialsList) {
		this.materialsList = materialsList;
	}
	
	/**
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}
}
