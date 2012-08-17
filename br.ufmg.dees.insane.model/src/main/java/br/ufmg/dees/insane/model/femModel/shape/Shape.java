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
package br.ufmg.dees.insane.model.femModel.shape;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundary;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a shape function in natural coords.
 *
 * @author Flavio Fonseca, Marcelo Lucas, Roque Pitangueira, Samir Silva
 * @since September 2003, last modified August 2007
 */

public abstract class Shape {

	/** 
	 * Returns the IVector containing the values of shape function evalueted in provided points.
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return The IVector containing the values of shape function evaluated in provided points.
	 */
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/** 
	 * Returns the IMatrix containing the values of shape function derived and evalueted in provided points.
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return The IMatrix containing the values of shape function derived in and evaluated in provided points.
	 */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** 
	 * Returns the IVector containing the values of shape function evalueted in provided points.
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @param lb The shift parameter.
	 * @return The IVector containing the values of shape function evaluated in provided points.
	 */
	public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {
		return getShapeFunction(g, cN);
	}

	/** 
	 * Returns the IMatrix containing the values of shape function derived and evalueted in provided points.
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @param lb The shift parameter.
	 * @return The IMatrix containing the values of shape function derived in and evaluated in provided points.
	 */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN, double[] lb) {
		return getDerivedShapeFunction(g, cN);
	}

	/** 
	 * Returns the IMatrix containing the values of shape function derived twice and evalueted in provided points.
	 * @param g The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return The IMatrix containing the values of shape function derived twice in and evaluated in provided points.
	 */
	public abstract IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN);

	/** 
	 * Return the IMatrix containing nodal coordinates of this shape in natural system.
	 * @return The IMatrix with nodal coordinates of this shape in natural system.
	 */
	public abstract IMatrix getNaturalNodalCoords();

	/** 
	 * Returns the type of this Shape function.
	 * @return The type of this shape function.
	 */
	public abstract String getType();

	/**
	 * Returns the number of points in one direction to exact integration of this shape function times itself.
	 * @return The number of points to exact integration
	 */
	public abstract int getIntegrationOrder();

	/** 
	 * Returns the integration order to exact integration of the derived of this shape function times itself.
	 * @return An array of 3 positions with the integration orders.
	 */
	public abstract int[] getDerivedIntegrationOrder();

	/**
	 * Returns the number of nodes of this shape.
	 * @return The number of nodes of this shape.
	 */
	public abstract int getNumberOfNodes();

	/**
	 * Returns the lines that describes this shape.
	 * @param incidence The element nodes
	 * @return The lines that describes this shape.
	 */
	public abstract ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence);

	/**
	 * Returns the areas that describes this shape.
	 * @param incidence The element nodes
	 * @return The areas that describes this shape.
	 */
	public abstract ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence);

	/** 
	 * Returns the volumes that describes this shape.
	 * @param incidence The element nodes
	 * @return The volumes that describes this shape.
	 */
	public abstract ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence);

	/** 
	 * Returns the shape that describes the volume geometry of this shape.
	 * @return The volume shape of this shape.
	 */
	public abstract Shape getVolumeShape();

	/** 
	 * Returns the shape that describes the area geometry of this shape.
	 * @return The area shape of this shape.
	 */
	public abstract Shape getAreaShape();

	/** 
	 * Returns the shape that describes the line geometry of this shape.
	 * @return The line shape of this shape.
	 */
	public abstract Shape getLineShape();

	/** 
	 * Checks if an given analysisModel is combinable with this Shape.
	 * @param a The element model to be checked.
	 * @return Returns true if the analysis model is combinable with this Shape.
	 */
	public abstract boolean isCombinable(Element a);

	/**
	 * Generates a list of the shapes that combine with a given analysis model.
	 * @param elm The given analysis model
	 * @return An array with the shapes that combine with the given analysis model
	 */
	public static ArrayList<Shape> getCombinables(Element elm) {
		ArrayList<Shape> shapeList  = new ArrayList<Shape>();
		ArrayList<Shape> all =  Shape.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			Shape s = all.get(i);
			if (s.isCombinable(elm)) {
				shapeList.add(s);
			}
		}
		return shapeList;
	}

	/**
	 * Returns a list with all instanciable shapes.
	 * @return A list with all instanciable shapes.
	 */
	public static ArrayList<Shape> getInstanciables() {
		ArrayList<Shape> is = new ArrayList<Shape>();
		is.add(new BFS());
		is.add(new CKZ());
		is.add(new Cowper());
		is.add(new H20());
		is.add(new H8());
		is.add(new HermiteL2());
		is.add(new L2());
		is.add(new L3());
		is.add(new L4());
		is.add(new LinearCubic1DCart());
		is.add(new MZC());
		is.add(new Q4());
		is.add(new Q8());
		is.add(new Q8QP1());
		is.add(new Q8QP2());
		is.add(new Q8QPC());
		is.add(new Q9());
		is.add(new Q9H());
		is.add(new RMCIQ4());
		is.add(new RMCIQ8());
		is.add(new RMCIQ9());
		is.add(new RMCIT6());
		is.add(new T10());
		is.add(new T3());
		is.add(new T6());
		is.add(new T6QP());
		is.add(new Tetra10());
		is.add(new Tetra4());
		is.add(new EnrichedShape());
		return is;
	}

	/**
	 * Creates a instance of Shape according with its label.
	 * @param s The string label of the Shape to be created
	 * @return A instance of Shape according with its label
	 */
	public static Shape createInstance(String s) {
		ArrayList<Shape> all = Shape.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			Shape sh = all.get(i);
			if (sh.getType().equals(s.trim())) {
				return sh;
			}
		}
		return null;
	}

	/**
	 * Returns the element instance associated with this shape.
	 * @return The element instance associated with this shape
	 */
	public  abstract Element getElement();

	/** 
	 * Returns the IVector containing the values of shape function evaluated in provided points (calculated in global coordinates - for gfem shape function).
	 * @param naturalCoords The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param natCoordsInGlobCoords The naturalCoords mapped in global coords.
	 * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates in cartesian system.
	 * @param incidence The ArrayList containing elements' nodes.
	 * @return The IVector containing the values of shape function evaluated in provided points.
	 */
	public IVector getShapeFunction(double[] naturalCoords,
			IVector natCoordsInGlobCoords, IMatrix cartesianNodalCoordsMatrix,
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	/** 
	 * Returns the IVector containing the values of shape function evaluated in provided points (calculated in global coordinates - for gfem shape function).
	 * @param naturalCoords The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates in cartesian system.
	 * @param incidence The ArrayList containing elements' nodes.
	 * @return The IVector containing the values of shape function evaluated in provided points.
	 */
	public IVector getShapeFunction(double[] naturalCoords,
			IMatrix cartesianNodalCoordsMatrix, ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	/** 
	 * Sets the PU shape (for GFem model).
	 * @param oldShape The PU shape to be set.
	 */
	public void setOriginalShape(Shape oldShape) {
		// TODO Auto-generated method stub
		
	}
	
	/** 
	 * Returns the OriginalShape (PU shape from original FEM shape).
	 * @return The OriginalShape (PU shape from original FEM shape).
	 */
	public Shape getOriginalShape() {
		return null;
	}

	/** 
	 * Returns the IMatrix containing the values of shape function derived and evaluated in provided points (calculated in global coordinates - for gfem derived shape function).
	 * @param naturalCoords The array containing the natural coordinates in which the shape function will be evaluated.
	 * @param natCoordsInGlobCoords The naturalCoords mapped in global coords.
	 * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates in Cartesian system.
	 * @param incidence The ArrayList containing elements' nodes.
	 * @return The IMatrix containing the values of shape function derived in and evaluated in provided points.
	 */
	public IMatrix getDerivedShapeFunction(double[] naturalCoords, IVector natCoordsInGlobCoords,
			IMatrix cartesianNodalCoordsMatrix, ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** Get the subelements for singular integration (Used for BEM).
	 * @param n The collocation point.
	 * @param e The original element/cell.
	 * @return An array with the subelements. */	
	public ArrayList<BemAuxiliarySubElement> getSubElements(Node n, Element e) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	
	/** Get the values of the S shape functions for given intrinsic coordinates (Used for BEM).
	 * @param rIntrCoords The given intrinsic coordinates.
	 * @return The S shape functions values. */
	public IVector getSInterpolation(double[] rIntrCoords) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	
	/** Get the element/cell's outer boundaries for singular integration (Used for BEM).
	 * @param n The collocation point.
	 * @param e The original element/cell.
	 * @return An array with the element/cell's outer boundaries. */
	public ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(Node n, Element e) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
}
