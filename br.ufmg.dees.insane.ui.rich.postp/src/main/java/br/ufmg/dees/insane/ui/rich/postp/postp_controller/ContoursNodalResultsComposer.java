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
import java.awt.Polygon;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.Contour;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.ContourCalculator;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.MeshStateViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.NodalsPlotContoursViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.ScaleColorsViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

public class ContoursNodalResultsComposer implements Composable{

    private IView view;
    private boolean isOn = true;
    public static final String CONTOURS_NODAL_RESULTS = "CONTOURS_NODAL_RESULTS";

    private HalfEdgeDataStructure modelFemMesh;
    private HalfEdgeDataStructure modelFemMeshState;
    private String key = "";
    private LinkedList<Double> resLimits = new LinkedList<Double>();
    private ArrayList<LinkedList<Contour>> contours = new ArrayList<LinkedList<Contour>>();
    private ArrayList<LinkedList<Contour>> contoursOnMeshState = new ArrayList<LinkedList<Contour>>();
    private PostpViewState postpViewState;
    private MeshStateViewState meshViewState;
    private ScaleColorsViewState scaleColorsState;
    private NodalsPlotContoursViewState nodalsPlotContoursState;
    private GeometricTransformation geoTransform;

    public ContoursNodalResultsComposer(){

    }

    public ContoursNodalResultsComposer(IView view, HalfEdgeDataStructure modelFemMesh){
        this.view = view;
        this.postpViewState = ((PostpViewState)view.getViewState());
        this.scaleColorsState = ((PostpViewState)view.getViewState()).getScaleColorsViewState();
        this.nodalsPlotContoursState = ((PostpViewState)view.getViewState()).getNodalsPlotContoursViewState();
        this.meshViewState = ((PostpViewState)view.getViewState()).getMeshStateViewState();
        this.modelFemMesh = modelFemMesh;
        this.modelFemMeshState = ((PostpController)view.getController()).getModelFemMeshState();
        this.geoTransform = view.getViewState().getGeoTransform();
    }

    public void compose(){
        // drawing the nodal plot contours
        if(this.nodalsPlotContoursState.isContourOnOff() && !this.view.getViewState().isInAction()){
            this.key = this.nodalsPlotContoursState.getKeyValue();
            contoursNodalResultsCompose();
        }
        // drawing the nodal plot contours on deformed shape
        if(this.nodalsPlotContoursState.isContourMeshStateOnOff() && !this.view.getViewState().isInAction()){
            this.key = this.nodalsPlotContoursState.getKeyValue();
            contoursNodalResultsOnMeshStateCompose();
        }
    }

    private void contoursNodalResultsCompose(){
        contours = new ArrayList<LinkedList<Contour>>();
        LinkedList<Face> faces = new LinkedList<Face>();
        faces = modelFemMesh.getFacesList();
        double min = this.findMinNodeValue();
        double max = this.findMaxNodeValue();
        for(int k = 0;k < faces.size();k++){
            Face t = (Face)faces.get(k);
            Loop loop = (Loop)t.getLoopList().get(0);
            ContourCalculator.setDigits(((PostpViewState)this.view.getViewState()).getFracDigits());
            ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min);
            this.resLimits = calc.getRespLimits();
            for(int j = 0;j < loop.getHalfEdgeList().size();j++){
                HalfEdge he = (HalfEdge)loop.getHalfEdgeList().get(j);
                calc.addVertex(he.getVertex().getCoords(), (Double)he.getVertex().getValue(key));
            }
            calc.end();
            LinkedList<Contour> contoursList = new LinkedList<Contour>();
            contoursList = calc.getContoursMap();
            contours.add(contoursList);
        }
        ((PostpController)this.view.getController()).setResLimits(resLimits);
    }

    private void contoursNodalResultsOnMeshStateCompose(){
        contoursOnMeshState = new ArrayList<LinkedList<Contour>>();
        LinkedList<Face> faces = new LinkedList<Face>();
        faces = modelFemMeshState.getFacesList();

        double min = this.findMinNodeValue();
        double max = this.findMaxNodeValue();

        for(int k = 0;k < faces.size();k++){
            Face t = (Face)faces.get(k);
            Loop loop = (Loop)t.getLoopList().get(0);
            ContourCalculator.setDigits(((PostpViewState)this.view.getViewState()).getFracDigits());
            ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min);
            resLimits = calc.getRespLimits();
            for(int j = 0;j < loop.getHalfEdgeList().size();j++){
                HalfEdge he = (HalfEdge)loop.getHalfEdgeList().get(j);
                Vertex v = he.getVertex();
                if(((Double)v.getValue((String)meshViewState.getXKey())) == null){
                    v.setValue((String)meshViewState.getXKey(), new Double(0));
                }
                if(((Double)v.getValue((String)meshViewState.getYKey())) == null){
                    v.setValue((String)meshViewState.getYKey(), new Double(0));
                }
                if(((Double)v.getValue((String)meshViewState.getZKey())) == null){
                    v.setValue((String)meshViewState.getZKey(), new Double(0));
                }
                double x = v.getCoords().x + ((Double)v.getValue((String)meshViewState.getXKey())).doubleValue() * meshViewState.getXScale();
                double y = v.getCoords().y + ((Double)v.getValue((String)meshViewState.getYKey())).doubleValue() * meshViewState.getYScale();
                double z = v.getCoords().z + ((Double)v.getValue((String)meshViewState.getZKey())).doubleValue() * meshViewState.getZScale();
                IPoint3d p = new IPoint3d(x, y, z);
                calc.addVertex(p, (Double)v.getValue(key));
            }
            calc.end();
            LinkedList<Contour> contoursList = new LinkedList<Contour>();
            contoursList = calc.getContoursMap();
            contoursOnMeshState.add(contoursList);
        }
        ((PostpController)this.view.getController()).setResLimits(resLimits);
    }

    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public void draw(Graphics2D g){
        if(this.nodalsPlotContoursState.isContourOnOff() && !this.postpViewState.isInAction()){
            IMatrix m = geoTransform.getMatrix();
            for(int k = 0;k < this.contours.size();k++){
                LinkedList<Contour> contoursList = new LinkedList<Contour>();
                contoursList = this.contours.get(k);
                for(int j = 0;j < contoursList.size() - 2;j++){
                    Contour contour = contoursList.get(j);
                    int[] ax = new int[contour.getContoursVertices().size()];
                    int[] ay = new int[contour.getContoursVertices().size()];
                    for(int i = 0;i < contour.getContoursVertices().size();i++){
                        IMatrix pt = new IMatrix(1, 4);
                        IMatrix ptL = new IMatrix(1, 4);
                        pt.setElement(0, 0, ((IPoint3d)contour.getContoursVertices().get(i)).x);
                        pt.setElement(0, 1, ((IPoint3d)contour.getContoursVertices().get(i)).y);
                        pt.setElement(0, 2, ((IPoint3d)contour.getContoursVertices().get(i)).z);
                        pt.setElement(0, 3, 1);
                        pt.mul(m);
                        ptL = pt;
                        ax[i] = ((PostpView)this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).x;
                        ay[i] = ((PostpView)this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).y;
                    }
                    Polygon s = new Polygon(ax, ay, contour.getContoursVertices().size());
                    Color color = ((Color)this.scaleColorsState.getColorsPalette().get(j));
                    g.setColor(color);
                    g.setStroke(new BasicStroke((float)((PostpViewState)this.view.getViewState()).getRangeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    if(!this.scaleColorsState.isTransparent()){
                        g.draw(s);
                    }
                    g.fill(s);
                }
            }
        }

        if(this.nodalsPlotContoursState.isContourMeshStateOnOff() && !this.postpViewState.isInAction()){
            IMatrix m = geoTransform.getMatrix();
            for(int k = 0;k < this.contoursOnMeshState.size();k++){
                LinkedList<Contour> contoursList = new LinkedList<Contour>();
                contoursList = this.contoursOnMeshState.get(k);
                for(int j = 0;j < contoursList.size() - 2;j++){
                    Contour contour = contoursList.get(j);
                    int[] ax = new int[contour.getContoursVertices().size()];
                    int[] ay = new int[contour.getContoursVertices().size()];
                    for(int i = 0;i < contour.getContoursVertices().size();i++){
                        IMatrix pt = new IMatrix(1, 4);
                        IMatrix ptL = new IMatrix(1, 4);
                        pt.setElement(0, 0, ((IPoint3d)contour.getContoursVertices().get(i)).x);
                        pt.setElement(0, 1, ((IPoint3d)contour.getContoursVertices().get(i)).y);
                        pt.setElement(0, 2, ((IPoint3d)contour.getContoursVertices().get(i)).z);
                        pt.setElement(0, 3, 1);
                        pt.mul(m);
                        ptL = pt;
                        ax[i] = ((PostpView)this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).x;
                        ay[i] = ((PostpView)this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).y;
                    }
                    Polygon s = new Polygon(ax, ay, contour.getContoursVertices().size());
                    Color color = ((Color)this.scaleColorsState.getColorsPalette().get(j));
                    g.setColor(color);
                    g.setStroke(new BasicStroke((float)((PostpViewState)this.view.getViewState()).getRangeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    if(!this.scaleColorsState.isTransparent()){
                        g.draw(s);
                    }
                    g.fill(s);
                }
            }
        }
    }

    private double findMaxNodeValue(){
        double vMax = 0;
        if(((Vertex)this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)){
            vMax = (Double)((Vertex)this.modelFemMesh.getVerticesList().get(0)).getValue(key);
        }else{
            vMax = (Double)((Vertex)this.modelFemMesh.getVerticesList().get(1)).getValue(key);
        }
        for(int i = 0;i < this.modelFemMesh.getVerticesList().size();i++){
            if(((Vertex)this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)){
                double aux = (Double)((Vertex)this.modelFemMesh.getVerticesList().get(i)).getValue(key);
                if(vMax < aux){
                    vMax = aux;
                }
            }
        }
        return vMax;
    }

    private double findMinNodeValue(){
        double vMin = 0;
        if(((Vertex)this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)){
            vMin = (Double)((Vertex)this.modelFemMesh.getVerticesList().get(0)).getValue(key);
        }else{
            vMin = (Double)((Vertex)this.modelFemMesh.getVerticesList().get(1)).getValue(key);
        }
        for(int i = 0;i < this.modelFemMesh.getVerticesList().size();i++){
            if(((Vertex)this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)){
                double aux = (Double)((Vertex)this.modelFemMesh.getVerticesList().get(i)).getValue(key);
                if(vMin > aux){
                    vMin = aux;
                }
            }
        }
        return vMin;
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
        return ContoursNodalResultsComposer.CONTOURS_NODAL_RESULTS;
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
