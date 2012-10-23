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
package br.ufmg.dees.insane.model.femModel.generalValue;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a distributed restraint.<br>
 * @author  Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since  May 2011
 */
public abstract class ElementValue implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	/** An ArrayList containing the multiple PointLoads which form this ElementValue. */
	private final ArrayList<PointValue> pointValues;

	/** An function that describe the variation of this ElementValue. */
	private Shape function;

	/**
	 * Constructs a new ElementValue.
	 */
	public ElementValue() {
		pointValues = new ArrayList<PointValue>();
	}

	/**
	 * Constructs a new ElementValue as a copy of the given one.
	 * @param el the ElementValue to be copied
	 */
	public ElementValue(ElementValue el) {
		pointValues = new ArrayList<PointValue>();
		ArrayList<PointValue> points = el.getPointValuesList();
		ListIterator<PointValue> pls = points.listIterator();
		while (pls.hasNext()) {
			PointValue pl = new PointValue(pls.next());
			pointValues.add(pl);
		}
	}

	/** 
	 * Returns the number of values of this ElementValue.
	 * @return The number of values of this ElementValue.
	 */
	public int getNumberOfValues() {
		return (pointValues.size());
	}

	/** 
	 * Returns the list of PointValues of this ElementValue.
	 * @return The list of PointValues of this ElementValue.
	 */
	public ArrayList<PointValue> getPointValuesList() {
		return (pointValues);
	}


	/** 
	 * Adds a PointValue to this ElementValue.
	 * @param ptRestraint The PointValue to be added.
	 */
	public void add(PointValue ptRestraint) {
		pointValues.add(ptRestraint);
	}

	/** 
	 * Scales the value value of this PointValue.
	 * @param factor The scaling factor.
	 */
	public void scale(double factor) {
		ListIterator<PointValue> pls = pointValues.listIterator();
		while (pls.hasNext()) {
			PointValue pl = pls.next();
			pl.scale(factor);
		}
	}

	/**
	 * Returns the function that describes the variation of this ElementValue.
	 * @return the function that describes the variation of this ElementValue
	 */
	public Shape getShape() {
		return function;
	}

	/**
	 * Sets the function that describes the variation of this ElementValue.
	 * @param shape the function to set
	 */
	protected void setShape(Shape shape) {
		this.function = shape;
	}

	/**
	 * Sets the function that describes the variation of this ElementValue.
	 */
	public abstract void initShape();

	/**
	 * Verify the instance of this object and return the corresponding type of MfreeElement.
	 * The MfreeElement of this type will be created to serve as Restraint Element.  Attention 
	 * may have be paid to the fact that the incidence of the new MfreeElement will be on the 
	 * points restraints. 
	 * @return et the String with the type of instance of this object.
	 */
	public abstract String getMfreeElementRestType();

}
