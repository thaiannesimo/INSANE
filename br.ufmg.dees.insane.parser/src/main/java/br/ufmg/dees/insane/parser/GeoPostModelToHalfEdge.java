/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.parser;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.Boundary;
import br.ufmg.dees.insane.model.postp.GeoPostpModel;
import br.ufmg.dees.insane.model.postp.Patch;
import br.ufmg.dees.insane.model.postp.PointModel;
import br.ufmg.dees.insane.util.IPoint3d;

public class GeoPostModelToHalfEdge{
	
	private HalfEdgeModel hEModel;
	private ArrayList points;
	private ArrayList boundaries;
	private ArrayList patches;
	private GeoPostpModel geoPostpModel;
    
	public GeoPostModelToHalfEdge(){

	}
	
	public GeoPostModelToHalfEdge(GeoPostpModel geoPostpModel){
		this.points = geoPostpModel.getPoints();
		this.patches = geoPostpModel.getPatches();
		this.boundaries = geoPostpModel.getBoundaries();
		this.hEModel = new HalfEdgeModel();
        this.geoPostpModel = geoPostpModel;		
		this.fillHalfEdge();
	}
	
	public void fillHalfEdge(){
		if(this.patches!=null){
			this.fillHalfEdgeFromPatches();
		}
		if(this.boundaries!=null){
			this.fillHalfEdgeFromBoundaries();
		}
		if(this.points!=null){
			this.fillHalfEdgeFromPoints();
		}
	}
	
	public void fillHalfEdgeFromPatches(){
        LinkedList<Vertex> vertices;
        this.hEModel.initModel(this.geoPostpModel.getLabel());
        //percorre todos os patches do modelo
        for(int i= 0; i<geoPostpModel.getPatches().size();i++){
        		vertices = new LinkedList<Vertex>();
        		//percorre todos os pontos do patch criando os vertices e adicionando à LinkedList 
        		for(int j = 0; j<((Patch)geoPostpModel.getPatches().get(i)).getPointsLabels().length;j++){
        			PointModel p = geoPostpModel.getPointModel((String)((Patch)geoPostpModel.getPatches().get(i)).getPointsLabels()[j]);
        			IPoint3d coords = new IPoint3d(p.getX(),p.getY(),p.getZ());
        			Vertex v = new Vertex();
        			for(int k=0;k<p.getKeys().size();k++){
        				String key = (String)p.getKeys().get(k);
        				v.setValue(key,(Object)p.getValue(key));
        			}	
        			v.setId(p.getLabel());
        			v.setCoords(coords);
        			vertices.add(v);
        		}
        		this.hEModel.fillModelFromAFace(vertices,((Patch)geoPostpModel.getPatches().get(i)).getLabel());
        		this.hEModel.getFace(((Patch)geoPostpModel.getPatches().get(i)).getLabel()).setValues(((Patch)geoPostpModel.getPatches().get(i)).getValues());
        }
        
	}
	
	public void fillHalfEdgeFromBoundaries(){
		LinkedList<Vertex> vertices;
        //percorre todos os patches do modelo
        for(int i= 0; i<this.geoPostpModel.getBoundaries().size();i++){
        		vertices = new LinkedList<Vertex>();
        		//percorre todos os pontos do patch criando os vertices e adicionando à LinkedList 
        		for(int j = 0; j<((Boundary)this.geoPostpModel.getBoundaries().get(i)).getPointsLabels().length;j++){
        			PointModel p = geoPostpModel.getPointModel((String)((Boundary)this.geoPostpModel.getBoundaries().get(i)).getPointsLabels()[j]);
        			IPoint3d coords = new IPoint3d(p.getX(),p.getY(),p.getZ());
        			Vertex v = new Vertex();
        			for(int k=0;k<p.getValues().size();k++){
        				String key = (String)p.getKeys().get(k);
        				v.setValue(key,p.getValue(key));
        			}	
        			v.setId(p.getLabel());
        			v.setCoords(coords);
        			vertices.add(v);
        		}
        		this.hEModel.fillModelFromAFace(vertices,((Boundary)this.geoPostpModel.getBoundaries().get(i)).getLabel());
        		this.hEModel.getFace(((Patch)geoPostpModel.getPatches().get(i)).getLabel()).setValues(((Patch)geoPostpModel.getPatches().get(i)).getValues());
        }
        this.hEModel.initModel(this.geoPostpModel.getLabel());
        
        for(int i=0;i<this.points.size();i++){
        	vertices = new LinkedList<Vertex>();
			PointModel p = (PointModel)this.points.get(i);
			IPoint3d coords = new IPoint3d(p.getX(),p.getY(),p.getZ());
			Vertex v = new Vertex();
			for(int k=0;k<p.getValues().size();k++){
				String key = (String)p.getKeys().get(k);
				v.setValue(key,p.getValue(key));
			}	
			v.setId(p.getLabel());
			v.setCoords(coords);
			if(!this.hEModel.checkVertex(v,this.hEModel.getVerticesList())){
				this.hEModel.getVerticesList().add(v);
			}
        }
	}
	
	public void fillHalfEdgeFromPoints(){
		
	}

	/**
	 * The method return the hEModel.
	 * @return Returns The hEModel.
	 */
	public HalfEdgeModel getHEModel() {
		return hEModel;
	}

	/**
	 * The method set the field hEModel from the parameter model.
	 * @param model The hEModel to set.
	 */
	public void setHEModel(HalfEdgeModel model) {
		hEModel = model;
	}
	
}
