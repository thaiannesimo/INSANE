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
package br.ufmg.dees.insane.ui.rich.postpJOGL;

import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;


/**
 * 
 * 
 * @author Debora Coelho Cordeiro &  Samuel Silva Penna
 * @since march 2010
 */
public final class DegenerationPostP {

	private ArrayList<MaterialPoint> materialPoints;
	
	private double vy;
	private double vz;
	private double t;
	private double n;
	private double my;
	private double mz;
	
	/**
	 * @param materialPoints
	 * @param vy
	 * @param vz
	 * @param t
	 * @param n
	 * @param my
	 * @param mz
	 */
	public DegenerationPostP(ArrayList<MaterialPoint> materialPoints, double vy, double vz, double t, double n, double my, double mz) {
		this.materialPoints = materialPoints;
		this.vy = vy;
		this.vz = vz;
		this.t = t;
		this.n = n;
		this.my = my;
		this.mz = mz;
	}
	
	/**
	 * 
	 * @param p the material point
	 */
	public void calculeTensions(MaterialPoint p) {
		
		double x = p.getPoint().getX();
		double y = p.getPoint().getY();
		double z = p.getPoint().getZ();
				
		//Shear Tension - Sigma x
		
		//Normal Tension - Tal xy
		
		
		
	}
	


	/**
	 * @return the vy
	 */
	public double getVy() {
		return vy;
	}

	/**
	 * @param vy the vy to set
	 */
	public void setVy(double vy) {
		this.vy = vy;
	}

	/**
	 * @return the vz
	 */
	public double getVz() {
		return vz;
	}

	/**
	 * @param vz the vz to set
	 */
	public void setVz(double vz) {
		this.vz = vz;
	}

	/**
	 * @return the t
	 */
	public double getT() {
		return t;
	}

	/**
	 * @param t the t to set
	 */
	public void setT(double t) {
		this.t = t;
	}

	/**
	 * @return the n
	 */
	public double getN() {
		return n;
	}

	/**
	 * @param n the n to set
	 */
	public void setN(double n) {
		this.n = n;
	}

	/**
	 * @return the my
	 */
	public double getMy() {
		return my;
	}

	/**
	 * @param my the my to set
	 */
	public void setMy(double my) {
		this.my = my;
	}

	/**
	 * @return the mz
	 */
	public double getMz() {
		return mz;
	}

	/**
	 * @param mz the mz to set
	 */
	public void setMz(double mz) {
		this.mz = mz;
	}

	/**
	 * @param materialPoints the materialPoints to set
	 */
	public void setMaterialPoints(ArrayList<MaterialPoint> materialPoints) {
		this.materialPoints = materialPoints;
	}

	/**
	 * @return the materialPoints
	 */
	public ArrayList<MaterialPoint> getMaterialPoints() {
		return materialPoints;
	}
	
	
	
	

} // end of this class
