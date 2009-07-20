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
import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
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
		this.setDegeneration(new PrescribedDegeneration());
	}
	
	/**
	 * The Constructor method for this class.
	 * @param b the base
	 * @param h the height
	 */
	public RectangularCrossSectionGeometricModel(double b, double h) {
		this.setDegeneration(new PrescribedDegeneration());
		this.b = b;
		this.h = h;
		super.setDataStructure(new HalfEdgeDataStructure());
		super.setMaterialsList(new ArrayList<Material>());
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
	public PrescribedDegeneration calculateProperties() {
		
		((PrescribedDegeneration) this.getDegeneration()).setArea(b * h);
		
		double icx = (1.0 / 12.0) * b * Math.pow(h, 3);
		double icy = (1.0 / 12.0) * Math.pow(b, 3) * h;
		
		((PrescribedDegeneration) this.getDegeneration()).setIx(icx);
		((PrescribedDegeneration) this.getDegeneration()).setIy(icy);
		((PrescribedDegeneration) this.getDegeneration()).setIz(icx + icy);
		((PrescribedDegeneration) this.getDegeneration()).setFormFactorY(6.0 / 5.0);
		
		this.getMap().put("Ix", (icx * 4));
		this.getMap().put("Iy", (icy * 4));
		this.getMap().put("Iz", ((icx + icy) * 4));
		this.setCentroid(new IPoint3d(b / 2, h / 2, 0.0));
		return ((PrescribedDegeneration) this.getDegeneration());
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
