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
	private HalfEdgeDataStructure dataStructure;
	
	private double v;
	private double t;
	private double n;
	private double m;
	
		
	/**
	 * The constructor.
	 * @param materialPoints the mat points
	 * @param dataStructure the data structure
	 * @param v the effort
	 * @param t the effort
	 * @param n the effort
	 * @param m the effort
	 * 
	 */
	public DegenerationPostP(ArrayList<MaterialPoint> materialPoints, HalfEdgeDataStructure dataStructure, double v, double t, double n, double m) {
		this.materialPoints = materialPoints;
		this.dataStructure = dataStructure;
		this.v = v;
		this.t = t;
		this.n = n;
		this.m = m;
	}
	
	
	
	
	/**
	 * @return the materialPoints
	 */
	public ArrayList<MaterialPoint> getMaterialPoints() {
		return materialPoints;
	}
	/**
	 * @param materialPoints the materialPoints to set
	 */
	public void setMaterialPoints(ArrayList<MaterialPoint> materialPoints) {
		this.materialPoints = materialPoints;
	}
	/**
	 * @return the dataStructure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}
	/**
	 * @param dataStructure the dataStructure to set
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}
	/**
	 * @return the v
	 */
	public double getV() {
		return v;
	}
	/**
	 * @param v the v to set
	 */
	public void setV(double v) {
		this.v = v;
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
	 * @return the m
	 */
	public double getM() {
		return m;
	}
	/**
	 * @param m the m to set
	 */
	public void setM(double m) {
		this.m = m;
	}
	
	

} // end of this class
