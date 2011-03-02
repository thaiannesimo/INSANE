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
package br.ufmg.dees.insane.ui.rich.postp;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * 
 * 
 * @author Debora Coelho Cordeiro & Samuel Silva Penna
 * @since march 2010
 */
public final class DegenerationPostP {

	private IPoint3d centroid = new IPoint3d(0.0, 0.0, 0.0);
	private HalfEdgeDataStructure dataStructure;

	private double n;
	private double vy;
	private double vz;
	private double t;
	private double my;
	private double mz;

	private double a;
	private double ix;
	private double iy;
	private double iz;
	private double iyz;

	/**
	 * @param n n
	 * @param vy vy
	 * @param vz vz
	 * @param t t
	 * @param my my
	 * @param mz mz
	 */
	public DegenerationPostP(double n, double vy, double vz, double t, double my, double mz) {
		this.n = n;
		this.vy = vy;
		this.vz = vz;
		this.t = t;
		this.my = my;
		this.mz = mz;
	}

	/**
	 * calculate stress.
	 */
	public void calculeStress() {
		for (int i = 0; i < this.getDataStructure().getVerticesList().size(); i++) {
			this.stressAtPoint(this.getDataStructure().getVerticesList().get(i));
		}
	}

	/**
	 * @param v vertex.
	 */
	public void stressAtPoint(Vertex v) {

		double x = v.getCoords().getX();
		double y = v.getCoords().getY();
//		double z = v.getCoords().getZ();
//
//		double talXY = 0.0;
		double sigmalX = 0.0;

		// Shear Tension - Sigma x

		// Normal Tension - Tal xy
		// t
		// talXY += t / ix * (x - centroid.getX());

		// vx
		// talXY += vz;

		// vx
		// talXY += vy;

		// n
		sigmalX += n / a;

		// mz
		sigmalX += (mz * iy + mz * iyz) / (iy * iz - iyz * iyz) * (y - centroid.getY());

		// my
		sigmalX += (my * iz + mz * iyz) / (iy * iz - iyz * iyz) * (x - centroid.getX());

		v.setValue("SIGMAX", sigmalX);
		ix = 0.0;
		ix += 0.0;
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
	 * @return the centroid
	 */
	public IPoint3d getCentroid() {
		return centroid;
	}

	/**
	 * @param centroid the centroid to set
	 */
	public void setCentroid(IPoint3d centroid) {
		this.centroid = centroid;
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
		this.a = (Double) dataStructure.getVerticesList().get(0).getValue("AREA");
		this.ix = (Double) dataStructure.getVerticesList().get(0).getValue("INERTIA_X");
		this.iy = (Double) dataStructure.getVerticesList().get(0).getValue("INERTIA_y");
		this.iz = (Double) dataStructure.getVerticesList().get(0).getValue("INERTIA_Z");
		this.iyz = (Double) dataStructure.getVerticesList().get(0).getValue("PRODUCT_OF_INERTIA_YZ");
		this.centroid = (IPoint3d) dataStructure.getVerticesList().get(0).getValue("Centroid");

	}

} // end of this class
