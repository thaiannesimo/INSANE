/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */

package br.ufmg.dees.insane.drawingAreaJOGL.controller;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A interface defining a model controller.
 * 
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public abstract class ControllerJOGL {
	
	private IViewJOGL view;
	private ArrayList<Composable> composers = new ArrayList<Composable>();
	
    /**
     * Creates all drawings necessary to display the model
     */
    public abstract void compose();

    public abstract void init();
    
    /**
     * Draw the componding model - The draws list.
     */
    public abstract void display(GLAutoDrawable drawable);

    // *****************************************************************************

    /**
     * Fits the space to the drawing boundaries.
     */
    public abstract void fit();

    // *****************************************************************************

    /**
     * Adds a Draw to the draws list and the necessary part to the model.
     */
    public abstract void add(Object obj);

    // *****************************************************************************

    /**
     * Receives a Draw object and removes it from the draws list and removes the
     * referent part of the model
     */
    public abstract void remove(Object obj);

    // *****************************************************************************

    /**
     * Remove all items from the draws list and the model.
     */
    public abstract void removeAll();

    // *****************************************************************************

    /**
     * Selects a draw that contains the given point.
     */
    public abstract void select(Point p);

    // *****************************************************************************

    /**
     * Selects all draw in the draws list.
     */
    public abstract void selectAll();

    // *****************************************************************************

    /**
     * Unselects all draw in the draws list.
     */
    public abstract void unSelectAll();

    // *****************************************************************************

    /**
     * Removes all the selected draw in the list and the referent part of the
     * model.
     */
    public abstract List removeSelection();

    // *****************************************************************************

    /**
     * Returns true if there is any selected draw in the list.
     */
    public abstract boolean isSelected();

    // *****************************************************************************

    /**
     * Returns true if some draw of the list contains the given point.
     */
    public abstract boolean contains(Point2D po);

    // *****************************************************************************

    /**
     * Returns true if some draw of the list contains the given point.
     */
    public abstract boolean contains(IPoint3d po);

    // *****************************************************************************

    public abstract Object get(Point2D po);

    // *****************************************************************************

    /**
     * Returns the list of a draw selected.
     */
    public abstract ArrayList getSelection();

    // *****************************************************************************

    /**
     * Returns the location of a draw that contains the given point.
     */
    public abstract Point pick(Point p);

	/**
	 * @return the view
	 */
	public IViewJOGL getView() {
		return view;
	}

	/**
	 * @param view the view to set
	 */
	public void setView(IViewJOGL view) {
		this.view = view;
	}

	/**
	 * @return the composers
	 */
	public ArrayList<Composable> getComposers() {
		return composers;
	}

	/**
	 * @param composers the composers to set
	 */
	public void setComposers(ArrayList<Composable> composers) {
		this.composers = composers;
	}

	/**
	 * Clears all composers of the controller.
	 */
	public void clearComposers() {
		this.composers.clear();
	}

	/**
	 * adds a composer into the controller.
	 * @param c The composer to be added
	 */
	public void addComposer(Composable c) {
		this.composers.add(c);
	}

	/**
	 * Removes a composer from the controller.
	 * @param label The composer label
	 */
	public void removeComposer(String label) {
		Composable composable;
		Iterator<Composable> it = composers.iterator();
		while (it.hasNext()) {
			composable = it.next();
			if (composable.getLabel().trim().equals(label)) {
				composers.remove(composable);
			}
		}
	}
	
	/**
	 * Gets a composer.
	 * @param  label The composer label
	 * @return The composer with the given label
	 */
	public Composable getComposer(String label) {
		Composable composable;
		Iterator<Composable> it = composers.iterator();
		while (it.hasNext()) {
			composable = it.next();
			if (composable.getLabel().trim().equals(label)) {
				return composable;
			}
		}
		return null;
	}
	
}
