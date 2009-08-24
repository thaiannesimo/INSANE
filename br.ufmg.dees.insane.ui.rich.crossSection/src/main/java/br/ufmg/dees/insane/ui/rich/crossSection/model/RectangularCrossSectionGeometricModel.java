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
package br.ufmg.dees.insane.ui.rich.crossSection.model;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The geometric model for the Rectangular Cross Section. 
 * @author Débora Cordeiro
 * @since 2008
 */
public class RectangularCrossSectionGeometricModel extends CrossSectionGeometricModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	//height
	private double h; 
	//base
	private double b; 
		
	/**
	 * The Constructor method for this class.
	 */
	public RectangularCrossSectionGeometricModel() {
	
	}
	
	/**
	 * The Constructor method for this class.
	 * @param b the base
	 * @param h the height
	 */
	public RectangularCrossSectionGeometricModel(double b, double h) {
		
		this.b = b;
		this.h = h;
		super.setDataStructure(new HalfEdgeDataStructure());
		
		computePoints();
	}
	
	/**
	 *this method computes the point and sets the data structure.
	 */
	public void computePoints() {
		
		// Generates the points
		IPoint3d p0 = new IPoint3d(-b / 2, -h / 2, 0);
		IPoint3d p1 = new IPoint3d(b / 2, -h / 2, 0);
		IPoint3d p2 = new IPoint3d(b / 2, h / 2, 0);
		IPoint3d p3 = new IPoint3d(-b / 2, h / 2, 0);
				
		EulerOperatorMV mv = new EulerOperatorMV(this.getDataStructure());
		mv.addVertex(p0);
		mv.addVertex(p1);
		mv.addVertex(p2);
		mv.addVertex(p3);

		this.createEdges();
		this.createsFace();
	}
	
	/**
	 * This method calculates the cross section properties.
	 * @return ((PrescribedDegeneration) this.getDegeneration())
	 */
	public HashMap<String, Double> calculateProperties() {
			
		double icx = (1.0 / 12.0) * b * Math.pow(h, 3);
		double icy = (1.0 / 12.0) * Math.pow(b, 3) * h;
				
		HashMap<String, Double> map = new HashMap<String, Double>();
		
		map.put("AREA", Math.abs(b * h));
		map.put("Icx", Math.abs(icx));
		map.put("Icy", Math.abs(icy));
		map.put("Icz", Math.abs(icx + icy));		
		
		map.put("Ix", icx);
		map.put("Iy", icy);
		map.put("Iz", (icx + icy));
		
		map.put("FormFactorY", 6.0 / 5.0);
		
		this.setCentroid(new IPoint3d(b / 2, h / 2, 0.0));
		
		return map;
	}

	/**
	 * @return the h
	 */
	public double getH() {
		return h;
	}

	/**
	 * @param h the h to set
	 */
	public void setH(double h) {
		this.h = h;
	}

	/**
	 * @return the b
	 */
	public double getB() {
		return b;
	}

	/**
	 * @param b the b to set
	 */
	public void setB(double b) {
		this.b = b;
	}

	
}
