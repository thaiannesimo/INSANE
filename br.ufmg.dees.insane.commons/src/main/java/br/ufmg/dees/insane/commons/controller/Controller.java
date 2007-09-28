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

package br.ufmg.dees.insane.commons.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A interface defining a model controller.
 * 
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public abstract class Controller {

    protected IView view;
    protected ArrayList<Composable> composers = new ArrayList<Composable>();
    protected ArrayList<Object> selections = new ArrayList<Object>();
    protected Vertex barycenter; 

    /**
     * Initialize all composers of this controller
     */
    public abstract void init();

    /**
     * Adds a Draw to the draws list and the necessary part to the model.
     */
    public abstract void add(Object obj);

    /**
     * Receives a Draw object and removes it from the draws list and removes the
     * referent part of the model
     */
    public abstract void remove(Object obj);

    /**
     * Remove all items from the draws list and the model.
     */
    public abstract void removeAll();

    /**
     * Removes all the selected draw in the list and the referent part of the
     * model.
     */
    public abstract List<ArrayList<Object>> removeSelection();

    /**
     * Returns true if there is any selected draw in the list.
     */
    public abstract boolean isSelected();


    public abstract Object get(Point2D po);

    /**
     * Selects a draw that contains the given point.
     */
    public void select(Point p) {
	Iterator<Composable> it = this.composers.iterator();
	while(it.hasNext()) {
	    it.next().select(p);
	}
    }

    /**
     * Selects all draw in the draws list.
     */
    public void selectAll() {
	Iterator<Composable> it = this.composers.iterator();
	while(it.hasNext()) 
	{
	    it.next().selectAll();
	}
    }

    /**
     * Unselects all draw in the draws list.
     */
    public void unSelectAll() {
	selections.clear();
    }

    /**
     * Returns true if some draw of the list contains the given point.
     */
    public boolean contains(IPoint3d p3d) {
	boolean b = false; 
	Iterator<Composable> it = composers.iterator();
	while(it.hasNext()){
	    it.next().contains(p3d);
	}
	return b;
    }


    /**
     * Creates all drawings necessary to display the model
     */
    public void compose(){
	Iterator<Composable> it = composers.iterator();
	while(it.hasNext()){
	    Composable composable = it.next();
	    if(composable.isOn()){
		composable.compose();
	    }
	}
    }

    /**
     * Draw the componding model - The draws list.
     */
    public void draw(Graphics2D g){
	Composable composable;
	Iterator<Composable> it = composers.iterator();
	while(it.hasNext()){
	    composable = it.next();
	    if(composable.isOn()){
		composable.draw(g);
	    }
	}
    }

    /**
     * Fits the space to the drawing boundaries.
     */
    public void fit() {
	Rectangle2D.Double limits = findMinMax();
	limits.x = limits.x-0.15*limits.getWidth();
	limits.y = limits.y-0.15*limits.getHeight();
	limits.width =  1.15*limits.width;
	limits.height = 1.15*limits.height;
	this.view.getViewState().setLimits(limits);
	this.view.getDrawingArea().setZoom(limits);
    }

    protected abstract Rectangle2D.Double findMinMax();

    /**
     * Returns the list of a draw selected.
     */
    public ArrayList<Object> getSelection() {
	return this.selections;
    }

    /**
     * Returns the location of a draw that contains the given point.
     */
    public abstract Point pick(Point p);

    public abstract Vertex computeBarycenter();

    public Vertex getBarycenter(){
	return this.barycenter;
    }

    public void setBarycenter(Vertex barycenter){
	this.barycenter = barycenter;
    }

    public void clearComposers(){
	this.composers.clear();
    }

    public void addComposer(Composable c){
	this.composers.add(c);
    }

    public void removeComposer(String label) {
	Composable composable;
	Iterator<Composable> it = composers.iterator();
	while(it.hasNext()){
	    composable = it.next();
	    if(composable.getLabel().trim().equals(label)){
		composers.remove(composable);
	    }
	}
    }

    public IView getView() {
	return view;
    }

    public void setView(IView view) {
	this.view = view;
    }

    public Composable getComposer(String label) {
	Composable composable;
	Iterator<Composable> it = composers.iterator();
	while(it.hasNext()){
	    composable = it.next();
	    if(composable.getLabel().trim().equals(label)){
		return composable;
	    }
	}
	return null;
    }

    public ArrayList<Composable> getComposers() {
	return composers;
    }

    public void setComposers(ArrayList<Composable> composers) {
	this.composers = composers;
    }

}//End of This Class
