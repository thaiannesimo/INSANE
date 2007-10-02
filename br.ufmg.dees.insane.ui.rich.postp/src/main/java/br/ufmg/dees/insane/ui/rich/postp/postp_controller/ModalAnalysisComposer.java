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
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.EdgeViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.MeshStateViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.VertexViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

public class ModalAnalysisComposer implements Composable{

    private IView view;
    private ArrayList<Draw> verticesStateDraw = new ArrayList<Draw>();
    private ArrayList<Draw> edgesOnMeshStateDraw = new ArrayList<Draw>();
    private boolean isOn = true;
    public static final String EDGES_COMPOSER = "EDGES_COMPOSER";
    private LinkedList<Edge> edges;
    private LinkedList<Vertex> vertices;
    private PostpViewState postpViewState;

    private double param = 1.0;
    private double delta = -0.1;
    private int cont = 0;

    public ModalAnalysisComposer(){

    }

    public ModalAnalysisComposer(IView view, HalfEdgeDataStructure model){
        this.view = view;
        this.edges = model.getEdgesList();
        this.vertices = model.getVerticesList();
        this.postpViewState = ((PostpViewState)view.getViewState());
    }

    public void compose(){
        
    }

    private void composeVertices(double param){
        NumberFormat f;
        f = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
        f.setMaximumFractionDigits(2);
        param = Double.parseDouble(f.format(param));
        
        MeshStateViewState meshState = this.postpViewState.getMeshStateViewState();
        String keyX = meshState.getXKey();
        String keyY = meshState.getYKey();
        String keyZ = meshState.getZKey();
        verticesStateDraw = new ArrayList<Draw>();
        IMatrix m = view.getViewState().getGeoTransform().getMatrix();
        for(int i = 0;i < this.vertices.size();i++){
            Vertex vertex = this.vertices.get(i);
            
            if((Double)vertex.getValue(keyX) == null){
                vertex.setValue(keyX, new Double(0));
            }
            if((Double)vertex.getValue(keyY) == null){
                vertex.setValue(keyY, new Double(0));
            }
            if((Double)vertex.getValue(keyZ) == null){
                vertex.setValue(keyZ, new Double(0));
            }

            double x = vertex.getCoords().x + (((Double)vertex.getValue(keyX)).doubleValue() * meshState.getXScale() * param);
            double y = vertex.getCoords().y + (((Double)vertex.getValue(keyY)).doubleValue() * meshState.getYScale() * param);
            double z = vertex.getCoords().z + (((Double)vertex.getValue(keyZ)).doubleValue() * meshState.getZScale() * param);
           
            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, x);
            pt.setElement(0, 1, y);
            pt.setElement(0, 2, z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            Point p = ((PostpView)this.view).getDrawingArea().getViewPoint(pt.getElement(0, 0), pt.getElement(0, 1));
            
            MarkDraw point = new MarkDraw(p, "POINT", 2, (byte)1, (byte)10);
            verticesStateDraw.add(point);
        }
    }

    private void composeEdges(double param){
        NumberFormat f;
        f = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
        f.setMaximumFractionDigits(2);
        param = Double.parseDouble(f.format(param));
        
        edgesOnMeshStateDraw = new ArrayList<Draw>();
        MeshStateViewState meshState = this.postpViewState.getMeshStateViewState();
        String keyX = meshState.getXKey();
        String keyY = meshState.getYKey();
        String keyZ = meshState.getZKey();
        for(int i = 0;i < this.edges.size();i++){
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

            double x1 = v1.getCoords().x + ((Double)v1.getValue(keyX)).doubleValue() * meshState.getXScale() * param;
            double y1 = v1.getCoords().y + ((Double)v1.getValue(keyY)).doubleValue() * meshState.getYScale() * param;
            double z1 = v1.getCoords().z + ((Double)v1.getValue(keyZ)).doubleValue() * meshState.getZScale() * param;

            double x2 = v2.getCoords().x + ((Double)v2.getValue(keyX)).doubleValue() * meshState.getXScale() * param;
            double y2 = v2.getCoords().y + ((Double)v2.getValue(keyY)).doubleValue() * meshState.getYScale() * param;
            double z2 = v2.getCoords().z + ((Double)v2.getValue(keyZ)).doubleValue() * meshState.getZScale() * param;
            
            LineDraw line = new LineDraw(new IPoint3d(x1, y1, z1), new IPoint3d(x2, y2, z2), this.view, edge);
            edgesOnMeshStateDraw.add(line);
        }
    }

    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public void draw(Graphics2D g){
        if(((PostpViewState)this.view.getViewState()).getStepState().isAnimationActiveted()){
            composeVertices(param);
            composeEdges(param);
            drawEdges(g);
            drawVertices(g);
            param += delta;
            if(cont == 20){
                delta = delta * -1;
                cont = 0;
            }
            cont++;
        }else{
            param=1.0;
            composeVertices(param);
            composeEdges(param);
            drawEdges(g);
            drawVertices(g);
        }
    }

    private void drawVertices(Graphics2D g){
        VertexViewState vertexViewState = this.postpViewState.getVertexViewState();
        for(int i = 0;i < this.verticesStateDraw.size();i++){
            MarkDraw point = ((MarkDraw)verticesStateDraw.get(i));
            point.setMarkColor(vertexViewState.getStateColor());
            point.setSize(new Dimension(vertexViewState.getMarkStateSize(), vertexViewState.getMarkStateSize()));
            g.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            point.setType(vertexViewState.getMarkType());
            point.draw(g);
        }
    }

    private void drawEdges(Graphics2D g){
        EdgeViewState edgeViewState = this.postpViewState.getEdgeViewState();
        Draw draw;
        g.setColor(Color.GREEN);
        g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator<Draw> sts = edgesOnMeshStateDraw.listIterator();
        while(sts.hasNext()){
            draw = sts.next();
            ((LineDraw)draw).setColor(edgeViewState.getStateColor());
            ((LineDraw)draw).setWidth(edgeViewState.getStateWidth());
            draw.draw(g);
        }
    }

    public void reset(){
        param = 1.0;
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
        return ModalAnalysisComposer.EDGES_COMPOSER;
    }

    @Override
    public boolean contains(IPoint3d arg0){
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void unSelectAll(){
        // TODO Auto-generated method stub
    }

}// end of this class
