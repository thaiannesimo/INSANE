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

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.FaceDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.FaceViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.MeshStateViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

public class FacesComposer implements Composable{

    private IView view;
    private ArrayList<Draw> facesDraw = new ArrayList<Draw>();
    private ArrayList<Draw> faceOnMeshStateDraw = new ArrayList<Draw>();
    private boolean isOn = true;

    private HalfEdgeDataStructure modelFemMesh;
    private PostpViewState postpViewState;
    private FaceViewState faceViewState;

    public static final String FACES_COMPOSER = "FACES_COMPOSER";

    public FacesComposer(){

    }

    public FacesComposer(IView view, HalfEdgeDataStructure model){
	this.view = view;
	this.modelFemMesh = model;
	this.postpViewState = ((PostpViewState)view.getViewState());
	this.faceViewState = ((PostpViewState)view.getViewState()).getFaceViewState();
    }

    public void compose(){
	MeshStateViewState meshState = this.postpViewState.getMeshStateViewState();
	if(meshState.isMeshOnOff()){
	    facesCompose();
	}
	if(this.postpViewState.getMeshStateViewState().isMeshStateOnOff()&& !this.view.getViewState().isInAction()){
	    facesOnMeshStateCompose();
	}
    }

    private void facesCompose(){
	facesDraw = new ArrayList<Draw>();
	LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	for(int k = 0;k < faces.size();k++){
	    Face face = faces.get(k);
	    LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
	    ArrayList<IPoint3d> facePoints = new ArrayList<IPoint3d>();
	    for(int j = 0;j < verticesList.size();j++){
		facePoints.add(verticesList.get(j).getCoords());
	    }
	    FaceDraw draw = new FaceDraw(facePoints,this.view, face);
	    this.facesDraw.add(draw);
	}

    }

    private void facesOnMeshStateCompose(){
	MeshStateViewState meshState = this.postpViewState.getMeshStateViewState();
	String keyX = meshState.getXKey();
	String keyY = meshState.getYKey();
	String keyZ = meshState.getZKey();
	this.faceOnMeshStateDraw= new ArrayList<Draw>();

	LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	for(int k = 0;k < faces.size();k++){
	    Face face = faces.get(k);
	    LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
	    ArrayList<IPoint3d> deformedFacePoints = new ArrayList<IPoint3d>();
	    for(int j = 0;j < verticesList.size();j++){
		Vertex v = verticesList.get(j);
		if(v.getValue(keyX) == null){
		    v.setValue(keyX, new Double(0));
		}
		if(v.getValue(keyY) == null){
		    v.setValue(keyY, new Double(0));
		}
		if(v.getValue(keyZ) == null){
		    v.setValue(keyZ, new Double(0));
		}

		double x = (v.getCoords().x + ((Double)v.getValue(keyX)).doubleValue()) * meshState.getXScale();
		double y = (v.getCoords().y + ((Double)v.getValue(keyY)).doubleValue()) * meshState.getYScale();
		double z = (v.getCoords().z + ((Double)v.getValue(keyZ)).doubleValue()) * meshState.getZScale();

		deformedFacePoints.add(new IPoint3d(x,y,z));
	    }
	    FaceDraw draw = new FaceDraw(deformedFacePoints,this.view,face);
	    this.faceOnMeshStateDraw.add(draw);
	}
    }

    public boolean contains(Point2D arg0){
	// TODO Auto-generated method stub
	return false;
    }

    public void draw(Graphics2D g){
	MeshStateViewState meshState = this.postpViewState.getMeshStateViewState();
	if(meshState.isMeshOnOff()){
	    facesDraw(g);
	}
	if(this.postpViewState.getMeshStateViewState().isMeshStateOnOff()&& !this.view.getViewState().isInAction()){
	    facesStateDraw(g);
	}
    }

    private void facesDraw(Graphics2D g){
	Draw draw;
	// Drawing the faces
	ArrayList<Face> selectedFaces = new ArrayList<Face>();
	ArrayList<Draw> selectedFacesDraw = new ArrayList<Draw>();
	LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	for(int k = 0;k < this.facesDraw.size();k++){
	    FaceDraw face = ((FaceDraw)this.facesDraw.get(k));
	    // get the selected faces to be draw later
	    if(face.isSelected()){
		selectedFaces.add((Face)faces.get(k));
		selectedFacesDraw.add(face);
	    }else if(!face.isSelected()){
		// drawing the unselected faces
		face.setFillColor(faceViewState.getFillColor());

		if(faceViewState.getFillType().equals("NONE")){
		    face.setFillType((byte)1);
		}
		if(faceViewState.getFillType().equals("Transparent")){
		    face.setFillType((byte)2);
		    face.setIntensity(faceViewState.getIntensity());
		}
		if(faceViewState.getFillType().equals("Opaque")){
		    face.setFillType((byte)3);
		}
		face.draw(g);
	    }
	}

	// Drawing the selected faces
	if(this.view.getController().getSelection().size() != 0){
	    for(int k = 0;k < selectedFaces.size();k++){
		FaceDraw face = ((FaceDraw)selectedFacesDraw.get(k));
		face.setFillColor(faceViewState.getFillColor());
		if(faceViewState.getFillType().equals("NONE")){
		    face.setFillType((byte)1);
		}
		if(faceViewState.getFillType().equals("Transparent")){
		    face.setFillType((byte)2);
		    face.setIntensity(faceViewState.getIntensity());
		}
		if(faceViewState.getFillType().equals("Opaque")){
		    face.setFillType((byte)3);
		}
		face.draw(g);
	    }
	}

	// drawing the faces labels
	if(this.faceViewState.isLabelOn()){
	    for(int k = 0;k < faces.size();k++){
		if(faceViewState.isLabelOn()){
		    Face face = faces.get(k);
		    StringDraw label = new StringDraw();
		    Point locT = ((PostpView)this.view).getDrawingArea().getViewPoint(center(face)[0], center(face)[1]);
		    label.setString(face.getId());
		    label.setCentre(locT);
		    label.setLocation(locT);
		    label.setFontType(faceViewState.getTextFont());
		    label.setFontSize(faceViewState.getTextSize());
		    label.setFontStyle(faceViewState.getTextStyle());
		    draw = (Draw)label;
		    g.setColor(faceViewState.getLabelColor());
		    draw.draw(g);
		}
	    }
	}
    }

    private void facesStateDraw(Graphics2D g){
	Draw draw;
	MeshStateViewState meshState = this.postpViewState.getMeshStateViewState();
	LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	// Drawing the faces state
	if(meshState.isMeshStateOnOff()){
	    for(int k = 0;k < this.faceOnMeshStateDraw.size();k++){
		FaceDraw face = ((FaceDraw)this.faceOnMeshStateDraw.get(k));
		face.setFillColor(this.faceViewState.getFillStateColor());
		// deformedFace.setLineWidth(this.edgeState.getLineWindth());
		if(this.faceViewState.getFillStateType().equals("NONE")){
		    face.setFillType((byte)1);
		}
		if(this.faceViewState.getFillStateType().equals("Transparent")){
		    face.setFillType((byte)2);
		    face.setIntensity(this.faceViewState.getIntensityState());
		}
		if(this.faceViewState.getFillStateType().equals("Opaque")){
		    face.setFillType((byte)3);
		}

		((FaceDraw)face).setFillOn(true);
		face.draw(g);
	    }

	    // drawing the faces labels
	    if(this.faceViewState.isLabelOn()){
		for(int k = 0;k < faces.size();k++){
		    if(faceViewState.isLabelOn()){
			Face face = faces.get(k);
			StringDraw label = new StringDraw();
			Point locT = ((PostpView)this.view).getDrawingArea().getViewPoint(center(face)[0], center(face)[1]);
			label.setString(face.getId());
			label.setCentre(locT);
			label.setLocation(locT);
			label.setFontType(faceViewState.getTextFont());
			label.setFontSize(faceViewState.getTextSize());
			label.setFontStyle(faceViewState.getTextStyle());
			draw = (Draw)label;
			g.setColor(faceViewState.getLabelColor());
			draw.draw(g);
		    }
		}
	    }

	}
    }


    private double[] center(Face f){
	LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
	verticesList = this.modelFemMesh.getVerticesFace((Face)f);
	double x = 0;
	double y = 0;
	double z = 0;
	for(int i = 0;i < verticesList.size();i++){
	    IMatrix m = new IMatrix(4, 4);
	    m = this.view.getViewState().getGeoTransform().getMatrix();
	    IMatrix pt = new IMatrix(1, 4);
	    pt.setElement(0, 0, ((Vertex)verticesList.get(i)).getCoords().x);
	    pt.setElement(0, 1, ((Vertex)verticesList.get(i)).getCoords().y);
	    pt.setElement(0, 2, ((Vertex)verticesList.get(i)).getCoords().z);
	    pt.setElement(0, 3, 1);
	    pt.mul(m);
	    x += pt.getElement(0, 0);
	    y += pt.getElement(0, 1);
	    z += pt.getElement(0, 2);
	}
	double[] d = new double[2];
	d[0] = x / verticesList.size();
	d[1] = y / verticesList.size();
	return d;
    }

    public void select(Point p){
	ArrayList<Object> selections = this.view.getController().getSelection();
	Draw draw;
	int index;
	if(((PostpViewState)view.getViewState()).getSelectionViewState().isElementsSelected()){
	    ListIterator<Draw> fcs = facesDraw.listIterator();
	    while(fcs.hasNext()){
		draw = fcs.next();
		if(draw.contains(p)){
		    if(draw.isSelected()){
			draw.setSelected(false);
			index = selections.indexOf(draw.getRepresents());
			selections.remove(index);
			return;
		    }else{
			draw.setSelected(true);
			selections.add(draw.getRepresents());
			return;
		    }
		}
	    }
	    this.view.getDrawingArea().repaint();
	}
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
	return FacesComposer.FACES_COMPOSER;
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
