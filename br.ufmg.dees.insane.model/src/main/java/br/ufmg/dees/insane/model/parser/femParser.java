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
package br.ufmg.dees.insane.model.parser;

import java.awt.Polygon;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.integral_J.J_integralPath;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

//import br.ufmg.dees.insane.assembler.Assembler;

/**
 * A class representing a fem parser for LEFM crack propagation process.
 * @author Mohammad Malekan, Samuel Penna, Felicio Barros, Roque Pitangueira
 * @since June 2016
 */
public class femParser {
	
	private FemModel model;
	private ComputationalGeometry geometry;
	private J_integralPath crackTipPoint;
	private J_integralPath pathRadius;
	private Polygon outerPoly;
	
//	private Assembler assembler;
//	
//	
//	/** {@inheritDoc} */
//	public Assembler getAssembler() {
//		return this.assembler;
//	}
//
//	/** {@inheritDoc} */
//	public void setAssembler(Assembler asb) {
//		this.assembler = asb;
//		asb.init();
//	}
	
	public ArrayList<Double> getOuterSquare() {
		ArrayList<Double> listOfElement = new ArrayList<Double>();
		
		double radius = pathRadius.getpPathRadius();
		double[] theta0 = {45, 135, 225, 315};
		
		int xp[] = null;
		int yp[] = null;
		for (int i = 0; i < theta0.length; i++) {
			double x = radius * Math.cos(theta0[i]);
			xp[i] = (int) x;
			double y = radius * Math.sin(theta0[i]);
			yp[i] = (int) y;
		}
		
		outerPoly = new Polygon(xp, yp, xp.length);
		
		return listOfElement;
	}
	
	
	public ArrayList<Element> getElementsOverPath() {
		ArrayList<Element> listOfElement = new ArrayList<Element>();
		ListIterator<Element> elements = this.model.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			double[] xp = null;
			double[] yp = null;
			for (int i = 0; i < element.getIncidence().size(); i++) {
				xp[i] = element.getIncidence().get(i).getX();
				yp[i] = element.getIncidence().get(i).getY();
			}
			
			if (geometry.pointInPolygon(xp, yp, crackTipPoint.getCrackTipPoint().get(0), crackTipPoint.getCrackTipPoint().get(1))) {
			}
		}
		
		return listOfElement;
	}
	
	
	
	/**
	 * @param coordinates coordinates.
	 * @return list.
	 */
	public ArrayList<Double> geometricProperties(IVector coordinates) {

		double r;
		double theta;

		double a = coordinates.getElement(0);
		double b = coordinates.getElement(1);

		double lx, ly;

		double x0 = crackTipPoint.getCrackTipPoint().get(0);
		double y0 = crackTipPoint.getCrackTipPoint().get(1);

		lx = a - x0;
		ly = b - y0;

		// if (Math.abs(Math.abs(lx) - Math.abs(ly)) < 1E-10) {
		// if (ly >= 0) {
		// lx = Math.abs(lx);
		// } else {
		// lx = -Math.abs(lx);
		// }
		// //ly = lx;
		// }

		double temp = Math.pow(lx, 2) + Math.pow(ly, 2);
		r = Math.sqrt(temp);

		if (r == 0) {
			theta = 0;
		} else {
			lx = lx / r;
			ly = ly / r;

			theta = Math.acos(lx);

			if (lx > 0) {
				if (ly * lx < 0) {
					theta = 2 * Math.PI - theta; // quarto quadrante
				}
			} else if (lx < 0) {
				if (ly * lx > 0) {
					theta = 2 * Math.PI - theta; // terceiro quadrante
				}
			} else if (lx == 0) {
				if (ly < 0) {
					theta = 3 * Math.PI / 2; // terceiro quadrante
				}
			}
		}

		// storing r and theta at ArrayList
		ArrayList<Double> geoProp = new ArrayList<Double>();
		geoProp.add(r);
		geoProp.add(theta);

		return geoProp;
	}
}
