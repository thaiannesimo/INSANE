/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.postp.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.FaceDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

public class FacesComposer implements Composable{

    private IView view;
    private ArrayList<Draw> facesDraw = new ArrayList<Draw>();
    private ArrayList<Draw> faceOnMeshStateDraw = new ArrayList<Draw>();

    private HalfEdgeDataStructure modelFemMesh;
    private FaceVisualizable faceVisualizable;
    private MeshVisualizable meshVisualizable;

    public static final String FACES_COMPOSER = "FACES_COMPOSER";

    public FacesComposer(){

    }

    public FacesComposer(IView view, HalfEdgeDataStructure model){
	this.view = view;
	this.modelFemMesh = model;
	this.faceVisualizable = ((PostpViewState)view.getViewState()).getFaceVisualizable();
	this.meshVisualizable = ((PostpViewState)view.getViewState()).getMeshVisualizable();
    }

    public synchronized void compose(){
	if(meshVisualizable.isMeshOnOff()){
	    facesCompose();
	}
	if(meshVisualizable.isMeshStateOnOff()&& !this.view.getViewState().isInAction()){
	    facesOnMeshStateCompose();
	}
    }

    private synchronized void facesCompose(){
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

    private synchronized void facesOnMeshStateCompose(){
	String keyX = meshVisualizable.getXKey();
	String keyY = meshVisualizable.getYKey();
	String keyZ = meshVisualizable.getZKey();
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

		double x = (v.getCoords().x + ((Double)v.getValue(keyX)).doubleValue()) * meshVisualizable.getXScale();
		double y = (v.getCoords().y + ((Double)v.getValue(keyY)).doubleValue()) * meshVisualizable.getYScale();
		double z = (v.getCoords().z + ((Double)v.getValue(keyZ)).doubleValue()) * meshVisualizable.getZScale();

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

    public synchronized void draw(Graphics2D g){
	if(meshVisualizable.isMeshOnOff()){
	    facesDraw(g);
	}
	if(meshVisualizable.isMeshStateOnOff()&& !this.view.getViewState().isInAction()){
	    facesStateDraw(g);
	}
    }

    private synchronized void facesDraw(Graphics2D g){
	Draw draw;
	// Drawing the faces
	ArrayList<Face> selectedFaces = new ArrayList<Face>();
	ArrayList<Draw> selectedFacesDraw = new ArrayList<Draw>();
	LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	for(int k = 0;k < this.facesDraw.size();k++){
	    FaceDraw face = ((FaceDraw)this.facesDraw.get(k));
	    // get the selected faces to be draw later
	    if(face.isSelected()){
		selectedFaces.add(faces.get(k));
		selectedFacesDraw.add(face);
	    }else if(!face.isSelected()){
		// drawing the unselected faces
		face.setFillColor(faceVisualizable.getColor());

		if(faceVisualizable.getFillType().equals("NONE")){
		    face.setFillType((byte)1);
		}
		if(faceVisualizable.getFillType().equals("Transparent")){
		    face.setFillType((byte)2);
		    face.setIntensity(faceVisualizable.getIntensity());
		}
		if(faceVisualizable.getFillType().equals("Opaque")){
		    face.setFillType((byte)3);
		}
		face.draw(g);
	    }
	}

	// Drawing the selected faces
	if(this.view.getController().getSelection().size() != 0){
	    for(int k = 0;k < selectedFaces.size();k++){
		FaceDraw face = ((FaceDraw)selectedFacesDraw.get(k));
		face.setFillColor(faceVisualizable.getColor());
		if(faceVisualizable.getFillType().equals("NONE")){
		    face.setFillType((byte)1);
		}
		if(faceVisualizable.getFillType().equals("Transparent")){
		    face.setFillType((byte)2);
		    face.setIntensity(faceVisualizable.getIntensity());
		}
		if(faceVisualizable.getFillType().equals("Opaque")){
		    face.setFillType((byte)3);
		}
		face.draw(g);
	    }
	}

	// drawing the faces labels
	if(this.faceVisualizable.isLabelOn()){
	    for(int k = 0;k < faces.size();k++){
		if(faceVisualizable.isLabelOn()){
		    Face face = faces.get(k);
		    StringDraw label = new StringDraw();
		    Point locT = ((PostpView)this.view).getDrawingArea().getViewPoint(center(face)[0], center(face)[1]);
		    label.setString(face.getId());
		    label.setCentre(locT);
		    label.setLocation(locT);
		    label.setFontType(faceVisualizable.getLabelFontType());
		    label.setFontSize(faceVisualizable.getLabelSize());
		    label.setFontStyle(faceVisualizable.getLabelStyle());
		    draw = label;
		    g.setColor(faceVisualizable.getLabelColor());
		    draw.draw(g);
		}
	    }
	}
    }

    private synchronized void facesStateDraw(Graphics2D g){
	Draw draw;
	LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	// Drawing the faces state
	if(meshVisualizable.isMeshStateOnOff()){
	    for(int k = 0;k < this.faceOnMeshStateDraw.size();k++){
		FaceDraw face = ((FaceDraw)this.faceOnMeshStateDraw.get(k));
		face.setFillColor(this.faceVisualizable.getStateColor());
		if(this.faceVisualizable.getFillStateType().equals("NONE")){
		    face.setFillType((byte)1);
		}
		if(this.faceVisualizable.getFillStateType().equals("Transparent")){
		    face.setFillType((byte)2);
		    face.setIntensity(this.faceVisualizable.getIntensity());
		}
		if(this.faceVisualizable.getFillStateType().equals("Opaque")){
		    face.setFillType((byte)3);
		}

		(face).setFillOn(true);
		face.draw(g);
	    }

	    // drawing the faces labels
	    if(this.faceVisualizable.isLabelOn()){
		for(int k = 0;k < faces.size();k++){
		    if(faceVisualizable.isLabelOn()){
			Face face = faces.get(k);
			StringDraw label = new StringDraw();
			Point locT = ((PostpView)this.view).getDrawingArea().getViewPoint(center(face)[0], center(face)[1]);
			label.setString(face.getId());
			label.setCentre(locT);
			label.setLocation(locT);
			label.setFontType(faceVisualizable.getLabelFontType());
			label.setFontSize(faceVisualizable.getLabelSize());
			label.setFontStyle(faceVisualizable.getLabelStyle());
			draw = label;
			g.setColor(faceVisualizable.getLabelColor());
			draw.draw(g);
		    }
		}
	    }

	}
    }

    private double[] center(Face f){
	LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
	verticesList = this.modelFemMesh.getVerticesFace(f);
	double x = 0;
	double y = 0;
	double z = 0;
	for(int i = 0;i < verticesList.size();i++){
	    IMatrix m = new IMatrix(4, 4);
	    m = this.view.getViewState().getGeoTransform().getMatrix();
	    IMatrix pt = new IMatrix(1, 4);
	    pt.setElement(0, 0, (verticesList.get(i)).getCoords().x);
	    pt.setElement(0, 1, (verticesList.get(i)).getCoords().y);
	    pt.setElement(0, 2, (verticesList.get(i)).getCoords().z);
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
	if(((PostpViewState)view.getViewState()).isElementsSelected()){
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

    @Override
    public Visualizable getVisualizable() {
	// TODO Auto-generated method stub
	return faceVisualizable;
    }

    @Override
    public void setVisualizable(Visualizable visualizable) {
	this.faceVisualizable = (FaceVisualizable) visualizable;

    }

}// end of this class
