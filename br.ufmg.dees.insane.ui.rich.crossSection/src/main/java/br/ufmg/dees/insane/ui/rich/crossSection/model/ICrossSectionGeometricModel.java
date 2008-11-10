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

import java.util.ArrayList;

import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Débora Cordeiro
 * @since 2008
 */
public class ICrossSectionGeometricModel extends CrossSectionGeometricModel {
	//web thickness	
	private double wThic; 
	//flange thickness
	private double fThic; 
	//web length
	private double wLen; 
	//flange length
	private double fLen;
	
	private ArrayList<ArrayList<IPoint3d>> auxPointsLists;
	
	/**
	 * The Constructor method for this class.
	 */
	public ICrossSectionGeometricModel() {
		this.setDegeneration(new PrescribedDegeneration());
	}
	
	/**
	 * The Constructor method for this class.
	 * @param wThic the web thickness
	 * @param fThic the flange thickness
	 * @param wLen the web length 
	 * @param fLen the flange length 
	 */
	public ICrossSectionGeometricModel(double wThic, double fThic, double wLen, double fLen) {
		this.setDegeneration(new PrescribedDegeneration());
		this.wThic = wThic;
		this.fThic = fThic;
		this.wLen = wLen;
		this.fLen = fLen;
		
		computePoints();
	}
	
	/**
	 * This method computes the I beam points. 
	 */
	public void computePoints() {
		
		IPoint3d p0 = new IPoint3d(-wThic / 2, -wLen / 2, 0.0);
		IPoint3d p1 = new IPoint3d(-fLen / 2, -wLen / 2, 0.0);
		IPoint3d p2 = new IPoint3d(-fLen / 2, -(wLen / 2) - fThic, 0.0);
		
		IPoint3d p3 = new IPoint3d(fLen / 2, -(wLen / 2) - fThic, 0.0);
		IPoint3d p4 = new IPoint3d(fLen / 2, -wLen / 2, 0);
		IPoint3d p5 = new IPoint3d(wThic / 2, -wLen / 2, 0);
		
		IPoint3d p6 = new IPoint3d(wThic / 2, wLen / 2, 0);
		IPoint3d p7 = new IPoint3d(fLen / 2, wLen / 2, 0);
		IPoint3d p8 = new IPoint3d(fLen / 2, (wLen / 2) + fThic, 0.0);
		
		IPoint3d p9 = new IPoint3d(-fLen / 2, (wLen / 2) + fThic, 0.0);
		IPoint3d p10 = new IPoint3d(-fLen / 2, wLen / 2, 0.0);
		IPoint3d p11 = new IPoint3d(-wThic / 2, wLen / 2, 0.0);
		
		//Adds points to list
		this.getPointList().add(p0);
		this.getPointList().add(p1);
		this.getPointList().add(p2);
		this.getPointList().add(p3);
		this.getPointList().add(p4);
		this.getPointList().add(p5);
		this.getPointList().add(p6);
		this.getPointList().add(p7);
		this.getPointList().add(p8);	
		this.getPointList().add(p9);
		this.getPointList().add(p10);
		this.getPointList().add(p11);
		
		//Adds points to auxPointList1
		ArrayList<IPoint3d> auxPointList1 = new ArrayList<IPoint3d>();
		auxPointList1.add(p1);
		auxPointList1.add(p2);
		auxPointList1.add(p3);
		auxPointList1.add(p4);
		auxPointsLists.add(auxPointList1);
		
		//Adds points to auxPointList2
		ArrayList<IPoint3d> auxPointList2 = new ArrayList<IPoint3d>();
		auxPointList1.add(p0);
		auxPointList1.add(p5);
		auxPointList1.add(p6);
		auxPointList1.add(p11);
		auxPointsLists.add(auxPointList2);
		
		//Adds points to auxPointList2
		ArrayList<IPoint3d> auxPointList3 = new ArrayList<IPoint3d>();
		auxPointList1.add(p10);
		auxPointList1.add(p7);
		auxPointList1.add(p8);
		auxPointList1.add(p9);
		auxPointsLists.add(auxPointList3);
				
	}
	/**
	 * This method calculates the cross section properties by using green's theorem.
	 * @return ((PrescribedDegeneration) this.getDegeneration())
	 */
	public PrescribedDegeneration calculateProperties() {
		
		ArrayList<IPoint3d> pointList = this.getPointList();
		double size = pointList.size();
		
		IPoint3d p = this.getPointList().get(0);
		pointList.add(p);
		double auxIx = 0.0;
		double auxIy = 0.0;
		double auxQy = 0.0;
		double auxQx = 0.0;
		double area = 2.0 * (fLen * fThic) + (wLen * wThic);
		
		//only works if the points are given in counter-clock-wise sense.
		for (int i = 0; i < size; i++) {
		
			IPoint3d p1 = this.getPointList().get(i);
			IPoint3d p2 = this.getPointList().get(i + 1);
		
			//straight-line parametric equations
			//x = xi + t*(xf - xi)
			//y = yi + t*(yf - yi)
		
			double xi = p1.getX();
			double yi = p1.getY();
			double xf = p2.getX();
			double yf = p2.getY();
							
			//geometric center
			double qy = ((yf - yi) * (xf * xf + xf * xi + xi * xi)) / 6.0; 
			auxQy = auxQy + qy;
			double qx = ((xi - xf) * (yf * yf + yf * yi + yi * yi)) / 6.0; 
			auxQx = auxQx + qx;
						
			//ix
			//applying Green's Theorem... t = [0,1]
			double x = ((xi - xf) * (yf + yi) * (yf * yf + yi * yi)) / 12.0;
			auxIx = auxIx + x;
			//iy
			//applying Green's Theorem... t = [0,1]
			double y = ((yf - yi) * (xf + xi) * (xf * xf + xi * xi)) / 12.0;
			auxIy = auxIy + y;	
			
		}
			
		//geometric center
		double xC = auxQy / area;
		double yC = auxQx / area;
		
		//Moment of inertia (0.0 ,0.0)
		double ix = auxIx;
		double iy = auxIy;
		
		//Moment of inertia (xC, yC)
		//applying Parallel Axis Theorem... (iC = i - area * d * d)
		double iCX = ix - area * yC * yC;
		double iCY = iy - area * xC * xC;
		
		((PrescribedDegeneration) this.getDegeneration()).setArea(area);
		((PrescribedDegeneration) this.getDegeneration()).setIx(iCX);
		((PrescribedDegeneration) this.getDegeneration()).setIy(iCY);
		((PrescribedDegeneration) this.getDegeneration()).setIz(iCX + iCY);
		((PrescribedDegeneration) this.getDegeneration()).setFormFactorY(area / ((wLen + fThic) * wThic));
		
		return ((PrescribedDegeneration) this.getDegeneration());
		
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

	/**
	 * @return the auxPointsLists
	 */
	public ArrayList<ArrayList<IPoint3d>> getAuxPointsLists() {
		return auxPointsLists;
	}

	/**
	 * @param auxPointsLists the auxPointsLists to set
	 */
	public void setAuxPointsLists(ArrayList<ArrayList<IPoint3d>> auxPointsLists) {
		this.auxPointsLists = auxPointsLists;
	}
	
}
