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
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.IPoint3d;

public class NodalLoadsComposer implements Composable{

    private IView view;
    private ArrayList<Draw> nodalLoadsDraw = new ArrayList<Draw>();
    private ArrayList<Draw> nodalLoadsOnMeshStateDraw = new ArrayList<Draw>();
    public static final String NODAL_LOADS_COMPOSER = "NODAL_LOADS_COMPOSER";
    private LinkedList<Vertex> vertices;

    private PostpViewState postpViewState;
    private NodalLoadVisualizable nodalLoadVisualizable;
    private MeshVisualizable meshVisualizable;

    public NodalLoadsComposer(){

    }

    public NodalLoadsComposer(IView view, LinkedList<Vertex> vertices){
        this.view = view;
        this.postpViewState = ((PostpViewState)view.getViewState());
        this.nodalLoadVisualizable = ((PostpViewState)view.getViewState()).getNodalLoadVisualizable();
        this.meshVisualizable = ((PostpViewState)view.getViewState()).getMeshVisualizable();
        this.vertices = vertices;
    }

    public void compose(){
        if(this.nodalLoadVisualizable.isOn() && this.meshVisualizable.isMeshOnOff() && !this.postpViewState.isInAction()){
            nodalLoadsCompose();
        }

        if(this.nodalLoadVisualizable.isStateOn() && this.meshVisualizable.isMeshStateOnOff() && !this.postpViewState.isInAction()){
            nodalLoadsOnMeshState();
        }

    }

    private void nodalLoadsCompose(){
        nodalLoadsDraw = new ArrayList<Draw>();

        Vertex vertex = new Vertex();

        Iterator<Vertex> itr = this.vertices.iterator();
        while(itr.hasNext()){
            vertex = itr.next();
            boolean nLFx = false;
            boolean nLFy = false;
            boolean nLFz = false;
            boolean nLMx = false;
            boolean nLMy = false;
            boolean nLMz = false;

            if(vertex.getValues().containsKey("Load-Dx")){
                if(((Double)vertex.getValue("Load-Dx")) != 0.0){
                    nLFx = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Dy")){
                if(((Double)vertex.getValue("Load-Dy")) != 0.0){
                    nLFy = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Dz")){
                if(((Double)vertex.getValue("Load-Dz")) != 0.0){
                    nLFz = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Rx")){
                if(((Double)vertex.getValue("Load-Rx")) != 0.0){
                    nLMx = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Ry")){
                if(((Double)vertex.getValue("Load-Ry")) != 0.0){
                    nLMy = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Rz")){
                if(((Double)vertex.getValue("Load-Rz")) != 0.0){
                    nLMz = true;
                }
            }

            if(nLFx){
                Draw draw = new NodalLoadDraw.FX(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Dx")) > 0){
                    draw.setAngle(0);
                    draw.setLabelOn(false);
                    draw.setLabel(""+(vertex.getValue("Load-Dx")));
                    
                }else if(((Double)vertex.getValue("Load-Dx")) < 0){
                    draw.setAngle(Math.PI);
                    draw.setLabelOn(false);
                    draw.setLabel(""+(vertex.getValue("Load-Dx")));
                }
                nodalLoadsDraw.add(draw);
            }

            if(nLFy){
                Draw draw = new NodalLoadDraw.FY(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Dy")) > 0){
                    draw.setAngle(0);
                    draw.setLabelOn(false);
                    draw.setLabel(""+(vertex.getValue("Load-Dy")));
                }else if(((Double)vertex.getValue("Load-Dy")) < 0){
                    draw.setAngle(Math.PI);
                    draw.setLabelOn(false);
                    draw.setLabel(""+(vertex.getValue("Load-Dy")));
                }
                nodalLoadsDraw.add(draw);
            }

            if(nLFz){
                Draw draw = new NodalLoadDraw.FZ(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Dz")) > 0){
                    draw.setAngle(0);
                    draw.setLabelOn(false);
                    draw.setLabel(""+(vertex.getValue("Load-Dz")));
                }else if(((Double)vertex.getValue("Load-Dz")) < 0){
                    draw.setAngle(Math.PI);
                    draw.setLabelOn(false);
                    draw.setLabel(""+(vertex.getValue("Load-Dz")));
                }
                nodalLoadsDraw.add(draw);
            }

            if(nLMx){
                Draw draw = new NodalLoadDraw.MX(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Rx")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Rx")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsDraw.add(draw);
            }

            if(nLMy){
                Draw draw = new NodalLoadDraw.MY(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Ry")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Ry")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsDraw.add(draw);
            }

            if(nLMz){
                Draw draw = new NodalLoadDraw.MZ(vertex.getCoords(), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Rz")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Rz")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsDraw.add(draw);
            }
        }// end loop vertices
    }

    private void nodalLoadsOnMeshState(){
        nodalLoadsOnMeshStateDraw = new ArrayList<Draw>();

        Vertex vertex = new Vertex();

        Iterator<Vertex> itr = this.vertices.iterator();
        while(itr.hasNext()){
            vertex = itr.next();
            boolean nLFx = false;
            boolean nLFy = false;
            boolean nLFz = false;
            boolean nLMx = false;
            boolean nLMy = false;
            boolean nLMz = false;

            if(vertex.getValues().containsKey("Load-Dx")){
                if(((Double)vertex.getValue("Load-Dx")) != 0.0){
                    nLFx = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Dy")){
                if(((Double)vertex.getValue("Load-Dy")) != 0.0){
                    nLFy = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Dz")){
                if(((Double)vertex.getValue("Load-Dz")) != 0.0){
                    nLFz = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Rx")){
                if(((Double)vertex.getValue("Load-Rx")) != 0.0){
                    nLMx = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Ry")){
                if(((Double)vertex.getValue("Load-Ry")) != 0.0){
                    nLMy = true;
                }
            }
            if(vertex.getValues().containsKey("Load-Rz")){
                if(((Double)vertex.getValue("Load-Rz")) != 0.0){
                    nLMz = true;
                }
            }

            double xv = vertex.getCoords().x + ((Double)vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
            double yv = vertex.getCoords().y + ((Double)vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
            double zv = vertex.getCoords().z + ((Double)vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();

            if(nLFx){
                Draw draw = new NodalLoadDraw.FX(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Dx")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Dx")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsOnMeshStateDraw.add(draw);
            }

            if(nLFy){
                Draw draw = new NodalLoadDraw.FY(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Dy")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Dy")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsOnMeshStateDraw.add(draw);
            }

            if(nLFz){
                Draw draw = new NodalLoadDraw.FZ(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Dz")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Dz")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsOnMeshStateDraw.add(draw);
            }

            if(nLMx){
                Draw draw = new NodalLoadDraw.MX(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Rx")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Rx")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsOnMeshStateDraw.add(draw);
            }

            if(nLMy){
                Draw draw = new NodalLoadDraw.MY(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Ry")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Ry")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsOnMeshStateDraw.add(draw);
            }

            if(nLMz){
                Draw draw = new NodalLoadDraw.MZ(new IPoint3d(xv, yv, zv), this.view, vertex);
                draw.setRepresents(vertex);
                if(((Double)vertex.getValue("Load-Rz")) > 0){
                    draw.setAngle(0);
                }else if(((Double)vertex.getValue("Load-Rz")) < 0){
                    draw.setAngle(Math.PI);
                }
                nodalLoadsOnMeshStateDraw.add(draw);
            }
        }// end loop vertices

    }

    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public void draw(Graphics2D g){
        if(this.nodalLoadVisualizable.isOn() && !this.postpViewState.isInAction()){
         // Draws loads
            Draw draw;
            g.setColor(Color.BLUE);
            g.setStroke(new BasicStroke((float)1.5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            ListIterator<Draw> sts = nodalLoadsDraw.listIterator();
            while(sts.hasNext()){
                draw = sts.next();
                draw.setScale(1);
                draw.draw(g);
            }
        }

        if(this.nodalLoadVisualizable.isStateOn() && !this.postpViewState.isInAction()){
            // Draws loads
            Draw draw;
            g.setColor(Color.GREEN);
            g.setStroke(new BasicStroke((float)2.5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            ListIterator<Draw> sts = nodalLoadsOnMeshStateDraw.listIterator();
            while(sts.hasNext()){
                draw = sts.next();
                draw.setScale(1);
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

    public String getLabel(){
        return NodalLoadsComposer.NODAL_LOADS_COMPOSER;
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
		return nodalLoadVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadVisualizable = (NodalLoadVisualizable) visualizable;
		
	}

}// end of this class
