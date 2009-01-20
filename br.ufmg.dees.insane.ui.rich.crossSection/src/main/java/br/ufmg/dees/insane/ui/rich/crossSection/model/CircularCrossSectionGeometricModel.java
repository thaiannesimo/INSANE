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

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Débora Cordeiro
 */
public class CircularCrossSectionGeometricModel extends CrossSectionGeometricModel {
    
	private IPoint3d p;
	private double r;
		
	/**
	 * The Constructor method for this class.
	 */
	public CircularCrossSectionGeometricModel() {
		this.setDegeneration(new PrescribedDegeneration());
	}
	
	/**
	 * The Constructor method for this class.
	 * @param p the central point
	 * @param r the ray
	 */
	public CircularCrossSectionGeometricModel(IPoint3d p, double r) {
		this.setDegeneration(new PrescribedDegeneration());
		this.p = p;
		this.r = r;
		computePoints();
	}
	
	/**
	 * This method creates the Circle's {@link HalfEdgeDataStructure}.
	 */
	public void computePoints() {
		
//		for (double a = 0; a < 2 * Math.PI; a += 2 * Math.PI / 100) {
//		
//			double x = r * Math.cos(a) + p.getX();
//			double y = r * Math.sin(a) + p.getY();
//			
//			IPoint3d point = new IPoint3d();
//			
//			point.setX(x);
//			point.setY(y);
//			point.setZ(0.0);
//			this.getAuxPointsList().add(point);	
//		}
		
		EulerOperatorMV opMV = new EulerOperatorMV(this.getDataStructure());
		IPoint3d start = new IPoint3d(p.getX() - r, p.getY(), p.getZ());
		opMV.addVertex(p);
		opMV.addVertex(start);
		
		Circle curve = new Circle(p, start);
		Vertex vertex = this.getDataStructure().getVerticesList().getLast();
		
		EulerOperatorME opME = new EulerOperatorME(this.getDataStructure());
		opME.addEdge(vertex, vertex, curve);
		
		EulerOperatorMF opMF = new EulerOperatorMF(this.getDataStructure());
		opMF.addCircularFace(this.getDataStructure().getEdges(vertex).get(0));
		
	}

	/**
	 * @return the p
	 */
	public IPoint3d getP() {
		return p;
	}

	/**
	 * @param p the p to set
	 */
	public void setP(IPoint3d p) {
		this.p = p;
	}

	/**
	 * @return the r
	 */
	public double getR() {
		return r;
	}

	/**
	 * @param r the r to set
	 */
	public void setR(double r) {
		this.r = r;
	}

	@Override
	public PrescribedDegeneration calculateProperties() {
		
		((PrescribedDegeneration) this.getDegeneration()).setArea(Math.PI * r * r);
		
		double i = 1.0 / 4.0 * Math.PI * r * r;
						
		((PrescribedDegeneration) this.getDegeneration()).setIx(i);
		((PrescribedDegeneration) this.getDegeneration()).setIy(i);
		((PrescribedDegeneration) this.getDegeneration()).setIz(2.0 * i);
		((PrescribedDegeneration) this.getDegeneration()).setFormFactorY(0.0);
		
		return (PrescribedDegeneration) this.getDegeneration();	
	
		}

}
