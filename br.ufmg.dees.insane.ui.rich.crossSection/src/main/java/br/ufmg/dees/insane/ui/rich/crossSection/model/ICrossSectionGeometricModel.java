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
import java.util.HashMap;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The geometric model for the Universal Beam Cross Section. 
 * @author Débora Cordeiro
 * @since 2008
 */
public class ICrossSectionGeometricModel extends CrossSectionGeometricModel implements Serializable {

	private static final long serialVersionUID = 1L;
	//web thickness	
	private double wThic; 
	//flange thickness
	private double fThic; 
	//web length
	private double wLen; 
	//flange length
	private double fLen;
		
	/**
	 * The Constructor method for this class.
	 */
	public ICrossSectionGeometricModel() {
	
	}
	
	/**
	 * The Constructor method for this class.
	 * @param wThic the web thickness
	 * @param fThic the flange thickness
	 * @param wLen the web length 
	 * @param fLen the flange length 
	 */
	public ICrossSectionGeometricModel(double wThic, double fThic, double wLen, double fLen) {
	
		this.wThic = wThic;
		this.fThic = fThic;
		this.wLen = wLen;
		this.fLen = fLen;
		super.setDataStructure(new HalfEdgeDataStructure());
		
		computePoints();
	}
	
	/**
	 * This method computes the I beam points & creates it's {@link HalfEdgeDataStructure}.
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
		
		EulerOperatorMV mv = new EulerOperatorMV(this.getDataStructure());
		mv.addVertex(p0);
		mv.addVertex(p1);
		mv.addVertex(p2);
		mv.addVertex(p3);
		mv.addVertex(p4);
		mv.addVertex(p5);
		mv.addVertex(p6);
		mv.addVertex(p7);
		mv.addVertex(p8);
		mv.addVertex(p9);
		mv.addVertex(p10);
		mv.addVertex(p11);

		this.createEdges();
		this.createsFace();
		
				
	}
	/**
	 * This method calculates the cross section properties by using green's theorem.
	 * @return HashMap<String, Double>
	 */
	public HashMap<String, Double> calculateProperties() {
		
		double totalArea = 0.0;
		double totalIx = 0.0;
		double totalIy = 0.0;
		double totalQx = 0.0;
		double totalQy = 0.0;
			
		for (int g = 0; g < this.getDataStructure().getFacesList().size(); g++) {
			
			Face f = this.getDataStructure().getFacesList().get(g);
			
			HashMap<Integer, ArrayList<IPoint3d>> map = this.getPointsFromLoop(f);
						
			for (int t = 0; t < f.getLoopList().size(); t++) {
				
				double auxArea = 0.0;
				double auxIx = 0.0;
				double auxIy = 0.0;
				double auxQy = 0.0;
				double auxQx = 0.0;
			
						ArrayList<IPoint3d> pointList = map.get(t);
						double size = pointList.size();
							
						IPoint3d p = pointList.get(0);
						pointList.add(p);
				
						//only works if the points are given in counter-clock-wise sense.
						for (int i = 0; i < size; i++) {
		
							IPoint3d p1 = pointList.get(i);
							IPoint3d p2 = pointList.get(i + 1);
		
							//straight-line parametric equations
							//x = xi + t*(xf - xi)
							//y = yi + t*(yf - yi)
		
							double xi = p1.getX();
							double yi = p1.getY();
							double xf = p2.getX();
							double yf = p2.getY();
			
							//area
							//applying Green's Theorem... t = [0,1]
							double c =  xi * (yf - yi) - yi * (xf - xi);
							auxArea = auxArea + c;	
						
							//geometric center
							double qy = ((yf - yi) * (xf * xf + xf * xi + xi * xi)) / 6.0; 
							auxQy += qy;
							double qx = ((xi - xf) * (yf * yf + yf * yi + yi * yi)) / 6.0; 
							auxQx += qx;
					
							//ix
							//applying Green's Theorem... t = [0,1]
							double x = ((xi - xf) * (yf + yi) * (yf * yf + yi * yi)) / 12.0;
							auxIx += x;								
							//iy
							//applying Green's Theorem... t = [0,1]
							double y = ((yf - yi) * (xf + xi) * (xf * xf + xi * xi)) / 12.0;
							auxIy += y;	
			
						}
		
						//area
						double area = 0.5 * auxArea;
																		
						totalArea += area;
						//Moment of inertia (0.0 ,0.0)
						totalIx += auxIx;
						totalIy += auxIy;
						//Product of inertia (0.0 ,0.0)
						totalQy += auxQy;
						totalQx += auxQx;
														
			}
						
		}
		
		//geometric center
		double xC = totalQy / totalArea;
		double yC = totalQx / totalArea;
		
		this.setCentroid(new IPoint3d(xC, yC, 0.0));
		
		//Moment of inertia (xC, yC)
		//applying Parallel Axis Theorem... (iC = i - area * d * d)
		double iCX = totalIx - totalArea * yC * yC;
		double iCY = totalIy - totalArea * xC * xC;
	
		HashMap<String, Double> map = new HashMap<String, Double>();
		
		map.put("AREA", Math.abs(totalArea));
		map.put("Icx", Math.abs(iCX));
		map.put("Icy", Math.abs(iCY));
		map.put("Icz", Math.abs(iCX + iCY));		
		
		map.put("Ix", totalIx);
		map.put("Iy", totalIy);
		map.put("Iz", (totalIx + totalIy));
		
		map.put("FormFactorY", totalArea / ((wLen + fThic) * wThic));
		return map;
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
