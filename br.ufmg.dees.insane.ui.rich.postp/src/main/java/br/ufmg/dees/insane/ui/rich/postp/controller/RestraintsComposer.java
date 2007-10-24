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
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.RestraintsDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.IPoint3d;

public class RestraintsComposer implements Composable{

    private IView view;
    private ArrayList<Draw> restraintsDraw = new ArrayList<Draw>();
    private ArrayList<Draw> restraintsOnMeshStateDraw = new ArrayList<Draw>();
    private boolean isOn = true;
    public static final String RESTRAINTS_COMPOSER = "RESTRAINTS_COMPOSER";
    private LinkedList<Vertex> vertices;

    private PostpViewState postpViewState;
    private RestraintsVisualizable restraintsVisualizable;
    private MeshVisualizable meshVisualizable;

    public RestraintsComposer(){

    }

    public RestraintsComposer(IView view, LinkedList<Vertex> vertices){
        this.view = view;
        this.postpViewState = ((PostpViewState)view.getViewState());
        this.restraintsVisualizable = ((PostpViewState)view.getViewState()).getRestraintsVisualizable();
        this.meshVisualizable = ((PostpViewState)view.getViewState()).getMeshVisualizable();
        this.vertices = vertices;
    }

    public void compose(){
        if(this.restraintsVisualizable.isOn() && !this.postpViewState.isInAction()){
            restraintsCompose();
        }

        if(this.meshVisualizable.isMeshStateOnOff() && this.restraintsVisualizable.isStateOn() && !this.postpViewState.isInAction()){
            restraintsOnMeshStateCompose();
        }

    }

    private void restraintsCompose(){
        restraintsDraw = new ArrayList<Draw>();
        Vertex vertex = new Vertex();

        Iterator<Vertex> itr = this.vertices.iterator();
        while(itr.hasNext()){
            vertex = itr.next();
            boolean Rdx = false;
            boolean Rdy = false;
            boolean Rdz = false;
            boolean Rrx = false;
            boolean Rry = false;
            boolean Rrz = false;

            // adding supports and springs
            if(vertex.getValues().containsKey("RESTRAINTS-Dx")){
                Rdx = (Boolean)vertex.getValue("RESTRAINTS-Dx");
            }
            if(vertex.getValues().containsKey("RESTRAINTS-Dy")){
                Rdy = (Boolean)vertex.getValue("RESTRAINTS-Dy");
            }
            if(vertex.getValues().containsKey("RESTRAINTS-Dz")){
                Rdz = (Boolean)vertex.getValue("RESTRAINTS-Dz");
            }

            if(vertex.getValues().containsKey("RESTRAINTS-Rx")){
                Rrx = (Boolean)vertex.getValue("RESTRAINTS-Rx");
            }

            if(vertex.getValues().containsKey("RESTRAINTS-Ry")){
                Rry = (Boolean)vertex.getValue("RESTRAINTS-Ry");
            }
            if(vertex.getValues().containsKey("RESTRAINTS-Rz")){
                Rrz = (Boolean)vertex.getValue("RESTRAINTS-Rz");
            }

            // Restraints DX
            if(Rdx){
                Draw draw = new RestraintsDraw.DX(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraints DY
            if(Rdy){
                Draw draw = new RestraintsDraw.DY(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraints DZ
            if(Rdz){
                Draw draw = new RestraintsDraw.DZ(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraint RX
            if(Rrx){
                Draw draw = new RestraintsDraw.RX(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraint RY
            if(Rry){
                Draw draw = new RestraintsDraw.RY(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraint RZ
            if(Rrz){
                Draw draw = new RestraintsDraw.RZ(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }
        }// end loop of vertices
    }

    private void restraintsOnMeshStateCompose(){
        restraintsOnMeshStateDraw = new ArrayList<Draw>();
        Vertex vertex = new Vertex();

        Iterator<Vertex> itr = this.vertices.iterator();
        while(itr.hasNext()){
            vertex = itr.next();
            boolean Rdx = false;
            boolean Rdy = false;
            boolean Rdz = false;
            boolean Rrx = false;
            boolean Rry = false;
            boolean Rrz = false;

            // adding supports and springs
            if(vertex.getValues().containsKey("RESTRAINTS-Dx")){
                Rdx = (Boolean)vertex.getValue("RESTRAINTS-Dx");
            }
            if(vertex.getValues().containsKey("RESTRAINTS-Dy")){
                Rdy = (Boolean)vertex.getValue("RESTRAINTS-Dy");
            }
            if(vertex.getValues().containsKey("RESTRAINTS-Dz")){
                Rdz = (Boolean)vertex.getValue("RESTRAINTS-Dz");
            }

            if(vertex.getValues().containsKey("RESTRAINTS-Rx")){
                Rrx = (Boolean)vertex.getValue("RESTRAINTS-Rx");
            }

            if(vertex.getValues().containsKey("RESTRAINTS-Ry")){
                Rry = (Boolean)vertex.getValue("RESTRAINTS-Ry");
            }
            if(vertex.getValues().containsKey("RESTRAINTS-Rz")){
                Rrz = (Boolean)vertex.getValue("RESTRAINTS-Rz");
            }

            double xv = vertex.getCoords().x + ((Double)vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
            double yv = vertex.getCoords().y + ((Double)vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
            double zv = vertex.getCoords().z + ((Double)vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();

            // Restraints DX
            if(Rdx){
                Draw draw = new RestraintsDraw.DX(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraints DY
            if(Rdy){
                Draw draw = new RestraintsDraw.DY(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraints DZ
            if(Rdz){
                Draw draw = new RestraintsDraw.DZ(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraint RX
            if(Rrx){
                Draw draw = new RestraintsDraw.RX(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraint RY
            if(Rry){
                Draw draw = new RestraintsDraw.RY(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

            // Restraint RZ
            if(Rrz){
                Draw draw = new RestraintsDraw.RZ(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                restraintsDraw.add(draw);
            }

        }// end loop of vertices

    }

    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public void draw(Graphics2D g){
        if(this.restraintsVisualizable.isOn() && !this.view.getViewState().isInAction()){
            // Draws supports
            Draw draw;
            g.setColor(Color.GREEN);
            g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            ListIterator<Draw> sts = restraintsDraw.listIterator();
            while(sts.hasNext()){
                draw = sts.next();
                draw.draw(g);
            }
        }

        if(this.restraintsVisualizable.isStateOn() && !this.postpViewState.isInAction()){
            // Draws supports
            Draw draw;
            g.setColor(Color.GREEN);
            g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            ListIterator<Draw> sts = restraintsOnMeshStateDraw.listIterator();
            while(sts.hasNext()){
                draw = sts.next();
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
        return RestraintsComposer.RESTRAINTS_COMPOSER;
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
