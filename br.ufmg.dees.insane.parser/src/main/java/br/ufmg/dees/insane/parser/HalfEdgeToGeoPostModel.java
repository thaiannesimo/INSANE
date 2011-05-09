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

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldBoundary;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldGeoPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPatch;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;

/**
 * The class creates a half edge model from a post processor geometric model.
 * @author Samuel Silva Penna
 * @since March 2006
 */
public class HalfEdgeToGeoPostModel {

	private HalfEdgeDataStructure hEDataStructure;
	private LinkedList<Vertex> vertices;
	private LinkedList<Face> faces;
	private OldGeoPostpModel geoPostpModel;

	/**
	 * The Constructor method for this class.
	 */
	public HalfEdgeToGeoPostModel() {

	}

	/**
	 * The Constructor method for this class.
	 * @param heDtSt geometric model.
	 */
	public HalfEdgeToGeoPostModel(HalfEdgeDataStructure heDtSt) {
		this.vertices = heDtSt.getVerticesList();
		this.faces = heDtSt.getFacesList();
		this.hEDataStructure = heDtSt;
		this.fillGeoPostModel();
	}

	/**
	 * The call another method to fill the half edge model.
	 */
	public void fillGeoPostModel() {
		ArrayList<OldPointModel> points = new ArrayList<OldPointModel>(this.vertices.size());
		for (int i = 0; i < this.vertices.size(); i++) {
			Vertex v = this.vertices.get(i);
			OldPointModel point = new OldPointModel(v.getId(), v.getCoords(), v.getValues());
			points.add(point);
		}

		ArrayList<OldPatch> patches = new ArrayList<OldPatch>(this.faces.size());
		for (int i = 0; i < this.faces.size(); i++) {
			Face f = this.faces.get(i);
			String[] ids = this.hEDataStructure.getVerticesFaceID(f);
			OldPatch patch = new OldPatch(f.getId(), ids, f.getValues());
			patches.add(patch);
		}

		this.geoPostpModel = new OldGeoPostpModel(points, patches, new ArrayList<OldBoundary>());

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

	/**
	 * The method return the getHEDataStructure.
	 * @return the hEDataStructure
	 */
	public HalfEdgeDataStructure getHEDataStructure() {
		return hEDataStructure;
	}

	/**
	 * The method sets the HalfEdgeDataStructure.
	 * @param dataStructure the hEDataStructure to set
	 */
	public void setHEDataStructure(HalfEdgeDataStructure dataStructure) {
		hEDataStructure = dataStructure;
	}

	/**
	 * The method return the getGeoPostpModel.
	 * @return the geoPostpModel
	 */
	public OldGeoPostpModel getGeoPostpModel() {
		return geoPostpModel;
	}

	/**
	 * The method sets the GeoPostpModel.
	 * @param geoPostpModel the geoPostpModel to set
	 */
	public void setGeoPostpModel(OldGeoPostpModel geoPostpModel) {
		this.geoPostpModel = geoPostpModel;
	}

} // end of this class
