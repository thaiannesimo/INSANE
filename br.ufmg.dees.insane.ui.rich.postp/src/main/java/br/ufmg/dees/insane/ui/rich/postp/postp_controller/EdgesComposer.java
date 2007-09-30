/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Copyright (C) 2003-2006 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's Website : http://www.dees.ufmg.br/insane
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 * 
 */
package br.ufmg.dees.insane.ui.rich.postp.postp_controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.EdgeViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.MeshStateViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;
import br.ufmg.dees.insane.util.IPoint3d;

public class EdgesComposer implements Composable{

    private IView view;
    private ArrayList<Draw> edgesDraw = new ArrayList<Draw>();
    private ArrayList<Draw> edgesOnMeshStateDraw = new ArrayList<Draw>();
    private boolean isOn = true;
    public static final String EDGES_COMPOSER = "EDGES_COMPOSER";
    private LinkedList<Edge> edges;
    private PostpViewState postpViewState;
    private EdgeViewState edgeViewState;

    public EdgesComposer(){

    }

    public EdgesComposer(IView view, LinkedList<Edge> edges){
	this.view = view;
	this.edges = edges;
	this.postpViewState = ((PostpViewState)view.getViewState());
	this.edgeViewState = ((PostpViewState)view.getViewState()).getEdgeViewState();
    }

    public void compose(){
	if(this.edgeViewState.isEdgeOn()){
	    edgesCompose();
	}

	if(this.edgeViewState.isEdgeStateOn() && this.postpViewState.getMeshStateViewState().isMeshStateOnOff()&& !this.view.getViewState().isInAction()){
	    edgesOnMeshStateCompose();
	}

    }

    private void edgesCompose(){
	edgesDraw = new ArrayList<Draw>();
	for(int i=0;i<this.edges.size();i++){
	    Edge edge = this.edges.get(i);
	    LineDraw line = new LineDraw(edge.getVStart().getCoords(),edge.getVEnd().getCoords(),this.view,edge);
	    edgesDraw.add(line);
	}
    }

    private void edgesOnMeshStateCompose(){
	MeshStateViewState meshState = this.postpViewState.getMeshStateViewState();
	String keyX = meshState.getXKey();
	String keyY = meshState.getYKey();
	String keyZ = meshState.getZKey();
	edgesOnMeshStateDraw = new ArrayList<Draw>();
	
	for(int i=0;i<this.edges.size();i++){
	    Edge edge = this.edges.get(i);
	    Vertex v1 = edge.getVStart();
	    Vertex v2 = edge.getVEnd();

	    if(v1.getValue(keyX) == null){
		v1.setValue(keyX, new Double(0));
	    }
	    if(v1.getValue(keyY) == null){
		v1.setValue(keyY, new Double(0));
	    }
	    if(v1.getValue(keyZ) == null){
		v1.setValue(keyZ, new Double(0));
	    }

	    if(v2.getValue(keyX) == null){
		v2.setValue(keyX, new Double(0));
	    }
	    if(v2.getValue(keyY) == null){
		v2.setValue(keyY, new Double(0));
	    }
	    if(v2.getValue(keyZ) == null){
		v2.setValue(keyZ, new Double(0));
	    }

	    double x1 = (v1.getCoords().x + ((Double)v1.getValue(keyX)).doubleValue()) * meshState.getXScale();
	    double y1 = (v1.getCoords().y + ((Double)v1.getValue(keyY)).doubleValue()) * meshState.getYScale();
	    double z1 = (v1.getCoords().z + ((Double)v1.getValue(keyZ)).doubleValue()) * meshState.getZScale();

	    double x2 = (v2.getCoords().x + ((Double)v2.getValue(keyX)).doubleValue()) * meshState.getXScale();
	    double y2 = (v2.getCoords().y + ((Double)v2.getValue(keyY)).doubleValue()) * meshState.getYScale();
	    double z2 = (v2.getCoords().z + ((Double)v2.getValue(keyZ)).doubleValue()) * meshState.getZScale();

	    LineDraw line = new LineDraw(new IPoint3d(x1,y1,z1),new IPoint3d(x2,y2,z2),this.view,edge);
	    edgesOnMeshStateDraw.add(line);
	}

    }

    public boolean contains(Point2D arg0){
	// TODO Auto-generated method stub
	return false;
    }

    public void draw(Graphics2D g){
	if(this.edgeViewState.isEdgeOn()){
	    Draw draw;
	    g.setColor(Color.GREEN);
	    g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	    ListIterator<Draw> sts = edgesDraw.listIterator();
	    while(sts.hasNext()){
		draw = sts.next();
		((LineDraw)draw).setColor(this.edgeViewState.getColor());
		((LineDraw)draw).setWidth(this.edgeViewState.getWidth());
		draw.draw(g);
	    }
	}

	if(this.edgeViewState.isEdgeStateOn() && this.postpViewState.getMeshStateViewState().isMeshStateOnOff() && !this.view.getViewState().isInAction()){
	    Draw draw;
	    g.setColor(Color.GREEN);
	    g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	    ListIterator<Draw> sts = edgesOnMeshStateDraw.listIterator();
	    while(sts.hasNext()){
		draw = sts.next();
		((LineDraw)draw).setColor(this.edgeViewState.getStateColor());
		((LineDraw)draw).setWidth(this.edgeViewState.getStateWidth());
		draw.draw(g);
	    }
	}
    }

    public void select(Point arg0){
	// TODO Auto-generated method stub

    }

    public void selectAll(){
	// TODO Auto-generated method stub

    }

    public boolean isOn(){
	return isOn;
    }

    public void setIsOn(boolean isOn){
	this.isOn = isOn;
    }

    public String getLabel(){
	return EdgesComposer.EDGES_COMPOSER;
    }

    @Override
    public boolean contains(IPoint3d arg0) {
	// TODO Auto-generated method stub
	return false;
    }

	@Override
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

}// end of this class
