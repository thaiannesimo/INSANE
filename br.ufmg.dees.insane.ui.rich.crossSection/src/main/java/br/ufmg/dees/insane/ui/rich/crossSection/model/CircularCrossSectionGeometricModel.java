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

import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Débora Cordeiro
 *
 */
public class CircularCrossSectionGeometricModel extends CrossSectionGeometricModel {
    
	private IPoint3d P;
	private double R;
	
	public CircularCrossSectionGeometricModel() {
		
	}
	
	public CircularCrossSectionGeometricModel(IPoint3d P, double R) {
		this.P = P;
		this.R = R;
		computePoints();
	}
	
	public void computePoints() {
		
		for (double A = 0; A < 2 * Math.PI; A += 2 * Math.PI /100 ) {
		
			double x = R * Math.cos(A) + P.getX();
			double y = R * Math.sin(A) + P.getY();
			
			IPoint3d point = new IPoint3d();
			
			point.setX(x);
			point.setY(y);
			point.setZ(0.0);
			this.getPointList().add(point);	
			
		}
	}

	/**
	 * @return the p
	 */
	public IPoint3d getP() {
		return P;
	}

	/**
	 * @param p the p to set
	 */
	public void setP(IPoint3d p) {
		P = p;
	}

	/**
	 * @return the r
	 */
	public double getR() {
		return R;
	}

	/**
	 * @param r the r to set
	 */
	public void setR(double r) {
		R = r;
	}

	@Override
	public PrescribedDegeneration calculateProperties() {
		// TODO Auto-generated method stub
		return null;
	}
}
