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

package br.ufmg.dees.insane.parser.parserValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IValue;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * The class parser element values from information of an element to an array of double
 * that was obtained from a mapping based on a shape function.
 * @author Samuel Silva Penna & Roque Pitangueira
 * @since October 2007
 *
 */
public abstract class ParserElementValue {

	private Element element;
	private Shape geometricShape;
	private String elementValues;
	private ArrayList<ElementLoad> elementLoadList;

	/**
	 * The Constructor method for this class.
	 * @param element The element
	 * @param elementLoadList The list of element loads
	 */
	public ParserElementValue(Element element, ArrayList<ElementLoad> elementLoadList) {
		this.element = element;
		this.elementLoadList = elementLoadList;
	}

	/**
	 * The Constructor method for this class.
	 */
	public ParserElementValue() {

	}

	/**
	 * The method return an array of values that can be computed to an element line, area or volume values.
	 * @param shape The shape used to mapping the values.
	 * @param values An vector of known values obtained from the element.
	 * @return the mapped values
	 */
	protected abstract ArrayList<Double> getValues(Shape shape, IVector values);

	/**
	 * The call the method getValue() to compute values of each element.
	 * @return an array of IValues. 
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<IValue> computeValues() {
		//ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) element.getElementValues().get(elementValues);
		//System.out.println(elementLoadList);
		ArrayList<ElementLoad> dualVariables = elementLoadList;
		StringPointValues doflabels = (StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS);
		ArrayList<IValue> values = new ArrayList<IValue>();
		Iterator<ElementLoad> it = dualVariables.iterator();
		while (it.hasNext()) {
			ElementLoad elmLoad = it.next();
			geometricShape = elmLoad.getShape();
			ArrayList<PointLoad> pointLoads = elmLoad.getPointLoadsList();
			ArrayList<IPoint3d> coords = computeCoords(geometricShape, pointLoads);
			HashMap<String, IVector> validValues = getValidValues(elmLoad, doflabels);
			String[] keys = getKeys(validValues.keySet());
			for (int i = 0; i < validValues.size(); i++) {
				values.add(new IValue(keys[i], coords, getValues(geometricShape, validValues.get(keys[i]))));
			}
		}
		return values;
	}

	/**
	 * Return the keys in a array of Strings.
	 * @param keys The keys in a set.
	 * @return the key in a array.
	 */
	private String[] getKeys(Set<String> keys) {
		String[] result = new String[keys.size()];
		for (int i = 0; i < keys.size(); i++) {
			result[i] = (String) keys.toArray()[i];
		}
		return result;
	}

	/**
	 * The method compute a value from the shape.
	 * @param shape The shape function. 
	 * @param values The values.
	 * @param natCoords The natural coordinates.
	 * @return Return a value.
	 */
	protected double computeValue(Shape shape, IVector values, double[] natCoords) {
		IVector n = shape.getShapeFunction(natCoords, null);
		return n.dot(values);
	}

	/**
	 * The method used to get values from a list of points.
	 * @param points The list of points.
	 * @param i An specified load. 
	 * @return a vector containing all values.  
	 */
	private IVector getValue(ArrayList<PointLoad> points, int i) {
		IVector result = new IVector(points.size());
		for (int j = 0; j < points.size(); j++) {
			result.setElement(j, points.get(j).getLoad(i));
		}
		return result;
	}

	/**
	 * The method return valid values. A valid value is a value greater than the tolerance. 
	 * @param elmLoad The element load data that will be checked.
	 * @param keys The keys
	 * @return Returns a map containing a key (ex: the label of the load) and a vector of values (ex: loads). 
	 */
	private HashMap<String, IVector> getValidValues(ElementLoad elmLoad, StringPointValues keys) {
		double tol = 0.000000000000001;
		IVector values = new IVector(elmLoad.getPointLoadsList().size());
		HashMap<String, IVector> result = new HashMap<String, IVector>();
		for (int k = 0; k < keys.getSize(); k++) {
			String key = keys.getStringPointValue(k);
			ArrayList<PointLoad> points = elmLoad.getPointLoadsList();
			for (int j = 0; j < points.size(); j++) {
				PointLoad point = points.get(j);
				if (Math.abs(point.getLoad(k)) > tol) {
					values = getValue(points, k);
					result.put(key, values);
					break;
				}
			}
		}
		return result;
	}

	/**
	 * The method compute a set of points. The points are mapped using a shape function and the number of point loads. 
	 * @param shape The shape function used in mapping operation
	 * @param pointLoads The list of point loads.
	 * @return The mapped points
	 */
	public ArrayList<IPoint3d> computeCoords(Shape shape, ArrayList<PointLoad> pointLoads) {
		ArrayList<IPoint3d> coords = new ArrayList<IPoint3d>();
		IVector x = new IVector(pointLoads.size());
		IVector y = new IVector(pointLoads.size());
		IVector z = new IVector(pointLoads.size());
		for (int i = 0; i < pointLoads.size(); i++) {
			IPoint3d aux = pointLoads.get(i).getCoord();
			x.setElement(i, aux.getX());
			y.setElement(i, aux.getY());
			z.setElement(i, aux.getZ());
		}
		ArrayList<Double> coordX = getValues(shape, x);
		ArrayList<Double> coordY = getValues(shape, y);
		ArrayList<Double> coordZ = getValues(shape, z);
		for (int i = 0; i < coordX.size(); i++) {
			IPoint3d p = element.toGlobal(new IPoint3d(coordX.get(i), coordY.get(i), coordZ.get(i)));
			coords.add(p);
		}
		return coords;
	}

	/**The method return the getElement.
	 * @return the element
	 */
	public Element getElement() {
		return element;
	}

	/**The method sets the Element.
	 * @param element the element to set
	 */
	public void setElement(Element element) {
		this.element = element;
	}

	/**The method return the getGeometricShape.
	 * @return the geometricShape
	 */
	public Shape getGeometricShape() {
		return geometricShape;
	}

	/**The method sets the Shape.
	 * @param geometricShape the geometricShape to set
	 */
	public void setGeometricShape(Shape geometricShape) {
		this.geometricShape = geometricShape;
	}

	/**The method return the getElementValues.
	 * @return the elementValues
	 */
	public String getElementValues() {
		return elementValues;
	}

	/**The method sets the String.
	 * @param elementValues the elementValues to set
	 */
	public void setElementValues(String elementValues) {
		this.elementValues = elementValues;
	}

	/**The method return the getElementLoadList.
	 * @return the elementLoadList
	 */
	public ArrayList<ElementLoad> getElementLoadList() {
		return elementLoadList;
	}

	/**The method sets the ArrayList.
	 * @param elementLoadList the elementLoadList to set
	 */
	public void setElementLoadList(ArrayList<ElementLoad> elementLoadList) {
		this.elementLoadList = elementLoadList;
	}

}
