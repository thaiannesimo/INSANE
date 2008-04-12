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
package br.ufmg.dees.insane.model.prep.mesh.section;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;

/**
 * A class representing a MeshLayersSection.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/10/2006
 */
public class MeshLayersSection extends MeshSection implements Serializable {

	private static final long		serialVersionUID	= 1L;
	

	private ArrayList<Double>		bLayers				= new ArrayList<Double>();

	private ArrayList<Double>		hLayers				= new ArrayList<Double>();

	private ArrayList<MeshMaterial>	layerMaterial		= new ArrayList<MeshMaterial>();


	/**
	 * @return the bLayers
	 */
	public ArrayList<Double> getBLayers() {
		return bLayers;
	}

	/**
	 * @param layers the bLayers to set
	 */
	public void setBLayers(ArrayList<Double> layers) {
		bLayers = layers;
	}
	
	/**
	 * @return the h_layers
	 */
	public ArrayList<Double> getHLayers() {
		return hLayers;
	}

	/**
	 * @param hlayers the hlayers to set
	 */
	public void setHLayers(ArrayList<Double> hlayers) {
		this.hLayers = hlayers;
	}

	/**
	 * @return the layerMaterial
	 */
	public ArrayList<MeshMaterial> getLayerMaterial() {
		return layerMaterial;
	}

	/**
	 * @param layerMaterial the layerMaterial to set
	 */
	public void setLayerMaterial(ArrayList<MeshMaterial> layerMaterial) {
		this.layerMaterial = layerMaterial;
	}	
}
