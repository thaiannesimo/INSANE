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
 * @since 2008
 */
public class LCrossSectionGeometricModel extends CrossSectionGeometricModel {
	//web thickness	
	private double wThic;
	//flange thickness
	private double fThic;
	//web length
	private double wLen;
	//flange length
	private double fLen;

	public LCrossSectionGeometricModel() {
		this.setDegeneration(new PrescribedDegeneration());
	}

	/**
	 * 
	 * @param wThic
	 * @param fThic
	 * @param wLen
	 * @param fLen
	 */
	public LCrossSectionGeometricModel(double wThic, double fThic, double wLen, double fLen) {
		this.setDegeneration(new PrescribedDegeneration());
		this.wThic = wThic;
		this.fThic = fThic;
		this.wLen = wLen;
		this.fLen = fLen;

		computePoints();
	}

	/**
	 * 
	 */
	public void computePoints() {

		// Generates the points
		IPoint3d p0 = new IPoint3d(-fLen / 2, wLen / 2 + fThic / 2, 0);
		IPoint3d p1 = new IPoint3d(-fLen / 2, -(wLen / 2) - fThic + fThic / 2, 0);
		IPoint3d p2 = new IPoint3d(fLen / 2, -(wLen / 2) - fThic + fThic / 2, 0);
		IPoint3d p3 = new IPoint3d(fLen / 2, -wLen / 2 + fThic / 2, 0);
		IPoint3d p4 = new IPoint3d(-(fLen / 2) + wThic, -wLen / 2 + fThic / 2, 0);
		IPoint3d p5 = new IPoint3d(-(fLen / 2) + wThic, wLen / 2 + fThic / 2, 0);

		//Adds points to list
		this.getPointList().add(p0);
		this.getPointList().add(p1);
		this.getPointList().add(p2);
		this.getPointList().add(p3);
		this.getPointList().add(p4);
		this.getPointList().add(p5);

	}

	public PrescribedDegeneration calculateProperties() {
		//conferir!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
		
		//iz
		double a = (fLen * fThic) + (wLen * wThic);
		double yC = ((0.5 * fLen * fThic * fThic) + (wThic * wLen * (0.5 * wLen + fThic))) / a;

		double i1z = fLen * Math.pow(fThic, 3) / 12.0;
		double d1 = (yC - 0.5 * fThic);
		double I1z = i1z + a * d1 * d1;

		double i2z = wThic * Math.pow(wLen, 3) / 12.0;
		double d2 = 0.5 * wLen + fThic - yC;
		double I2z = i2z + a * d2 * d2;

		double iz = I1z + I2z;

		//iy
		double xC = 0.5 * (wLen * wThic * wThic + fThic * fLen * fLen) / a;

		double i1y = (2.0 * fThic * Math.pow(fLen, 3.0)) / 12.0;
		double d1x = fLen / 2.0 - xC;
		double I1y = i1y + d1x * d1x * a;

		double i2y = (wLen * Math.pow(wThic, 3.0)) / 12.0;
		double d2x = xC - (wThic / 2.0);
		double I2y = i2y + d2x * d2x * a;

		double iy = I2y + I1y;

		((PrescribedDegeneration) this.getDegeneration()).setArea(a);
		((PrescribedDegeneration) this.getDegeneration()).setIz(iz);
		((PrescribedDegeneration) this.getDegeneration()).setIy(iy);
		((PrescribedDegeneration) this.getDegeneration()).setIx(iz + iy);
		((PrescribedDegeneration) this.getDegeneration()).setFormFactorY(0.0);

		return (PrescribedDegeneration) this.getDegeneration();
	}

	/**
	 * @return the wThic
	 */
	public double getWThic() {
		return wThic;
	}

	/**
	 * @param thic the wThic to set
	 */
	public void setWThic(double thic) {
		wThic = thic;
	}

	/**
	 * @return the fThic
	 */
	public double getFThic() {
		return fThic;
	}

	/**
	 * @param thic the fThic to set
	 */
	public void setFThic(double thic) {
		fThic = thic;
	}

	/**
	 * @return the wLen
	 */
	public double getWLen() {
		return wLen;
	}

	/**
	 * @param len the wLen to set
	 */
	public void setWLen(double len) {
		wLen = len;
	}

	/**
	 * @return the fLen
	 */
	public double getFLen() {
		return fLen;
	}

	/**
	 * @param len the fLen to set
	 */
	public void setFLen(double len) {
		fLen = len;
	}

}
