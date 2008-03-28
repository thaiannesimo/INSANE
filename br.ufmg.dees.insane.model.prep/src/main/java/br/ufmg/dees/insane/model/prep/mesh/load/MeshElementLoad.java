/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
 */
package br.ufmg.dees.insane.model.prep.mesh.load;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.scalarFunction.IValue;

/**
 * A class representing a distributed load.<br>
 * It may be a constant distributed load, a trapezoidal distributed load or a triangular distributed load.
 * @author  Ferreira, Reginaldo & Roque Pitangueira
 * @since  September 2003
 * @version 19/02/2008
 */
public class MeshElementLoad implements Serializable {

	private static final long serialVersionUID = 1L;

	/** An ArrayList containing the multiple PointLoads which form this ElementLoad. */
	private ArrayList<MeshPointLoad> pointLoads;
	
	/** An function that describe the variation of this ElementLoad. */
	private Shape function;
	
	/** An ArrayList containing the values that represents the mapping point loads. */
	private ArrayList<IValue> loadValues;
	
	private double[] angles;
	
	/**
	 * Constructs a new ElementLoad.
	 */
	public MeshElementLoad() {
		pointLoads = new ArrayList<MeshPointLoad>();
		angles = new double[3];
		loadValues = new ArrayList<IValue>();
	}
	
	/**
	 * Constructs a new ElementLoad as a copy of the given one.
	 * @param el the ElementLoad to be copied
	 */
	public MeshElementLoad(MeshElementLoad el) {
		pointLoads = new ArrayList<MeshPointLoad>();
		ArrayList<MeshPointLoad> points = el.getPointLoadsList();
		ListIterator<MeshPointLoad> pls = points.listIterator();
		while (pls.hasNext()) {
			MeshPointLoad pl = new MeshPointLoad(pls.next());
			pointLoads.add(pl);
		}
	}
	
	
	/** 
	 * Returns the number of loads of this ElementLoad.
	 * @return The number of loads of this ElementLoad.
	 */
	public int getNumberOfLoads() {
		return (pointLoads.size());
	}

	/** 
	 * Returns the list of PointLoads of this ElementLoad.
	 * @return The list of PointLoads of this ElementLoad.
	 */
	public ArrayList<MeshPointLoad> getPointLoadsList() {
		return (pointLoads);
	}


	/** 
	 * Adds a PointLoad to this ElementLoad.
	 * @param a The PointLoad to be added.
	 */
	public void add(MeshPointLoad a) {
		pointLoads.add(a);
	}

	/**
	 * @return the function
	 */
	public Shape getShape() {
		return function;
	}

	/**
	 * @param function the function to set
	 */
	public void setShape(Shape function) {
		this.function = function;
	}

	/**
	 * @return the loadValues
	 */
	public ArrayList<IValue> getLoadValues() {
		return loadValues;
	}

	/**
	 * @param loadValues the loadValues to set
	 */
	public void setLoadValues(ArrayList<IValue> loadValues) {
		this.loadValues = loadValues;
	}

	/**
	 * @return the angles
	 */
	public double[] getAngles() {
		return angles;
	}

	/**
	 * @param angles the angles to set
	 */
	public void setAngles(double[] angles) {
		this.angles = angles;
	}

}
