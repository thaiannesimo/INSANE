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

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.shape.NCSTriangular;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IValue;
import br.ufmg.dees.insane.util.IVector;

/**
 * The class parser area element values from information of an element to an array of double
 * that was obtained from a mapping based on a shape function.
 * @author Samuel Silva Penna & Roque Pitangueira
 * @since October 2007
 *
 */
public class ParserElementPontualValue extends ParserElementValue {

	private ArrayList<PointLoad> elementLoadList;

	/**
	 * The Constructor method for this class.
	 * @param elementLoadList The list of element loads.
	 */
	public ParserElementPontualValue(ArrayList<PointLoad> elementLoadList) {
		this.elementLoadList = elementLoadList;
		this.setElementValues(Element.POINT_DUAL_VARIABLE);
	}

	/**
	 * The call the method getValue() to compute values of each element.
	 * @return an array of IValues. 
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<IValue> computeValues() {
		ArrayList<IValue> values = new ArrayList<IValue>();
		for (int l = 0; l < elementLoadList.size(); l++) {
			PointLoad pointload = elementLoadList.get(l);
			for (int k = 0; k < pointload.getSize(); k++) {
				IPoint3d p = pointload.getCoord();
				p = transformToGlobal(p);
				double v = pointload.getLoad(k);
				if (isValid(v)) {
					IValue value = new IValue.PontualValue(this.getDoflabels().getStringPointValue(k), p, v);
					values.add(value);
				}

			}
		}

		//		ArrayList<PointLoad> dualVariables = elementLoadList;
		//		ArrayList<IValue> values = new ArrayList<IValue>();
		//		Iterator<PointLoad> it = dualVariables.iterator();
		//		while (it.hasNext()) {
		//			PointLoad elmLoad = it.next();
		//			//geometricShape = elmLoad.getShape();
		//			ArrayList<PointLoad> pointLoads = elmLoad.getPointLoadsList();
		//			ArrayList<IPoint3d> coords = computeCoords(null, pointLoads);
		//			HashMap<String, IVector> validValues = getValidValues(elmLoad, doflabels);
		//			String[] keys = getKeys(validValues.keySet());
		//			for (int i = 0; i < validValues.size(); i++) {
		//				values.add(new IValue(keys[i], coords, getValues(null, validValues.get(keys[i]))));
		//			}
		//		}
		return values;
	}

	/**
	 * The method return valid values. A valid value is a value greater than the tolerance. 
	 * @param v the value to be checked.
	 * @return true or false
	 */
	private boolean isValid(double v) {
		double tol = 0.000000000000001;
		if (Math.abs(v) > tol) {
			return true;
		} 
		return false;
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
			IPoint3d p = transformToGlobal(new IPoint3d(coordX.get(i), coordY.get(i), coordZ.get(i)));
			coords.add(p);
		}
		return coords;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Double> getValues(Shape shape, IVector values) {
		ArrayList<Double> result = new ArrayList<Double>();
		if (shape instanceof NCSTriangular) {
			double delta1 = 0.1;
			double delta2 = 0.1;
			double qsi = 1.0;
			double eta = 0.0;
			while (qsi > 0) {
				while (eta < 1 - qsi) {
					double[] nC = { qsi, eta };
					result.add(computeValue(shape, values, nC));
					eta += delta2;
				}
				qsi -= delta1;
				eta = 0;
			}
		} else {
			double delta1 = 0.2;
			double delta2 = 0.2;
			double qsi = -1.0;
			double eta = -1.0;
			for (int i = 0; i < 11; i++) {
				for (int j = 0; j < 11; j++) {
					double[] nC = { qsi, eta };
					result.add(computeValue(shape, values, nC));
					eta += delta2;
				}
				qsi += delta1;
				eta = -1.0;
			}
		}
		return result;
	}
}
