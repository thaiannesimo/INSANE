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

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

public class VerticesComposer implements Composable{

    private IView view;
    private ArrayList<Draw> verticesDraw = new ArrayList<Draw>();
    private ArrayList<Draw> verticesStateDraw = new ArrayList<Draw>();
    public static final String VERTICES_COMPOSER = "VERTICES_COMPOSER";
    private LinkedList<Vertex> vertices;
    private VertexVisualizable vertexVisualizable;
    private MeshVisualizable meshVisualizable;
    private NumberFormat nf;

    public VerticesComposer(){

    }

    public VerticesComposer(IView view, LinkedList<Vertex> vertices){
        this.view = view;
        this.vertices = vertices;
        this.vertexVisualizable = ((PostpViewState)view.getViewState()).getVertexVisualizable();
        this.meshVisualizable = ((PostpViewState)view.getViewState()).getMeshVisualizable();
    }

    public synchronized void compose(){
        if(vertexVisualizable.isOn()){
            composeVerticesDraw();
        }
        if(this.meshVisualizable.isMeshStateOnOff() && vertexVisualizable.isStateOn() && meshVisualizable.isMeshStateOnOff()){
            composeVerticesStateDraw();
        }
    }

    private synchronized void composeVerticesDraw(){
        verticesDraw = new ArrayList<Draw>();
        IMatrix m = view.getViewState().getGeoTransform().getMatrix();
        for(int i = 0;i < this.vertices.size();i++){
            Vertex vertex =  this.vertices.get(i);
            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, (vertex.getCoords()).x);
            pt.setElement(0, 1, (vertex.getCoords()).y);
            pt.setElement(0, 2, (vertex.getCoords()).z);
            pt.setElement(0, 3, 1);
            pt.mul(m);

            double x = pt.getElement(0, 0);
            double y = pt.getElement(0, 1);
            // double z = pt.getElement(0,2);
            MarkDraw point = new MarkDraw(((PostpView)this.view).getDrawingArea().getViewPoint(x, y), "POINT", 3, (byte)1, (byte)10, this.vertices.get(i));
            point.setRepresents(this.vertices.get(i));
            verticesDraw.add(point);
        }
    }

    private synchronized void composeVerticesStateDraw(){
        String keyX = meshVisualizable.getXKey();
        String keyY = meshVisualizable.getYKey();
        String keyZ = meshVisualizable.getZKey();
        verticesStateDraw = new ArrayList<Draw>();
        IMatrix m = view.getViewState().getGeoTransform().getMatrix();
        // Creating the deformed vertices draws
        for(int i = 0;i < this.vertices.size();i++){
            Vertex vertex =  this.vertices.get(i);
            if((Double)vertex.getValue(keyX) == null){
                vertex.setValue(keyX, new Double(0));
            }
            if((Double)vertex.getValue(keyY) == null){
                vertex.setValue(keyY, new Double(0));
            }
            if((Double)vertex.getValue(keyZ) == null){
                vertex.setValue(keyZ, new Double(0));
            }

            double x = vertex.getCoords().x + ((Double)vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
            double y = vertex.getCoords().y + ((Double)vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
            double z = vertex.getCoords().z + ((Double)vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();

            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, x);
            pt.setElement(0, 1, y);
            pt.setElement(0, 2, z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            MarkDraw point = new MarkDraw(((PostpView)this.view).getDrawingArea().getViewPoint(pt.getElement(0, 0), pt.getElement(0, 1)), "POINT", 3, (byte)1, (byte)10);
            verticesStateDraw.add(point);
        }

    }

    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public synchronized void draw(Graphics2D g){
        if(this.vertexVisualizable.isOn() && !this.view.getViewState().isInAction()){
            verticesDraw(g);
        }
        if(this.vertexVisualizable.isStateOn() && meshVisualizable.isMeshStateOnOff() && !this.view.getViewState().isInAction()){
            verticesStateDraw(g);
        }
    }

    private synchronized void verticesDraw(Graphics2D g){
        //g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        nf = NumberFormat.getNumberInstance();
        for(int i = 0;i < this.vertices.size();i++){
            MarkDraw point = ((MarkDraw)verticesDraw.get(i));
            point.setMarkColor(vertexVisualizable.getColor());
            point.setSize(new Dimension(vertexVisualizable.getMarkSize(), vertexVisualizable.getMarkSize()));
            point.setType(vertexVisualizable.getMarkType());
            if(vertexVisualizable.isLabelOn() && !vertexVisualizable.isCoordsOn()){
                point.setLabelColor(vertexVisualizable.getLabelColor());
                String lb = (this.vertices.get(i)).getId();
                point.setLabelOn(true);
                point.setLabel(lb);
            }
            if(!vertexVisualizable.isLabelOn() && vertexVisualizable.isCoordsOn()){
                point.setLabelColor(vertexVisualizable.getLabelColor());
                String lb = ("(" + nf.format(((this.vertices.get(i)).getCoords()).x) + ";" + nf.format(((this.vertices.get(i)).getCoords()).y) + ")");
                point.setLabelOn(true);
                point.setLabel(lb);
            }
            if(vertexVisualizable.isLabelOn() && vertexVisualizable.isCoordsOn()){
                point.setLabelColor(vertexVisualizable.getLabelColor());
                String lb = (this.vertices.get(i)).getId() + " - " + "(" + nf.format(((this.vertices.get(i)).getCoords()).x) + ";" + nf.format(((this.vertices.get(i)).getCoords()).y) + ")";
                point.setLabelOn(true);
                point.setLabel(lb);
            }
            if(!vertexVisualizable.isLabelOn() && !vertexVisualizable.isCoordsOn()){
                point.setLabelOn(false);
            }
            point.setLabelFont(vertexVisualizable.getLabelFontType());
            point.setLabelSize(vertexVisualizable.getLabelSize());
            point.setLabelStyle(vertexVisualizable.getLabelStyle());

            point.draw(g);
        }
    }

    private synchronized void verticesStateDraw(Graphics2D g){
        // Drawing the vertices
        for(int i = 0;i < this.verticesStateDraw.size();i++){
            MarkDraw point = ((MarkDraw)verticesStateDraw.get(i));
            point.setMarkColor(vertexVisualizable.getStateColor());
            point.setSize(new Dimension(vertexVisualizable.getMarkSize(), vertexVisualizable.getMarkSize()));
            g.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            point.setType(vertexVisualizable.getMarkType());
            point.draw(g);
        }
    }

    public void select(Point p){
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;
        int index;
        if(((PostpViewState)view.getViewState()).isNodesSelected()){
            ListIterator<Draw> vtx = verticesDraw.listIterator();
            while(vtx.hasNext()){
                draw = vtx.next();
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
        return VerticesComposer.VERTICES_COMPOSER;
    }

    @Override
    public boolean contains(IPoint3d arg0) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void unSelectAll(){
        // TODO Auto-generated method stub
        
    }

    public boolean isSelected(){
        Draw draw;

        ListIterator<Draw> vtx = verticesDraw.listIterator();
        while(vtx.hasNext()){
            draw = vtx.next();
            if(draw.isSelected()){
                return true;
            }
        }

        ListIterator<Draw> vtxD = verticesStateDraw.listIterator();
        while(vtxD.hasNext()){
            draw = vtxD.next();
            if(draw.isSelected()){
                return true;
            }
        }

        return false;

    }

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return vertexVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.vertexVisualizable = (VertexVisualizable)visualizable;
		
	}
    
}// end of this class
