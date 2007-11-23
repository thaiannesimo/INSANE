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

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementLoadDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IValue;

public class ElementValuesComposer implements Composable{

    private IView view;
    private ArrayList<Draw> elementValuesDraw = new ArrayList<Draw>();

    private HalfEdgeDataStructure modelFemMesh;
    private ElementLoadVisualizable elementLoadVisualizable;

    public static final String ELEMENT_VALUE_COMPOSER = "ELEMENT_VALUE_COMPOSER";

    public ElementValuesComposer(){

    }

    public ElementValuesComposer(IView view, HalfEdgeDataStructure model){
	this.view = view;
	this.modelFemMesh = model;
	this.elementLoadVisualizable = view.getViewState().getElementLoadVisualizable();
    }

    public void compose(){
	if(this.view.getViewState().getElementLoadVisualizable().isOn()&& !this.view.getViewState().isInAction()){
	    elementValueCompose();
	}
    }

    @SuppressWarnings("unchecked")
    private void elementValueCompose(){
	elementValuesDraw = new ArrayList<Draw>();
	LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	for(int k = 0;k < faces.size();k++){
	    Face face = faces.get(k);
	    if(face.getKeys().contains("POINT_DUAL_VARIABLE")){
		ArrayList<IValue> valueList = (ArrayList<IValue>)face.getValue("POINT_DUAL_VARIABLE");
		for(int i=0;i<valueList.size();i++){
		    IValue value = valueList.get(i);
		    ElementLoadDraw.PontualLoadDraw draw = new ElementLoadDraw.PontualLoadDraw(value,this.view);
		    draw.setAngles((double[])face.getValue("Angles"));
		    elementValuesDraw.add(draw);
		}
	    }
	    if(face.getKeys().contains("LINE_DUAL_VARIABLE")){
		ArrayList<IValue> valueList = (ArrayList<IValue>)face.getValue("LINE_DUAL_VARIABLE");
		for(int i=0;i<valueList.size();i++){
		    IValue value = valueList.get(i);
		    ElementLoadDraw draw = new ElementLoadDraw(value,this.view);
		    draw.setAngles((double[])face.getValue("Angles"));
		    elementValuesDraw.add(draw);
		}
	    }
	    if(face.getKeys().contains("AREA_DUAL_VARIABLE")){
		ArrayList<IValue> valueList = (ArrayList<IValue>)face.getValue("AREA_DUAL_VARIABLE");
		for(int i=0;i<valueList.size();i++){
		    IValue value = valueList.get(i);
		    ElementLoadDraw draw = new ElementLoadDraw(value,this.view);
		    draw.setAngles((double[])face.getValue("Angles"));
		    elementValuesDraw.add(draw);
		} 
	    }
	    if(face.getKeys().contains("VOLUME_DUAL_VARIABLE")){
		ArrayList<IValue> valueList = (ArrayList<IValue>)face.getValue("VOLUME_DUAL_VARIABLE");
		for(int i=0;i<valueList.size();i++){
		    IValue value = valueList.get(i);
		    ElementLoadDraw draw = new ElementLoadDraw(value,this.view);
		    draw.setAngles((double[])face.getValue("Angles"));
		    elementValuesDraw.add(draw);
		}
	    }
	}
    }

    public boolean contains(Point2D arg0){
	// TODO Auto-generated method stub
	return false;
    }

    public void draw(Graphics2D g){
	elementValuesDraw(g);
    }

    private void elementValuesDraw(Graphics2D g){
	if(this.view.getViewState().getElementLoadVisualizable().isOn()&& !this.view.getViewState().isInAction()){
	    Draw draw;
	    for(int k = 0;k < this.elementValuesDraw.size();k++){
		draw = (ElementLoadDraw)elementValuesDraw.get(k);
		draw.draw(g);
	    }
	}

    }


    public void select(Point p){

    }

    public void selectAll(){
	// TODO Auto-generated method stub

    }

    public String getLabel(){
	return ElementValuesComposer.ELEMENT_VALUE_COMPOSER;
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
	return elementLoadVisualizable;
    }

    @Override
    public void setVisualizable(Visualizable visualizable) {
	this.elementLoadVisualizable = (ElementLoadVisualizable) visualizable;

    }

}// end of this class
