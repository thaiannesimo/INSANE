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
public class TCrossSectionGeometricModel extends CrossSectionGeometricModel {
	//web thickness	
	private double wThic; 
	//flange thickness
	private double fThic; 
	//web length
	private double wLen; 
	//flange length
	private double fLen;
	
	public TCrossSectionGeometricModel() {
		this.setDegeneration(new PrescribedDegeneration());
	}
	
	public TCrossSectionGeometricModel(double wThic, double fThic, double wLen, double fLen) {
		this.setDegeneration(new PrescribedDegeneration());
		this.wThic = wThic;
		this.fThic = fThic;
		this.wLen = wLen;
		this.fLen = fLen;
		
		computePoints();
	}
	
	public void computePoints() {
		
		// Generates the points
		IPoint3d p0 = new IPoint3d(-wThic/2,-wLen/2-fThic/2,0);
		IPoint3d p1 = new IPoint3d(wThic/2,-wLen/2-fThic/2,0);
		IPoint3d p2 = new IPoint3d(wThic/2,wLen/2-fThic/2,0);
		IPoint3d p3 = new IPoint3d(fLen/2,wLen/2-fThic/2,0);
		IPoint3d p4 = new IPoint3d(fLen/2,(wLen/2)+fThic-fThic/2,0);
		IPoint3d p5 = new IPoint3d(-fLen/2,(wLen/2)+fThic-fThic/2,0);
		IPoint3d p6 = new IPoint3d(-fLen/2,wLen/2-fThic/2,0);
		IPoint3d p7 = new IPoint3d(-wThic/2,wLen/2-fThic/2,0);
		
		//Adds points to list
		this.getPointList().add(p0);
		this.getPointList().add(p1);
		this.getPointList().add(p2);
		this.getPointList().add(p3);
		this.getPointList().add(p4);
		this.getPointList().add(p5);
		this.getPointList().add(p6);
		this.getPointList().add(p7);
		
	
	}

	public PrescribedDegeneration calculateProperties(){
		//conferir!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
		//iz
		double a = (fLen * fThic) + (wLen * wThic);
		double yB = ((0.5 * fLen * fThic * fThic) + (wThic * wLen * (0.5 * wLen +fThic))) / a;
		
		double i1 = fLen * Math.pow(fThic, 3) / 12.0; 
		double d1 = (yB - 0.5 * fThic);
		double I1 = i1 + a * d1 * d1;
		
		double i2 = wThic * Math.pow(wLen, 3) / 12.0;
		double d2 = 0.5 * wLen +fThic -yB;
		double I2 = i2 + a * d2 * d2;
		
		double iz = I1 + I2;
		//iy
		double iy = (fThic * Math.pow(fLen, 3) + wLen * Math.pow(wThic, 3)) / 12.0;
		
		((PrescribedDegeneration) this.getDegeneration()).setArea(a);
		((PrescribedDegeneration) this.getDegeneration()).setIz(iz);
		((PrescribedDegeneration) this.getDegeneration()).setIy(iy);
		((PrescribedDegeneration) this.getDegeneration()).setIx(iz + iy);
		//((PrescribedDegeneration) this.getDegeneration()).setFormFactorY();
			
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
