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
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldGeoPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPatch;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class creates a half edge model from a post processor geometric model. 
 * @author Samuel Silva Penna
 * @since March 2006
 */
public class GeoPostModelToHalfEdge {

	private HalfEdgeDataStructure hEDataStructure;
	private ArrayList<OldPointModel> points;
	private ArrayList<OldPatch> patches;
	private OldGeoPostpModel geoPostpModel;

	/**
	 * The Constructor method for this class.
	 */
	public GeoPostModelToHalfEdge() {

	}

	/**
	 * The Constructor method for this class.
	 * @param geoPostpModel The post processor geometric model.
	 */
	public GeoPostModelToHalfEdge(OldGeoPostpModel geoPostpModel) {
		this.points = geoPostpModel.getPoints();
		this.patches = geoPostpModel.getPatches();
		this.hEDataStructure = new HalfEdgeDataStructure();
		this.geoPostpModel = geoPostpModel;
		this.fillHalfEdge();
	}

	/**
	 * The call another method to fill the half edge model.
	 */
	public void fillHalfEdge() {
		if (this.patches != null) {
			this.fillHalfEdgeFromPatches();
		}
	}

	/**
	 * The method fill a half edge model patch by patch.
	 */
	public void fillHalfEdgeFromPatches() {
		LinkedList<Vertex> vertices;
		this.hEDataStructure.initModel(this.geoPostpModel.getLabel());
		//run through all patches of the model
		for (int i = 0; i < geoPostpModel.getPatches().size(); i++) {
			OldPatch patch = geoPostpModel.getPatches().get(i);
			vertices = new LinkedList<Vertex>();
			//run through all points of the patch and put it on into a LinkedList 
			for (int j = 0; j < patch.getPointsLabels().length; j++) {
				OldPointModel p = geoPostpModel.getPointModel(patch.getPointsLabels()[j]);
				IPoint3d coords = new IPoint3d(p.getX(), p.getY(), p.getZ());
				Vertex v = new Vertex();
				for (int k = 0; k < p.getKeys().size(); k++) {
					String key = p.getKeys().get(k);
					v.setValue(key, p.getValue(key));
				}
				v.setId(p.getLabel());
				v.setCoords(coords);
				vertices.add(v);
			}
			this.hEDataStructure.fillModelFromAFace(vertices, patch.getLabel());
			for (int j = 0; j < patch.getKeys().size(); j++) {
				String key = patch.getKeys().get(j);
				this.hEDataStructure.getFace(patch.getLabel()).setValue(key, patch.getValue(key));
			}
		}

	}

	/**
	 * The method return the hEModel.
	 * @return Returns The hEModel.
	 */
	public HalfEdgeDataStructure getHEModel() {
		return hEDataStructure;
	}

	/**
	 * The method set the field hEModel from the parameter model.
	 * @param model The hEModel to set.
	 */
	public void setHEModel(HalfEdgeDataStructure model) {
		hEDataStructure = model;
	}

	/**The method return the getHEDataStructure.
	 * @return the hEDataStructure
	 */
	public HalfEdgeDataStructure getHEDataStructure() {
		return hEDataStructure;
	}

	/**The method sets the HalfEdgeDataStructure.
	 * @param dataStructure the hEDataStructure to set
	 */
	public void setHEDataStructure(HalfEdgeDataStructure dataStructure) {
		hEDataStructure = dataStructure;
	}

	/**The method return the getPoints.
	 * @return the points
	 */
	public ArrayList<OldPointModel> getPoints() {
		return points;
	}

	/**The method sets the ArrayList.
	 * @param points the points to set
	 */
	public void setPoints(ArrayList<OldPointModel> points) {
		this.points = points;
	}

	/**The method return the getPatches.
	 * @return the patches
	 */
	public ArrayList<OldPatch> getPatches() {
		return patches;
	}

	/**The method sets the ArrayList.
	 * @param patches the patches to set
	 */
	public void setPatches(ArrayList<OldPatch> patches) {
		this.patches = patches;
	}

	/**The method return the getGeoPostpModel.
	 * @return the geoPostpModel
	 */
	public OldGeoPostpModel getGeoPostpModel() {
		return geoPostpModel;
	}

	/**The method sets the GeoPostpModel.
	 * @param geoPostpModel the geoPostpModel to set
	 */
	public void setGeoPostpModel(OldGeoPostpModel geoPostpModel) {
		this.geoPostpModel = geoPostpModel;
	}

} //end of this class
