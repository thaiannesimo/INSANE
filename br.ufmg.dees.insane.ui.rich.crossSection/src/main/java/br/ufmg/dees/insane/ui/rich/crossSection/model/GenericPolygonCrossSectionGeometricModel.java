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
import java.util.HashMap;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The geometric model for a Generic Cross Section. 
 * @author Débora Cordeiro
 * @since 2008
 */
public class GenericPolygonCrossSectionGeometricModel extends CrossSectionGeometricModel {
	
	private ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
	
	/**
	 * The Constructor method for this class.
	 */
	public GenericPolygonCrossSectionGeometricModel() {
		this.setDegeneration(new PrescribedDegeneration());
		
	}
	
	/**
	 * The Constructor method for this class.
	 * @param pointList the list of points.
	 */
	public GenericPolygonCrossSectionGeometricModel(ArrayList<IPoint3d> pointList) {
		this.setDegeneration(new PrescribedDegeneration());
		this.pointList = pointList;
		
	}
	
	/**
	 * The Constructor method for this class.
	 * @param verticesList the list of vertices.
	 */
	public GenericPolygonCrossSectionGeometricModel(LinkedList<Vertex> verticesList) {
		this.setDegeneration(new PrescribedDegeneration());
		this.getDataStructure().setVerticesList(verticesList);
		
	}
	

	/**
	 * This method calculates the cross section properties by using green's theorem.
	 * @return ((PrescribedDegeneration) this.getDegeneration())
	 */
	public PrescribedDegeneration calculateProperties() {
		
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
						
						//teste
						System.out.println("face: " + f.getId() + "," + "loop: " + t);
						for (int i = 0; i < size; i++) {
							System.out.println("p" + i + "x: " + pointList.get(i).getX() + "y: " + pointList.get(i).getY());
							
						}
		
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
						
						System.out.println("face: " + (g + 1) + "\t" + "area: " + area);
						System.out.println("face: " + (g + 1) + "\t" + "totalArea: " + totalArea);
								
			}
						
		}
		
		//geometric center
		double xC = totalQy / totalArea;
		double yC = totalQx / totalArea;
		
		this.setCentroid(new IPoint3d(xC, yC, 0.0));
		
		System.out.println("centroid: " + "xC: " + xC + "yC: " + yC);
					
		//Moment of inertia (xC, yC)
		//applying Parallel Axis Theorem... (iC = i - area * d * d)
		double iCX = totalIx - totalArea * yC * yC;
		double iCY = totalIy - totalArea * xC * xC;
		
		((PrescribedDegeneration) this.getDegeneration()).setArea(Math.abs(totalArea));
		((PrescribedDegeneration) this.getDegeneration()).setIx(Math.abs(iCX));
		((PrescribedDegeneration) this.getDegeneration()).setIy(Math.abs(iCY));
		((PrescribedDegeneration) this.getDegeneration()).setIz(Math.abs(iCX + iCY));
		
		this.getMap().put("Ix", totalIx);
		this.getMap().put("Iy", totalIy);
		this.getMap().put("Iz", (totalIx + totalIy));
		
//ArrayList<IPoint3d> pointList = this.getPointsList();
//		
//		
//		double size = pointList.size();
//		
//		IPoint3d p = pointList.get(0);
//		pointList.add(p);
//		
//		double auxArea = 0.0;
//		double auxIx = 0.0;
//		double auxIy = 0.0;
//		double auxQy = 0.0;
//		double auxQx = 0.0;
//		
//		//only works if the points are given in counter-clock-wise sense.
//		for (int i = 0; i < size; i++) {
//		
//			IPoint3d p1 = pointList.get(i);
//			IPoint3d p2 = pointList.get(i + 1);
//		
//			//straight-line parametric equations
//			//x = xi + t*(xf - xi)
//			//y = yi + t*(yf - yi)
//		
//			double xi = p1.getX();
//			double yi = p1.getY();
//			double xf = p2.getX();
//			double yf = p2.getY();
//			
//			//area
//			//applying Green's Theorem... t = [0,1]
//			double c =  xi * (yf - yi) - yi * (xf - xi);
//			auxArea = auxArea + c;	
//						
//			//geometric center
//			double qy = ((yf - yi) * (xf * xf + xf * xi + xi * xi)) / 6.0; 
//			auxQy = auxQy + qy;
//			double qx = ((xi - xf) * (yf * yf + yf * yi + yi * yi)) / 6.0; 
//			auxQx = auxQx + qx;
//						
//			//ix
//			//applying Green's Theorem... t = [0,1]
//			double x = ((xi - xf) * (yf + yi) * (yf * yf + yi * yi)) / 12.0;
//			auxIx += x;
//			//iy
//			//applying Green's Theorem... t = [0,1]
//			double y = ((yf - yi) * (xf + xi) * (xf * xf + xi * xi)) / 12.0;
//			auxIy += y;	
//			
//		}
//		
//		//area
//		double area = 0.5 * auxArea;
//		
//		//geometric center
//		double xC = auxQy / area;
//		double yC = auxQx / area;
//		
//		//Moment of inertia (0.0 ,0.0)
//		double ix = auxIx;
//		double iy = auxIy;
//		
//		//Moment of inertia (xC, yC)
//		//applying Parallel Axis Theorem... (iC = i - area * d * d)
//		double iCX = ix - area * yC * yC;
//		double iCY = iy - area * xC * xC;
//		
//		((PrescribedDegeneration) this.getDegeneration()).setArea(Math.abs(area));
//		((PrescribedDegeneration) this.getDegeneration()).setIx(Math.abs(iCX));
//		((PrescribedDegeneration) this.getDegeneration()).setIy(Math.abs(iCY));
//		((PrescribedDegeneration) this.getDegeneration()).setIz(Math.abs(iCX + iCY));		
		return ((PrescribedDegeneration) this.getDegeneration());
	}

	/**
	 * @return the pointList
	 */
	public ArrayList<IPoint3d> getPointList() {
		return pointList;
	}

	/**
	 * @param pointList the pointList to set
	 */
	public void setPointList(ArrayList<IPoint3d> pointList) {
		this.pointList = pointList;
	}
	
}
	
